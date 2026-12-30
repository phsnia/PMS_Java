package com.example.pms_java.Presentation.Components.DataGrid;

import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Checkbox.SwingCheckbox;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Feedback.Dialog.SwingDialog;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Icon.SvgIcon;
import com.example.pms_java.Presentation.Components.ImportExport.TabularFormat;
import com.example.pms_java.Presentation.Components.Layout.Justify;
import com.example.pms_java.Presentation.Components.Layout.SwingStack;
import com.example.pms_java.Presentation.Components.Pagination.SwingPagination;
import com.example.pms_java.Presentation.Components.Select.SelectSize;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;
import com.example.pms_java.Presentation.Components.TextField.TextFieldSize;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

/**
 * @brief Default `DataGrid` implementation backed by a `JTable`, with controls from this component library.
 * It owns selection, filtering, sorting, paging and the optional CRUD UI; persistence is injected
 * through handlers.
 * @param <T> row type
 */
public class SwingDataGrid<T> implements DataGrid<T, JPanel> {
    private static final int CHECKBOX_WIDTH = 40;
    private static final int ICON_SIZE = 18;
    private static final Border CELL_PADDING = BorderFactory.createEmptyBorder(0, 8, 0, 8);

    private final List<T> data = new ArrayList<>();
    private final List<Column<T, ?>> columns = new ArrayList<>();
    private final Set<Integer> hiddenColumns = new HashSet<>();
    private final Set<T> selected = identitySet();
    private final List<Integer> filteredSourceIndices = new ArrayList<>();
    private final List<Integer> pageSourceIndices = new ArrayList<>();
    private final List<T> pageItems = new ArrayList<>();

    private final JPanel root = new JPanel(new BorderLayout(0, Theme.GAP));
    private final JPanel footer = new JPanel(new BorderLayout(Theme.GAP, 0));

    private final SwingTextField searchField = new SwingTextField()
            .placeholder("Search...").size(TextFieldSize.SMALL);
    private final SwingSelect columnSelect = new SwingSelect()
            .multiple(true).size(SelectSize.SMALL);
    private final JPanel columnControl = row(new JLabel("Columns:"), columnSelect.peer());
    private final SwingButton addButton = new SwingButton("Add")
            .variant(ButtonVariant.CONTAINED).startIcon(icon(MaterialIcon.ADD));

    private final GridExport<T> export = new GridExport<>(this);

    // One child of the toolbar, so that they stay at the right when the column selector is hidden.
    // BorderLayout makes them as high as the fields, which a stack would not do.
    private final JPanel buttons = new JPanel(new BorderLayout(Theme.GAP, 0));
    private final JPanel toolbar = SwingStack.row().gap(Theme.GAP).justify(Justify.SPACE_BETWEEN)
            .add(searchField.peer()).grow(columnControl).add(buttons).peer();

    private final JLabel selectionLabel = new JLabel();
    private final SwingSelect pageSizeSelect = new SwingSelect()
            .size(SelectSize.SMALL).autoWidth(true);
    private final JLabel rangeLabel = new JLabel();
    private final SwingPagination pagination = new SwingPagination();

    private final JPopupMenu rowMenu = new JPopupMenu();
    private final JMenuItem viewItem = new JMenuItem("View", icon(MaterialIcon.VISIBILITY));
    private final JMenuItem editItem = new JMenuItem("Edit", icon(MaterialIcon.EDIT));
    private final JMenuItem deleteItem = new JMenuItem("Delete", icon(MaterialIcon.DELETE));

    private final Model model = new Model();
    private final GridTable table = new GridTable();

    private Consumer<List<T>> selectionHandler;
    private Consumer<T> clickHandler;
    private Consumer<T> doubleClickHandler;
    private Supplier<Optional<T>> createHandler;
    private Function<T, Optional<T>> editHandler;
    private Consumer<T> showHandler;
    private Consumer<T> deleteHandler;

    private String filterText = "";
    private Set<Integer> pageSizeOptions = Set.of(5, 10, 20);
    private int pageSize = 10;
    private int pageIndex = 0;

    private SelectionMode selectionMode = SelectionMode.SINGLE;
    private boolean checkboxSelection = false;
    private boolean sortable = true;
    private boolean loading = false;
    private boolean crudEnabled = false;
    private boolean updatingView = false;
    private boolean keepOtherPages = false;

    private int sortColumn = -1;
    private boolean ascending = true;

    /**
     * @brief Creates an empty grid without columns.
     */
    public SwingDataGrid() {
        table.setAutoCreateColumnsFromModel(false);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setRowHeight(DataGridDensity.STANDARD.rowHeight());
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());

        addButton.peer().setVisible(false);
        buttons.setOpaque(false);
        buttons.add(export.button.peer(), BorderLayout.CENTER);
        buttons.add(addButton.peer(), BorderLayout.EAST);

        footer.setOpaque(false);
        footer.add(selectionLabel, BorderLayout.WEST);
        footer.add(row(new JLabel("Rows per page:"), pageSizeSelect.peer(), rangeLabel,
                pagination.peer()), BorderLayout.CENTER);

        root.add(toolbar, BorderLayout.NORTH);
        JPanel content = new JPanel(new BorderLayout(0, Theme.GAP));
        content.setOpaque(false);
        content.add(export.result.peer(), BorderLayout.NORTH);
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        viewItem.setVisible(false);
        rowMenu.add(viewItem);
        rowMenu.add(editItem);
        rowMenu.add(deleteItem);

        attachHandlers();
        syncPageSizes();
        refreshView();
    }

    private void attachHandlers() {
        addButton.onClick(this::createItem);
        viewItem.addActionListener(e -> showSelectedItem());
        editItem.addActionListener(e -> editSelectedItem());
        deleteItem.addActionListener(e -> deleteSelectedItem());
        pagination.onChange(number -> page(number - 1));
        pageSizeSelect.onChange(values -> pageSize(Integer.parseInt(values.get(0))));
        columnSelect.onChange(values -> {
            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i).isHideable()) {
                    setHidden(i, !values.contains(String.valueOf(i)));
                }
            }
            rebuildColumns();
        });
        searchField.onChange(text -> {
            filterText = text.trim().toLowerCase(Locale.ROOT);
            pageIndex = 0;
            refreshView();
        });

        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("control F"), "focus-search");
        root.getActionMap().put("focus-search", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.focus();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !updatingView) {
                readTableSelection();
            }
        });
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                if (!SwingUtilities.isLeftMouseButton(e) || row < 0
                        || table.isCheckboxColumn(table.columnAtPoint(e.getPoint()))) {
                    return;
                }
                Consumer<T> handler = switch (e.getClickCount()) {
                    case 1 -> clickHandler;
                    case 2 -> doubleClickHandler;
                    default -> null;
                };
                if (handler != null) {
                    handler.accept(pageItems.get(row));
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                maybeShowPopup(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                maybeShowPopup(e);
            }
        });
        table.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int viewColumn = table.columnAtPoint(e.getPoint());
                if (!SwingUtilities.isLeftMouseButton(e) || viewColumn < 0) {
                    return;
                }
                if (table.isCheckboxColumn(viewColumn)) {
                    toggleAll();
                } else {
                    toggleSort(table.convertColumnIndexToModel(viewColumn));
                }
            }
        });
    }

    @Override
    public SwingDataGrid<T> columns(List<Column<T, ?>> columns) {
        List<Column<T, ?>> copy = List.copyOf(columns);
        this.columns.clear();
        this.columns.addAll(copy);
        hiddenColumns.clear();
        sortColumn = -1;
        columnsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> addColumn(Column<T, ?> column) {
        columns.add(Objects.requireNonNull(column, "column"));
        columnsChanged();
        return this;
    }

    @Override
    public <V> SwingDataGrid<T> addColumn(String title, Class<V> type, Function<T, V> getter) {
        return addColumn(Column.of(title, type, getter));
    }

    @Override
    public SwingDataGrid<T> columnVisibility(int column, boolean visible) {
        Objects.checkIndex(column, columns.size());
        setHidden(column, !visible);
        columnsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> disableColumnSelector(boolean disabled) {
        columnControl.setVisible(!disabled);
        return this;
    }

    @Override
    public SwingDataGrid<T> rows(List<T> rows) {
        List<T> copy = rows == null ? List.of() : new ArrayList<>(rows);
        data.clear();
        data.addAll(copy);
        pageIndex = 0;
        rowsChanged();
        return this;
    }

    @Override
    public List<T> rows() {
        return Collections.unmodifiableList(new ArrayList<>(data));
    }

    @Override
    public SwingDataGrid<T> addRow(T row) {
        data.add(row);
        rowsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> updateRow(int index, T row) {
        T previous = data.set(index, row);
        if (selected.remove(previous)) {
            selected.add(row);
        }
        rowsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> removeRow(int index) {
        data.remove(index);
        rowsChanged();
        return this;
    }

    @Override
    public T rowAt(int index) {
        return data.get(index);
    }

    @Override
    public int rowCount() {
        return data.size();
    }

    @Override
    public int filteredRowCount() {
        return filteredSourceIndices.size();
    }

    @Override
    public SwingDataGrid<T> rowSelection(SelectionMode mode) {
        selectionMode = Objects.requireNonNull(mode, "mode");
        updatingView = true;
        try {
            table.setRowSelectionAllowed(mode != SelectionMode.NONE);
            table.setSelectionMode(mode == SelectionMode.MULTIPLE
                    ? ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
                    : ListSelectionModel.SINGLE_SELECTION);
        } finally {
            updatingView = false;
        }
        select(identitySet());
        return this;
    }

    @Override
    public SwingDataGrid<T> checkboxSelection(boolean enabled) {
        checkboxSelection = enabled;
        rowSelection(enabled ? SelectionMode.MULTIPLE : SelectionMode.SINGLE);
        rebuildColumns();
        return this;
    }

    @Override
    public List<T> rowSelectionModel() {
        return data.stream().filter(selected::contains).toList();
    }

    @Override
    public SwingDataGrid<T> onRowSelectionModelChange(Consumer<List<T>> handler) {
        selectionHandler = handler;
        return this;
    }

    @Override
    public SwingDataGrid<T> onRowClick(Consumer<T> handler) {
        clickHandler = handler;
        return this;
    }

    @Override
    public SwingDataGrid<T> onRowDoubleClick(Consumer<T> handler) {
        doubleClickHandler = handler;
        return this;
    }

    @Override
    public SwingDataGrid<T> disableColumnSorting(boolean disabled) {
        sortable = !disabled;
        refreshView();
        return this;
    }

    @Override
    public SwingDataGrid<T> sortModel(int column, boolean ascending) {
        if (column < -1 || column >= columns.size()) {
            throw new IndexOutOfBoundsException("Column index: " + column);
        }
        this.sortColumn = column;
        this.ascending = ascending;
        refreshView();
        return this;
    }

    /**
     * @brief Returns the index of the sorted column, or `-1` when unsorted.
     */
    public int sortColumn() {
        return sortColumn;
    }

    /**
     * @brief Returns whether the sort order is ascending.
     */
    public boolean sortAscending() {
        return ascending;
    }

    @Override
    public SwingDataGrid<T> quickFilter(String text) {
        searchField.text(text);
        return this;
    }

    @Override
    public SwingDataGrid<T> pageSize(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("Page size must be positive");
        }
        pageSize = size;
        pageIndex = 0;
        if (!String.valueOf(size).equals(pageSizeSelect.selected())) {
            syncPageSizes();
        }
        refreshView();
        return this;
    }

    @Override
    public SwingDataGrid<T> pageSizeOptions(int... sizes) {
        Set<Integer> options = new TreeSet<>();
        for (int size : sizes) {
            if (size < 1) {
                throw new IllegalArgumentException("Page size must be positive");
            }
            options.add(size);
        }
        pageSizeOptions = options;
        syncPageSizes();
        return this;
    }

    @Override
    public SwingDataGrid<T> page(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Page index cannot be negative");
        }
        pageIndex = index;
        refreshView();
        return this;
    }

    @Override
    public int page() {
        return pageIndex;
    }

    @Override
    public int pageCount() {
        return (filteredSourceIndices.size() + pageSize - 1) / pageSize;
    }

    @Override
    public SwingDataGrid<T> loading(boolean loading) {
        this.loading = loading;
        updateOverlay();
        return this;
    }

    @Override
    public boolean isLoading() {
        return loading;
    }

    @Override
    public SwingDataGrid<T> density(DataGridDensity density) {
        table.setRowHeight(density.rowHeight());
        return this;
    }

    @Override
    public SwingDataGrid<T> showToolbar(boolean show) {
        toolbar.setVisible(show);
        return this;
    }

    @Override
    public SwingDataGrid<T> hideFooter(boolean hide) {
        footer.setVisible(!hide);
        return this;
    }

    @Override
    public SwingDataGrid<T> csvOptions(ExportOptions<T> options) {
        export.csv = Objects.requireNonNull(options, "options");
        export.optionsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> excelOptions(ExportOptions<T> options) {
        export.excel = Objects.requireNonNull(options, "options");
        export.optionsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> printOptions(ExportOptions<T> options) {
        export.print = Objects.requireNonNull(options, "options");
        export.optionsChanged();
        return this;
    }

    @Override
    public SwingDataGrid<T> exportFileName(String name) {
        export.fileName = name;
        return this;
    }

    @Override
    public void exportDataAsCsv() {
        export.save(TabularFormat.CSV);
    }

    @Override
    public void exportDataAsExcel() {
        export.save(TabularFormat.XLSX);
    }

    @Override
    public void exportDataAsPrint() {
        export.print();
    }

    GridExport<T> export() {
        return export;
    }

    List<Column<T, ?>> exportColumns(ExportOptions<T> options) {
        List<Column<T, ?>> exported = new ArrayList<>();
        if (options.fields != null) {
            for (String title : options.fields) {
                exported.add(columns.stream().filter(column -> column.title().equals(title)).findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("Unknown column: " + title)));
            }
            return exported;
        }
        // The user can drag columns, so the order comes from the table.
        List<Integer> order = new ArrayList<>();
        for (TableColumn shown : Collections.list(table.getColumnModel().getColumns())) {
            if (shown.getModelIndex() < columns.size()) {
                order.add(shown.getModelIndex());
            }
        }
        if (options.allColumns) {
            for (int i = 0; i < columns.size(); i++) {
                if (!order.contains(i)) {
                    order.add(order.indexOf(i - 1) + 1, i);
                }
            }
        }
        for (int index : order) {
            if (!columns.get(index).isExportDisabled()) {
                exported.add(columns.get(index));
            }
        }
        return exported;
    }

    boolean exportsSelection(ExportOptions<T> options) {
        return options.rowSupplier == null && options.rows == ExportRows.SELECTED_OR_FILTERED && !selected.isEmpty();
    }

    List<T> exportRows(ExportOptions<T> options) {
        if (options.rowSupplier != null) {
            return List.copyOf(options.rowSupplier.get());
        }
        if (options.rows == ExportRows.CURRENT_PAGE) {
            return List.copyOf(pageItems);
        }
        boolean selection = exportsSelection(options);
        if (!selection && options.rows != ExportRows.ALL) {
            return filteredSourceIndices.stream().map(data::get).toList();
        }
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            if (!selection || selected.contains(data.get(i))) {
                indices.add(i);
            }
        }
        sort(indices);
        return indices.stream().map(data::get).toList();
    }

    @Override
    public SwingDataGrid<T> setCrudEnabled(boolean enabled) {
        crudEnabled = enabled;
        addButton.peer().setVisible(enabled);
        updateCrudButtons();
        return this;
    }

    @Override
    public SwingDataGrid<T> setCreateHandler(Supplier<Optional<T>> handler) {
        createHandler = handler;
        updateCrudButtons();
        return this;
    }

    @Override
    public SwingDataGrid<T> setEditHandler(Function<T, Optional<T>> handler) {
        editHandler = handler;
        updateCrudButtons();
        return this;
    }

    @Override
    public SwingDataGrid<T> setShowHandler(Consumer<T> handler) {
        showHandler = handler;
        viewItem.setVisible(handler != null);
        updateCrudButtons();
        return this;
    }

    @Override
    public SwingDataGrid<T> setDeleteHandler(Consumer<T> handler) {
        deleteHandler = handler;
        updateCrudButtons();
        return this;
    }

    @Override
    public JPanel peer() {
        return root;
    }

    /**
     * @brief Returns the underlying Swing table, exposed for custom cell actions.
     * @note View and model column indices differ when a column is hidden or moved, or checkboxes are shown.
     */
    public JTable tableComponent() {
        return table;
    }

    private void createItem() {
        if (!crudEnabled || createHandler == null) {
            return;
        }
        Optional<T> result = Objects.requireNonNull(createHandler.get(), "createHandler result");
        result.ifPresent(this::addRow);
    }

    private void editSelectedItem() {
        int sourceIndex = selectedSourceIndex();
        if (!crudEnabled || editHandler == null || sourceIndex < 0) {
            return;
        }
        Optional<T> result = Objects.requireNonNull(
                editHandler.apply(data.get(sourceIndex)), "editHandler result");
        result.ifPresent(item -> updateRow(sourceIndex, item));
    }

    void showSelectedItem() {
        int sourceIndex = selectedSourceIndex();
        if (!crudEnabled || showHandler == null || sourceIndex < 0) {
            return;
        }
        showHandler.accept(data.get(sourceIndex));
    }

    void deleteSelectedItem() {
        int sourceIndex = selectedSourceIndex();
        if (!crudEnabled || sourceIndex < 0) {
            return;
        }
        T item = data.get(sourceIndex);
        SwingDialog.confirm(root, "Delete the selected item?", "This cannot be undone.", "Delete", () -> {
            if (deleteHandler != null) {
                deleteHandler.accept(item);
            }
            // The rows may have changed while the dialog was open.
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i) == item) {
                    removeRow(i);
                    return;
                }
            }
        });
    }

    /**
     * Row actions need exactly one selected row, and it must be visible on this page.
     */
    private int selectedSourceIndex() {
        int[] selectedRows = table.getSelectedRows();
        if (selected.size() != 1 || selectedRows.length != 1) {
            return -1;
        }
        return pageSourceIndices.get(selectedRows[0]);
    }

    private void updateCrudButtons() {
        boolean hasSelection = selectedSourceIndex() >= 0;
        addButton.setEnabled(crudEnabled && createHandler != null);
        viewItem.setEnabled(crudEnabled && showHandler != null && hasSelection);
        editItem.setEnabled(crudEnabled && editHandler != null && hasSelection);
        deleteItem.setEnabled(crudEnabled && hasSelection);
    }

    private void maybeShowPopup(MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        if (!e.isPopupTrigger() || !crudEnabled || row < 0) {
            return;
        }
        if (!table.isRowSelected(row)) {
            table.setRowSelectionInterval(row, row);
        }
        rowMenu.show(e.getComponent(), e.getX(), e.getY());
    }

    private void readTableSelection() {
        if (selectionMode == SelectionMode.NONE) {
            return;
        }
        Set<T> next = identitySet();
        if (keepOtherPages && selectionMode == SelectionMode.MULTIPLE) {
            next.addAll(selected);
            pageItems.forEach(next::remove);
        }
        keepOtherPages = false;
        for (int row : table.getSelectedRows()) {
            next.add(pageItems.get(row));
        }
        select(next);
    }

    private void select(Set<T> next) {
        boolean changed = !next.equals(selected);
        if (changed) {
            selected.clear();
            selected.addAll(next);
        }
        showSelection();
        if (changed && selectionHandler != null) {
            selectionHandler.accept(rowSelectionModel());
        }
    }

    private void showSelection() {
        updatingView = true;
        try {
            for (int row = 0; row < pageItems.size(); row++) {
                boolean wanted = selected.contains(pageItems.get(row));
                if (wanted && !table.isRowSelected(row)) {
                    table.addRowSelectionInterval(row, row);
                } else if (!wanted && table.isRowSelected(row)) {
                    table.removeRowSelectionInterval(row, row);
                }
            }
        } finally {
            updatingView = false;
        }
        int count = selected.size();
        selectionLabel.setText(count == 0 ? " " : count == 1 ? "1 row selected" : count + " rows selected");
        table.getTableHeader().repaint();
        updateCrudButtons();
    }

    private void toggleAll() {
        if (selectionMode != SelectionMode.MULTIPLE) {
            return;
        }
        Set<T> next = identitySet();
        next.addAll(selected);
        if (allFilteredSelected()) {
            filteredSourceIndices.forEach(index -> next.remove(data.get(index)));
        } else {
            filteredSourceIndices.forEach(index -> next.add(data.get(index)));
        }
        select(next);
    }

    private boolean allFilteredSelected() {
        return !filteredSourceIndices.isEmpty()
                && filteredSourceIndices.stream().allMatch(index -> selected.contains(data.get(index)));
    }

    private void toggleSort(int column) {
        if (!sortable || !columns.get(column).isSortable()) {
            return;
        }
        if (column != sortColumn) {
            sortModel(column, true);
        } else if (ascending) {
            sortModel(column, false);
        } else {
            sortModel(-1, true);
        }
    }

    private void setHidden(int column, boolean hidden) {
        if (hidden) {
            hiddenColumns.add(column);
        } else {
            hiddenColumns.remove(column);
        }
    }

    private void columnsChanged() {
        columnSelect.clearOptions();
        List<String> visible = new ArrayList<>();
        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i).isHideable()) {
                columnSelect.option(String.valueOf(i), columns.get(i).title());
                if (!hiddenColumns.contains(i)) {
                    visible.add(String.valueOf(i));
                }
            }
        }
        columnSelect.values(visible.toArray(String[]::new));
        rebuildColumns();
    }

    private void rebuildColumns() {
        TableColumnModel columnModel = table.getColumnModel();
        while (columnModel.getColumnCount() > 0) {
            columnModel.removeColumn(columnModel.getColumn(0));
        }
        if (checkboxSelection) {
            TableColumn checkboxes = new TableColumn(columns.size(), CHECKBOX_WIDTH, new CheckboxRenderer(), null);
            checkboxes.setHeaderRenderer(new CheckboxRenderer());
            checkboxes.setMinWidth(CHECKBOX_WIDTH);
            checkboxes.setMaxWidth(CHECKBOX_WIDTH);
            columnModel.addColumn(checkboxes);
        }
        for (int i = 0; i < columns.size(); i++) {
            if (!hiddenColumns.contains(i)) {
                Column<T, ?> column = columns.get(i);
                TableCellRenderer renderer = column.cellRenderer() == null
                        ? new CellRenderer(column) : column.cellRenderer();
                TableColumn swingColumn = new TableColumn(i, column.preferredWidth(), renderer, column.cellEditor());
                swingColumn.setHeaderValue(column.title());
                columnModel.addColumn(swingColumn);
            }
        }
        refreshView();
    }

    private void rowsChanged() {
        refreshView();
        Set<T> kept = identitySet();
        for (T row : data) {
            if (selected.contains(row)) {
                kept.add(row);
            }
        }
        select(kept);
    }

    private void refreshView() {
        filteredSourceIndices.clear();
        for (int i = 0; i < data.size(); i++) {
            if (matchesFilter(data.get(i))) {
                filteredSourceIndices.add(i);
            }
        }
        sort(filteredSourceIndices);
        pageIndex = Math.max(0, Math.min(pageIndex, pageCount() - 1));
        int from = pageIndex * pageSize;
        int to = Math.min(from + pageSize, filteredSourceIndices.size());
        pageSourceIndices.clear();
        pageSourceIndices.addAll(filteredSourceIndices.subList(from, to));
        pageItems.clear();
        for (int sourceIndex : pageSourceIndices) {
            pageItems.add(data.get(sourceIndex));
        }
        updatingView = true;
        try {
            model.fireTableDataChanged();
            table.clearSelection();
        } finally {
            updatingView = false;
        }
        showSelection();
        rangeLabel.setText((to == 0 ? 0 : from + 1) + "\u2013" + to + " of " + filteredSourceIndices.size());
        pagination.count(pageCount()).page(pageIndex + 1);
        updateOverlay();
    }

    private void sort(List<Integer> sourceIndices) {
        if (sortable && sortColumn >= 0) {
            Column<T, ?> column = columns.get(sortColumn);
            Comparator<Integer> comparator = (first, second) ->
                    column.compare(data.get(first), data.get(second));
            sourceIndices.sort(ascending ? comparator : comparator.reversed());
        }
    }

    private boolean matchesFilter(T item) {
        if (filterText.isEmpty()) {
            return true;
        }
        for (int i = 0; i < columns.size(); i++) {
            Column<T, ?> column = columns.get(i);
            if (!hiddenColumns.contains(i)
                    && column.format(column.valueOf(item)).toLowerCase(Locale.ROOT).contains(filterText)) {
                return true;
            }
        }
        return false;
    }

    private void syncPageSizes() {
        Set<Integer> sizes = new TreeSet<>(pageSizeOptions);
        sizes.add(pageSize);
        pageSizeSelect.options(sizes.stream().map(String::valueOf).toArray(String[]::new))
                .value(String.valueOf(pageSize));
    }

    private void updateOverlay() {
        table.getAccessibleContext().setAccessibleDescription(overlayText());
        table.repaint();
    }

    String overlayText() {
        if (loading) {
            return "Loading...";
        }
        if (hiddenColumns.size() == columns.size()) {
            return "No columns";
        }
        if (data.isEmpty()) {
            return "No rows";
        }
        return filteredSourceIndices.isEmpty() ? "No results found." : null;
    }

    private static <E> Set<E> identitySet() {
        return Collections.newSetFromMap(new IdentityHashMap<>());
    }

    /**
     * Lays out components in a right-aligned row.
     */
    private static JPanel row(JComponent... components) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(Box.createHorizontalGlue());
        for (JComponent component : components) {
            row.add(Box.createHorizontalStrut(Theme.GAP));
            row.add(component);
        }
        return row;
    }

    static SvgIcon icon(MaterialIcon icon) {
        return new SvgIcon(icon).fontSize(ICON_SIZE);
    }

    private static Color blend(Color top, Color base, float weight) {
        return new Color(
                Math.round(top.getRed() * weight + base.getRed() * (1 - weight)),
                Math.round(top.getGreen() * weight + base.getGreen() * (1 - weight)),
                Math.round(top.getBlue() * weight + base.getBlue() * (1 - weight)));
    }

    /**
     * Colors are read while painting so that they follow a theme switch.
     */
    private final class GridTable extends JTable {
        private boolean mouseSelecting;

        private GridTable() {
            super(model);
        }

        private boolean isCheckboxColumn(int viewColumn) {
            return viewColumn >= 0 && convertColumnIndexToModel(viewColumn) == columns.size();
        }

        @Override
        protected void processMouseEvent(MouseEvent e) {
            mouseSelecting = true;
            try {
                super.processMouseEvent(e);
            } finally {
                mouseSelecting = false;
            }
        }

        @Override
        protected void processMouseMotionEvent(MouseEvent e) {
            mouseSelecting = true;
            try {
                super.processMouseMotionEvent(e);
            } finally {
                mouseSelecting = false;
            }
        }

        @Override
        public void changeSelection(int row, int column, boolean toggle, boolean extend) {
            // A checkbox click toggles its row; arrow keys through that column must not.
            boolean additive = toggle || mouseSelecting && isCheckboxColumn(column);
            keepOtherPages = additive;
            super.changeSelection(row, column, additive, extend);
        }

        @Override
        public Color getGridColor() {
            return Theme.border();
        }

        @Override
        public Color getSelectionBackground() {
            return blend(Theme.accent(), Theme.surface(), 0.16f);
        }

        @Override
        public Color getSelectionForeground() {
            return Theme.text();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            String message = overlayText();
            if (message == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                Rectangle area = getVisibleRect();
                Color surface = Theme.surface();
                g2.setColor(new Color(surface.getRed(), surface.getGreen(), surface.getBlue(), 190));
                g2.fill(area);
                g2.setColor(Theme.mutedText());
                g2.setFont(Theme.FONT);
                FontMetrics metrics = g2.getFontMetrics();
                g2.drawString(message, area.x + (area.width - metrics.stringWidth(message)) / 2,
                        area.y + (area.height - metrics.getHeight()) / 2 + metrics.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }

    private static final class CellRenderer extends DefaultTableCellRenderer {
        private final Column<?, ?> column;

        private CellRenderer(Column<?, ?> column) {
            this.column = column;
            setHorizontalAlignment(alignmentOf(column));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int viewColumn) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, viewColumn);
            setText(column.format(value));
            setBorder(BorderFactory.createCompoundBorder(getBorder(), CELL_PADDING));
            return this;
        }
    }

    static int alignmentOf(Column<?, ?> column) {
        return Number.class.isAssignableFrom(column.valueType()) ? SwingConstants.RIGHT : SwingConstants.LEFT;
    }

    private final class HeaderRenderer extends DefaultTableCellRenderer {
        private final SvgIcon ascendingIcon = icon(MaterialIcon.EXPAND_LESS);
        private final SvgIcon descendingIcon = icon(MaterialIcon.EXPAND_MORE);

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean isSelected,
                boolean hasFocus, int row, int viewColumn) {
            super.getTableCellRendererComponent(source, value, false, false, row, viewColumn);
            int column = source.convertColumnIndexToModel(viewColumn);
            boolean sorted = sortable && column == sortColumn;
            setIcon(!sorted ? null : ascending ? ascendingIcon : descendingIcon);
            setHorizontalTextPosition(SwingConstants.LEFT);
            setHorizontalAlignment(alignmentOf(columns.get(column)));
            setFont(Theme.FONT_BOLD);
            setForeground(Theme.text());
            setBackground(Theme.tableHeader());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.border()),
                    BorderFactory.createEmptyBorder(8, 9, 8, 9)));
            return this;
        }
    }

    /**
     * Paints the row checkboxes, and the select-all checkbox in the header (row `-1`).
     */
    private final class CheckboxRenderer extends JPanel implements TableCellRenderer {
        private final SwingCheckbox checkbox = new SwingCheckbox();

        private CheckboxRenderer() {
            super(new BorderLayout());
            add(checkbox.peer(), BorderLayout.CENTER);
        }

        @Override
        public Component getTableCellRendererComponent(JTable source, Object value, boolean isSelected,
                boolean hasFocus, int row, int viewColumn) {
            boolean header = row < 0;
            boolean checked = header ? allFilteredSelected() : isSelected;
            checkbox.checked(checked);
            checkbox.indeterminate(header && !checked && !selected.isEmpty());
            checkbox.setEnabled(header ? selectionMode == SelectionMode.MULTIPLE
                    : selectionMode != SelectionMode.NONE);
            setBackground(header ? Theme.tableHeader()
                    : isSelected ? source.getSelectionBackground() : source.getBackground());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, header ? 1 : 0, 0, Theme.border()),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
            return this;
        }
    }

    private final class Model extends AbstractTableModel {
        @Override
        public int getRowCount() {
            return pageItems.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size() + (checkboxSelection ? 1 : 0);
        }

        @Override
        public String getColumnName(int column) {
            return column == columns.size() ? "" : columns.get(column).title();
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return column == columns.size() ? Boolean.class : columns.get(column).valueType();
        }

        @Override
        public Object getValueAt(int row, int column) {
            T item = pageItems.get(row);
            return column == columns.size() ? selected.contains(item) : columns.get(column).valueOf(item);
        }
    }
}
