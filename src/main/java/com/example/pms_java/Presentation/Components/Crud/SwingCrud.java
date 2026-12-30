package com.example.pms_java.Presentation.Components.Crud;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.DataGrid.Column;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.Icon.IconColor;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * @brief MUI/Refine-style CRUD view: list, create, edit and show pages over an injected data source.
 * Set the options, then call `build()`. Until then `peer()`, `navigate` and `refresh`
 * throw `IllegalStateException`. Setters return this view for chaining.
 * @param <T> item type
 */
public class SwingCrud<T> implements Crud<T> {

    private final UI ui = new UI();
    private CrudDataSource<T> dataSource;
    private CrudDataSourceCache dataSourceCache;
    private String rootPath = "/items";
    private int initialPageSize = 10;
    private Supplier<T> defaultValues;
    private Function<T, Object> idOf;
    private final List<Column<T, ?>> columns = new ArrayList<>();
    private final List<CrudField<T>> fields = new ArrayList<>();
    private final Map<CrudPage, Function<Object, String>> pageTitles = new EnumMap<>(CrudPage.class);

    private Predicate<String> confirmHandler = this::askDeleteConfirmation;

    private boolean built;
    private JPanel root;
    private final CardLayout cards = new CardLayout();
    private JPanel cardPanel;
    private JLabel titleLabel;
    private JButton rootPathButton;
    private JLabel breadcrumbSeparator;
    private JLabel breadcrumbTailLabel;
    private JLabel statusLabel;
    private JPanel listCard;
    private JPanel formCard;
    private JPanel showCard;

    private SwingDataGrid<T> table;
    private String resourceTitle = "Items";

    private final JPanel formRows = new JPanel(new GridBagLayout());
    private final Map<CrudField<T>, CrudField.Editor> editors = new LinkedHashMap<>();
    private final JLabel formErrorLabel = new JLabel(" ");
    private T formSeed;

    private final JPanel showRows = new JPanel(new GridBagLayout());

    private CrudPage currentPage = CrudPage.LIST;
    private Object currentId;

    private final Object workLock = new Object();
    private int pendingWork;

    /**
     * @brief Sets the persistence operations. Required.
     */
    public SwingCrud<T> dataSource(CrudDataSource<T> dataSource) {
        this.dataSource = dataSource;
        return this;
    }

    /**
     * @brief Sets a cache for the loaded list, keyed by root path; `null` disables caching.
     */
    public SwingCrud<T> dataSourceCache(CrudDataSourceCache dataSourceCache) {
        this.dataSourceCache = dataSourceCache;
        return this;
    }

    /**
     * @brief Sets the resource path, default `/items`; its last segment becomes the title.
     * @param rootPath path starting with `/`
     */
    public SwingCrud<T> rootPath(String rootPath) {
        this.rootPath = rootPath;
        return this;
    }

    /**
     * @brief Sets the rows per page of the list, default `10`.
     */
    public SwingCrud<T> initialPageSize(int initialPageSize) {
        this.initialPageSize = initialPageSize;
        return this;
    }

    /**
     * @brief Sets the supplier of a new item for the create form. Required.
     */
    public SwingCrud<T> defaultValues(Supplier<T> defaultValues) {
        this.defaultValues = defaultValues;
        return this;
    }

    /**
     * @brief Replaces the list columns. At least one is required.
     */
    public SwingCrud<T> columns(List<Column<T, ?>> columns) {
        this.columns.clear();
        if (columns != null) {
            this.columns.addAll(columns);
        }
        return this;
    }

    /**
     * @brief Replaces the form fields. At least one is required.
     */
    public SwingCrud<T> fields(List<CrudField<T>> fields) {
        this.fields.clear();
        if (fields != null) {
            this.fields.addAll(fields);
        }
        return this;
    }

    /**
     * @brief Sets how to read an item's id. Required.
     */
    public SwingCrud<T> idOf(Function<T, Object> idOf) {
        this.idOf = idOf;
        return this;
    }

    /**
     * @brief Sets a fixed page title.
     * @param page any page except `LIST`; `build()` rejects `LIST`
     * @param title title text
     * @raise IllegalArgumentException when an argument is `null`
     */
    public SwingCrud<T> pageTitles(CrudPage page, String title) {
        if (page == null) {
            throw new IllegalArgumentException("page is required");
        }
        if (title == null) {
            throw new IllegalArgumentException("title is required");
        }
        return pageTitles(page, id -> title);
    }

    /**
     * @brief Sets a page title computed from the item id.
     * @param page any page except `LIST`; `build()` rejects `LIST`
     * @param title receives the id, or `null` on the create page
     * @raise NullPointerException when an argument is `null`
     */
    public SwingCrud<T> pageTitles(CrudPage page, Function<Object, String> title) {
        Objects.requireNonNull(page, "page");
        pageTitles.put(page, Objects.requireNonNull(title, "title"));
        return this;
    }

    /**
     * @brief Validates the options, builds the view and loads the list; later calls do nothing.
     * @raise IllegalStateException when a required option is missing or invalid
     */
    public SwingCrud<T> build() {
        if (built) {
            return this;
        }
        validateConfig();
        built = true;
        resourceTitle = resourceTitle(rootPath);
        buildUi();
        populateForm();
        navigate(CrudPage.LIST);
        return this;
    }

    @Override
    public JComponent peer() {
        ensureBuilt();
        return root;
    }

    @Override
    public CrudPage currentPage() {
        return currentPage;
    }

    @Override
    public Object currentId() {
        return currentId;
    }

    @Override
    public String pageTitle() {
        return titleLabel == null ? titleFor(currentPage, currentId) : titleLabel.getText();
    }

    @Override
    public Crud<T> navigate(CrudPage page) {
        return navigate(page, null);
    }

    @Override
    public Crud<T> navigate(CrudPage page, Object id) {
        ensureBuilt();
        Objects.requireNonNull(page, "page");
        switch (page) {
            case LIST -> {
                currentPage = CrudPage.LIST;
                currentId = null;
                setHeaderTitle(titleFor(CrudPage.LIST, null), false);
                cards.show(cardPanel, CrudPage.LIST.name());
                loadList(false);
            }
            case CREATE -> {
                currentPage = CrudPage.CREATE;
                currentId = null;
                prepareCreateForm();
                setHeaderTitle(titleFor(CrudPage.CREATE, null), true);
                cards.show(cardPanel, "FORM");
                setStatus("");
            }
            case EDIT -> loadItemFor(CrudPage.EDIT, requireId(id));
            case SHOW -> loadItemFor(CrudPage.SHOW, requireId(id));
        }
        return this;
    }

    @Override
    public Crud<T> refresh() {
        ensureBuilt();
        if (currentPage == CrudPage.LIST) {
            loadList(true);
        } else {
            navigate(CrudPage.LIST);
        }
        return this;
    }

    @Override
    public Crud<T> setConfirmHandler(Predicate<String> confirmHandler) {
        this.confirmHandler = Objects.requireNonNull(confirmHandler, "confirmHandler");
        return this;
    }

    @Override
    public boolean awaitIdle(long timeoutMillis) {
        long deadline = System.currentTimeMillis() + Math.max(0, timeoutMillis);
        synchronized (workLock) {
            while (pendingWork > 0) {
                long remaining = deadline - System.currentTimeMillis();
                if (remaining <= 0) {
                    return false;
                }
                try {
                    workLock.wait(remaining);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    return false;
                }
            }
        }
        if (!SwingUtilities.isEventDispatchThread()) {
            try {
                SwingUtilities.invokeAndWait(() -> {
                });
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return false;
            } catch (java.lang.reflect.InvocationTargetException ex) {
                throw new IllegalStateException("Failed to flush the event dispatch thread", ex);
            }
        }
        return true;
    }

    @Override
    public boolean isLoading() {
        synchronized (workLock) {
            return pendingWork > 0;
        }
    }

    // Package-private seams for headless tests.

    SwingDataGrid<T> listTable() {
        return table;
    }

    void setField(String label, String value) {
        editorFor(label).write().accept(value);
    }

    String fieldValue(String label) {
        return editorFor(label).read().get();
    }

    boolean saveForm() {
        ensureBuilt();
        if (currentPage != CrudPage.CREATE && currentPage != CrudPage.EDIT) {
            return false;
        }
        String error = validateForm();
        if (error != null) {
            formErrorLabel.setText(error);
            return false;
        }
        for (CrudField<T> field : fields) {
            field.writeTo(formSeed, editors.get(field).read().get());
        }
        Object id = currentId;
        T values = formSeed;
        Callable<T> save = currentPage == CrudPage.CREATE
                ? () -> dataSource.create(values)
                : () -> dataSource.update(id, values);
        runAsync("Saving...", save, saved -> {
            formErrorLabel.setText(" ");
            invalidateCache();
            navigate(CrudPage.LIST);
        }, ex -> {
            formErrorLabel.setText(message(ex));
            setStatus("Could not save: " + message(ex));
        });
        return true;
    }

    void requestDelete(Object id) {
        ensureBuilt();
        if (id == null) {
            return;
        }
        if (!confirmHandler.test("Delete this item?")) {
            return;
        }
        runAsync("Deleting...", () -> {
            dataSource.delete(id);
            return null;
        }, ignored -> {
            invalidateCache();
            if (currentPage == CrudPage.SHOW) {
                navigate(CrudPage.LIST);
            } else {
                loadList(true);
            }
        }, ex -> setStatus("Could not delete: " + message(ex)));
    }

    String statusText() {
        return statusLabel.getText();
    }

    JButton rootPathButton() {
        return rootPathButton;
    }

    String formErrorText() {
        return formErrorLabel.getText().trim();
    }

    String showText() {
        StringBuilder text = new StringBuilder();
        collectLabelText(showRows, text);
        return text.toString();
    }

    private static void collectLabelText(java.awt.Component component, StringBuilder text) {
        if (component instanceof JLabel label) {
            if (text.length() > 0) {
                text.append(" | ");
            }
            text.append(label.getText());
        }
        if (component instanceof java.awt.Container container) {
            for (java.awt.Component child : container.getComponents()) {
                collectLabelText(child, text);
            }
        }
    }

    private void validateConfig() {
        if (dataSource == null) {
            throw new IllegalStateException("dataSource is required");
        }
        if (rootPath == null || !rootPath.startsWith("/") || rootPath.isBlank()) {
            throw new IllegalStateException("rootPath must start with /");
        }
        if (initialPageSize < 1) {
            throw new IllegalStateException("initialPageSize must be positive");
        }
        if (columns.isEmpty()) {
            throw new IllegalStateException("columns are required");
        }
        if (fields.isEmpty()) {
            throw new IllegalStateException("fields are required");
        }
        if (idOf == null) {
            throw new IllegalStateException("idOf is required");
        }
        if (defaultValues == null) {
            throw new IllegalStateException("defaultValues are required");
        }
        for (CrudPage page : pageTitles.keySet()) {
            if (page == CrudPage.LIST) {
                throw new IllegalStateException("pageTitles does not apply to LIST");
            }
        }
    }

    private void ensureBuilt() {
        if (!built) {
            throw new IllegalStateException("Crud is not built");
        }
    }

    private void buildUi() {
        root = new JPanel(new BorderLayout(0, Theme.GAP));
        root.setBackground(Theme.background());
        root.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));

        JPanel header = new JPanel(new BorderLayout(0, 4));
        header.setOpaque(false);
        rootPathButton = new JButton(resourceTitle);
        rootPathButton.setBorderPainted(false);
        rootPathButton.setContentAreaFilled(false);
        rootPathButton.setFocusPainted(false);
        rootPathButton.setFont(Theme.FONT.deriveFont(12f));
        rootPathButton.setForeground(Theme.mutedText());
        rootPathButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        rootPathButton.setToolTipText("Back to list");
        rootPathButton.addActionListener(e -> navigate(CrudPage.LIST));
        breadcrumbSeparator = new JLabel(" / ");
        breadcrumbSeparator.setForeground(Theme.mutedText());
        breadcrumbTailLabel = new JLabel();
        breadcrumbTailLabel.setFont(Theme.FONT.deriveFont(12f));
        breadcrumbTailLabel.setForeground(Theme.mutedText());
        JPanel breadcrumb = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        breadcrumb.setOpaque(false);
        breadcrumb.add(rootPathButton);
        breadcrumb.add(breadcrumbSeparator);
        breadcrumb.add(breadcrumbTailLabel);
        titleLabel = new JLabel();
        titleLabel.setFont(Theme.TITLE_FONT.deriveFont(24f));
        titleLabel.setForeground(Theme.text());
        statusLabel = new JLabel(" ");
        statusLabel.setForeground(Theme.mutedText());
        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new javax.swing.BoxLayout(titleBlock, javax.swing.BoxLayout.Y_AXIS));
        breadcrumb.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        titleLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        statusLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        titleBlock.add(breadcrumb);
        titleBlock.add(titleLabel);
        header.add(titleBlock, BorderLayout.NORTH);
        header.add(statusLabel, BorderLayout.SOUTH);

        cardPanel = new JPanel(cards);
        cardPanel.setOpaque(false);
        listCard = buildListCard();
        formCard = buildFormCard();
        showCard = buildShowCard();
        cardPanel.add(listCard, CrudPage.LIST.name());
        cardPanel.add(formCard, "FORM");
        cardPanel.add(showCard, CrudPage.SHOW.name());

        root.add(header, BorderLayout.NORTH);
        root.add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel buildListCard() {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.GAP));
        panel.setBackground(Theme.background());

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JButton refreshButton = new JButton();
        refreshButton.setIcon(ui.icon(MaterialIcon.REFRESH).fontSize(18).titleAccess("Refresh"));
        refreshButton.setToolTipText("Refresh");
        refreshButton.setBorderPainted(false);
        refreshButton.setContentAreaFilled(false);
        refreshButton.setFocusPainted(false);
        refreshButton.setForeground(Theme.text());
        refreshButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        refreshButton.addActionListener(e -> refresh());
        JButton createButton = new JButton("CREATE NEW");
        createButton.setIcon(ui.icon(MaterialIcon.ADD).fontSize(16));
        createButton.setBackground(Theme.accent());
        createButton.setForeground(Theme.surface());
        createButton.setFocusPainted(false);
        createButton.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        createButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        createButton.addActionListener(e -> navigate(CrudPage.CREATE));
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(createButton);
        toolbar.add(refreshButton, BorderLayout.WEST);
        toolbar.add(right, BorderLayout.EAST);

        table = new SwingDataGrid<>();
        table.columns(columns);
        int actionColumn = columns.size();
        table.addColumn(actionColumn());
        table.pageSize(initialPageSize);
        table.onRowDoubleClick(item -> {
            if (item != null && idOf != null) {
                navigate(CrudPage.SHOW, idOf.apply(item));
            }
        });
        JTable swingTable = table.tableComponent();
        swingTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                int row = swingTable.rowAtPoint(e.getPoint());
                int viewColumn = swingTable.columnAtPoint(e.getPoint());
                if (row < 0 || viewColumn < 0) {
                    return;
                }
                int modelColumn = swingTable.convertColumnIndexToModel(viewColumn);
                if (modelColumn != actionColumn) {
                    return;
                }
                Object value = swingTable.getModel().getValueAt(row, modelColumn);
                @SuppressWarnings("unchecked")
                T item = (T) value;
                if (item == null) {
                    return;
                }
                Rectangle cell = swingTable.getCellRect(row, viewColumn, true);
                int localX = e.getX() - cell.x;
                if (localX < cell.width / 2) {
                    navigate(CrudPage.EDIT, idOf.apply(item));
                } else {
                    requestDelete(idOf.apply(item));
                }
            }
        });

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(table.peer(), BorderLayout.CENTER);
        return panel;
    }

    private Column<T, Object> actionColumn() {
        TableCellRenderer renderer = (table, value, isSelected, hasFocus, row, column) -> {
            JPanel panel = new JPanel(new GridLayout(1, 2, 0, 0));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? table.getSelectionBackground() : Theme.surface());
            JLabel edit = new JLabel(ui.icon(MaterialIcon.EDIT)
                    .fontSize(18).color(IconColor.PRIMARY).titleAccess("Edit"), JLabel.CENTER);
            JLabel delete = new JLabel(ui.icon(MaterialIcon.DELETE)
                    .fontSize(18).color(IconColor.ERROR).titleAccess("Delete"), JLabel.CENTER);
            panel.add(edit);
            panel.add(delete);
            return panel;
        };
        return Column.<T, Object>of("", Object.class, item -> item)
                .width(80)
                .sortable(false)
                .hideable(false)
                .formatter(item -> "")
                .renderer(renderer);
    }

    private JPanel buildFormCard() {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.GAP));
        panel.setBackground(Theme.background());
        formRows.setBackground(Theme.background());
        formRows.setBorder(BorderFactory.createEmptyBorder(Theme.GAP, 0, 0, 0));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        formErrorLabel.setForeground(Theme.danger());
        bottom.add(formErrorLabel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        buttons.setOpaque(false);
        JButton cancel = new JButton("Cancel");
        JButton save = new JButton("Save");
        cancel.addActionListener(e -> navigate(CrudPage.LIST));
        save.addActionListener(e -> saveForm());
        buttons.add(cancel);
        buttons.add(save);
        bottom.add(buttons, BorderLayout.EAST);

        panel.add(formRows, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildShowCard() {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.GAP));
        panel.setBackground(Theme.background());
        showRows.setBackground(Theme.background());
        showRows.setBorder(BorderFactory.createEmptyBorder(Theme.GAP, 0, 0, Theme.GAP));
        showRows.setLayout(new javax.swing.BoxLayout(showRows, javax.swing.BoxLayout.Y_AXIS));

        JPanel bottom = new JPanel(new BorderLayout(0, Theme.GAP));
        bottom.setOpaque(false);
        bottom.add(new javax.swing.JSeparator(), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        buttons.setOpaque(false);
        JButton edit = new JButton("EDIT");
        edit.setIcon(ui.icon(MaterialIcon.EDIT).fontSize(16));
        edit.setBackground(Theme.accent());
        edit.setForeground(Theme.surface());
        edit.setFocusPainted(false);
        edit.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        edit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        edit.addActionListener(e -> {
            if (currentId != null) {
                navigate(CrudPage.EDIT, currentId);
            }
        });
        JButton delete = new JButton("Delete");
        delete.setIcon(ui.icon(MaterialIcon.DELETE).fontSize(16));
        delete.setBackground(Theme.border());
        delete.setForeground(Theme.text());
        delete.setFocusPainted(false);
        delete.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        delete.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        delete.addActionListener(e -> requestDelete(currentId));
        buttons.add(edit);
        buttons.add(delete);
        bottom.add(buttons, BorderLayout.CENTER);

        panel.add(showRows, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private void populateForm() {
        for (CrudField<T> field : fields) {
            CrudField.Editor editor = field.editorFactory().apply(ui);
            editors.put(field, editor);

            GridBagConstraints left = new GridBagConstraints();
            left.gridx = 0;
            left.gridy = editors.size() - 1;
            left.anchor = GridBagConstraints.LINE_END;
            left.insets = new Insets(4, 0, 4, 8);
            JLabel label = new JLabel(field.label());
            label.setForeground(Theme.text());

            GridBagConstraints right = new GridBagConstraints();
            right.gridx = 1;
            right.gridy = editors.size() - 1;
            right.weightx = 1;
            right.fill = GridBagConstraints.HORIZONTAL;
            right.insets = new Insets(4, 0, 4, 0);

            formRows.add(label, left);
            formRows.add(editor.component(), right);
        }
    }

    private void prepareCreateForm() {
        T seed = defaultValues.get();
        if (seed == null) {
            throw new IllegalStateException("defaultValues returned null");
        }
        formSeed = seed;
        for (CrudField<T> field : fields) {
            editors.get(field).write().accept(field.valueOf(seed));
        }
        formErrorLabel.setText(" ");
    }

    private void prepareEditForm(T item) {
        formSeed = item;
        for (CrudField<T> field : fields) {
            editors.get(field).write().accept(field.valueOf(item));
        }
        formErrorLabel.setText(" ");
    }

    private void prepareShow(T item) {
        showRows.removeAll();
        Object id = idOf == null || item == null ? null : idOf.apply(item);
        if (id != null) {
            addShowRow("ID", String.valueOf(id));
        }
        for (CrudField<T> field : fields) {
            addShowRow(field.label(), field.valueOf(item));
        }
        showRows.revalidate();
        showRows.repaint();
    }

    private void addShowRow(String label, String value) {
        JPanel block = new JPanel();
        block.setOpaque(false);
        block.setLayout(new javax.swing.BoxLayout(block, javax.swing.BoxLayout.Y_AXIS));
        block.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        block.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        JLabel name = new JLabel(label);
        name.setFont(Theme.FONT.deriveFont(12f));
        name.setForeground(Theme.mutedText());
        JLabel text = new JLabel(value == null ? "" : value);
        text.setFont(Theme.FONT.deriveFont(14f));
        text.setForeground(Theme.text());
        name.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        text.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        block.add(name);
        block.add(text);
        showRows.add(block);
    }

    private String validateForm() {
        for (CrudField<T> field : fields) {
            String error = field.validateValue(editors.get(field).read().get());
            if (error != null && !error.isBlank()) {
                return error;
            }
        }
        return null;
    }

    private CrudField.Editor editorFor(String label) {
        for (Map.Entry<CrudField<T>, CrudField.Editor> entry : editors.entrySet()) {
            if (entry.getKey().label().equals(label)) {
                return entry.getValue();
            }
        }
        throw new IllegalArgumentException("Unknown field: " + label);
    }

    private void loadList(boolean force) {
        if (!force && dataSourceCache != null) {
            Optional<Object> hit = dataSourceCache.get(rootPath);
            if (hit.isPresent()) {
                @SuppressWarnings("unchecked")
                List<T> cached = (List<T>) hit.get();
                applyList(cached);
                setStatus(cached.isEmpty() ? "No items yet" : cached.size() + " items");
                return;
            }
        }
        runAsync("Loading...", dataSource::list, rows -> {
            List<T> safe = rows == null ? List.of() : List.copyOf(rows);
            applyList(safe);
            if (dataSourceCache != null) {
                dataSourceCache.put(rootPath, safe);
            }
            setStatus(safe.isEmpty() ? "No items yet" : safe.size() + " items");
        }, ex -> setStatus("Could not load: " + message(ex)));
    }

    private void applyList(List<T> items) {
        table.rows(items);
    }

    private void loadItemFor(CrudPage page, Object id) {
        runAsync("Loading...", () -> dataSource.getOne(id), item -> {
            if (item == null) {
                setStatus("Not found");
                return;
            }
            currentPage = page;
            currentId = id;
            if (page == CrudPage.EDIT) {
                prepareEditForm(item);
                setHeaderTitle(titleFor(CrudPage.EDIT, id), true);
                cards.show(cardPanel, "FORM");
            } else {
                prepareShow(item);
                setHeaderTitle(titleFor(CrudPage.SHOW, id), true);
                cards.show(cardPanel, CrudPage.SHOW.name());
            }
            setStatus("");
        }, ex -> setStatus("Could not load item: " + message(ex)));
    }

    private Object requireId(Object id) {
        if (id == null) {
            throw new IllegalArgumentException(currentPage + " requires an id");
        }
        return id;
    }

    private boolean askDeleteConfirmation(String message) {
        return JOptionPane.showConfirmDialog(root, message, "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void invalidateCache() {
        if (dataSourceCache != null) {
            dataSourceCache.invalidate(rootPath);
        }
    }

    private void setHeaderTitle(String title, boolean subPage) {
        titleLabel.setText(title);
        breadcrumbSeparator.setVisible(subPage);
        breadcrumbTailLabel.setVisible(subPage);
        breadcrumbTailLabel.setText(subPage ? title : "");
    }

    private void setStatus(String message) {
        statusLabel.setText(message == null ? "" : message);
    }

    private <R> void runAsync(String busyMessage, Callable<R> task,
                              Consumer<R> onSuccess, Consumer<Throwable> onError) {
        setStatus(busyMessage);
        synchronized (workLock) {
            pendingWork++;
        }
        SwingWorker<R, Void> worker = new SwingWorker<>() {
            @Override
            protected R doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception ex) {
                    onError.accept(unwrap(ex));
                } finally {
                    synchronized (workLock) {
                        pendingWork--;
                        workLock.notifyAll();
                    }
                }
            }
        };
        worker.execute();
    }

    private static Throwable unwrap(Throwable ex) {
        if (ex instanceof ExecutionException || ex instanceof CompletionException) {
            return ex.getCause() == null ? ex : unwrap(ex.getCause());
        }
        return ex;
    }

    private static String message(Throwable ex) {
        String message = ex.getMessage();
        return message == null || message.isBlank() ? ex.getClass().getSimpleName() : message;
    }

    private String titleFor(CrudPage page, Object id) {
        Function<Object, String> custom = pageTitles.get(page);
        if (custom != null) {
            String title = custom.apply(id);
            return title == null ? "" : title;
        }
        return switch (page) {
            case LIST -> resourceTitle;
            case CREATE -> "Create " + resourceTitle;
            case EDIT -> "Edit " + resourceTitle + " " + id;
            case SHOW -> "Show " + resourceTitle + " " + id;
        };
    }

    private static String resourceTitle(String rootPath) {
        String segment = rootPath.substring(rootPath.lastIndexOf('/') + 1);
        if (segment.isBlank()) {
            segment = "item";
        }
        return Character.toUpperCase(segment.charAt(0)) + segment.substring(1);
    }
}
