package com.example.pms_java.Presentation.Components.Crud;

import com.example.pms_java.Presentation.Components.Button.ButtonColor;
import com.example.pms_java.Presentation.Components.Button.ButtonSize;
import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.DataGrid.Column;
import com.example.pms_java.Presentation.Components.DataGrid.DataGrid;
import com.example.pms_java.Presentation.Components.DataGrid.ExportOptions;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.Feedback.Alert.AlertSeverity;
import com.example.pms_java.Presentation.Components.Feedback.Alert.SwingAlert;
import com.example.pms_java.Presentation.Components.Feedback.Dialog.SwingDialog;
import com.example.pms_java.Presentation.Components.Feedback.Progress.SwingCircularProgress;
import com.example.pms_java.Presentation.Components.Feedback.WrappedText;
import com.example.pms_java.Presentation.Components.Icon.IconColor;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Layout.Align;
import com.example.pms_java.Presentation.Components.Layout.BoxColor;
import com.example.pms_java.Presentation.Components.Layout.Justify;
import com.example.pms_java.Presentation.Components.Layout.SwingGrid;
import com.example.pms_java.Presentation.Components.Layout.SwingStack;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.TableCellRenderer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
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
    private Consumer<DataGrid<T, JPanel>> gridSetup = grid -> {
    };
    private final List<Column<T, ?>> columns = new ArrayList<>();
    private final List<CrudField<T>> fields = new ArrayList<>();
    private final Map<CrudPage, Function<Object, String>> pageTitles = new EnumMap<>(CrudPage.class);

    /**
     * Replaces the dialog when set.
     */
    private Predicate<String> confirmHandler;

    private boolean built;
    private JPanel root;
    private final CardLayout cards = new CardLayout();
    private JPanel cardPanel;
    private JLabel titleLabel;
    private SwingButton rootPathButton;
    private JLabel breadcrumbSeparator;
    private JLabel breadcrumbTailLabel;
    private final JLabel statusLabel = new JLabel(" ");
    private final SwingCircularProgress busy = ui.circularProgress().size(16);
    private final SwingAlert problem = ui.alert(AlertSeverity.ERROR, "");

    private SwingDataGrid<T> table;
    private String resourceTitle = "Items";

    private final SwingGrid formRows = ui.grid().gap(Theme.PAD);
    private final Map<CrudField<T>, CrudField.Editor> editors = new LinkedHashMap<>();
    private final SwingAlert formProblem = ui.alert(AlertSeverity.ERROR, "");
    private final SwingButton cancelButton = ui.button("Cancel").onClick(() -> navigate(CrudPage.LIST));
    private final SwingButton saveButton = ui.button("Save").variant(ButtonVariant.CONTAINED).onClick(this::saveForm);
    private String formError = "";
    private boolean saving;
    private T formSeed;

    private final SwingStack showRows = ui.stack().gap(Theme.PAD);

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
     * @brief Changes the grid of the list page, for example its export options or density.
     * @param setup called once by `build()`, after the view has set up the grid
     */
    public SwingCrud<T> dataGrid(Consumer<DataGrid<T, JPanel>> setup) {
        this.gridSetup = Objects.requireNonNull(setup, "setup");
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
        if (saving || !validateForm()) {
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
        setSaving(true);
        runAsync("Saving...", save, saved -> {
            setSaving(false);
            invalidateCache();
            navigate(CrudPage.LIST);
        }, ex -> {
            setSaving(false);
            setStatus("");
            showFormProblem("Could not save: " + message(ex));
        });
        return true;
    }

    /**
     * Pressing "Save" twice must not create two items.
     */
    private void setSaving(boolean saving) {
        this.saving = saving;
        saveButton.loading(saving);
        cancelButton.setEnabled(!saving);
    }

    void requestDelete(Object id) {
        ensureBuilt();
        if (id == null) {
            return;
        }
        String question = "Delete this item?";
        if (confirmHandler == null) {
            SwingDialog.confirm(root, question, "This cannot be undone.", "Delete", () -> delete(id));
        } else if (confirmHandler.test(question)) {
            delete(id);
        }
    }

    private void delete(Object id) {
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
        }, ex -> fail("Could not delete: " + message(ex), null));
    }

    String statusText() {
        return problem.peer().isVisible() ? problem.message() : statusLabel.getText().trim();
    }

    JButton rootPathButton() {
        return rootPathButton.peer();
    }

    String formErrorText() {
        return formError;
    }

    String showText() {
        StringBuilder text = new StringBuilder();
        collectLabelText(showRows.peer(), text);
        return text.toString();
    }

    private static void collectLabelText(java.awt.Component component, StringBuilder text) {
        if (component instanceof JLabel label) {
            text.append(label.getText()).append(": ");
        } else if (component instanceof WrappedText value) {
            text.append(value.text()).append(" | ");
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

        rootPathButton = ui.button(resourceTitle).size(ButtonSize.SMALL).color(ButtonColor.SECONDARY)
                .onClick(() -> navigate(CrudPage.LIST));
        rootPathButton.peer().setToolTipText("Back to list");
        breadcrumbSeparator = mutedLabel("/");
        breadcrumbTailLabel = mutedLabel("");
        titleLabel = new JLabel();
        titleLabel.setFont(Theme.TITLE_FONT.deriveFont(24f));
        titleLabel.setForeground(Theme.text());
        statusLabel.setForeground(Theme.mutedText());
        busy.peer().setVisible(false);
        problem.onClose(() -> problem.peer().setVisible(false));
        problem.peer().setVisible(false);
        JPanel header = ui.stack().gap(4).add(
                ui.row().gap(Theme.GAP).align(Align.CENTER)
                        .add(rootPathButton.peer(), breadcrumbSeparator, breadcrumbTailLabel).peer(),
                titleLabel,
                ui.row().gap(Theme.GAP).align(Align.CENTER).add(busy.peer(), statusLabel).peer(),
                problem.peer()).peer();

        cardPanel = new JPanel(cards);
        cardPanel.setOpaque(false);
        cardPanel.add(buildListCard(), CrudPage.LIST.name());
        cardPanel.add(buildFormCard(), "FORM");
        cardPanel.add(buildShowCard(), CrudPage.SHOW.name());

        root.add(header, BorderLayout.NORTH);
        root.add(cardPanel, BorderLayout.CENTER);
    }

    private static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.FONT.deriveFont(12f));
        label.setForeground(Theme.mutedText());
        return label;
    }

    /**
     * Card for the form and show pages; it scrolls, so that every field can be reached in a low window.
     */
    private JScrollPane scrollingCard(JComponent content) {
        JScrollPane scroll = new JScrollPane(ui.box(content).padding(Theme.PAD)
                .color(BoxColor.SURFACE).border(true).rounded(Theme.GAP).peer());
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        return scroll;
    }

    private JPanel buildListCard() {
        JPanel toolbar = ui.row().justify(Justify.SPACE_BETWEEN).add(
                ui.button("Refresh").startIcon(ui.icon(MaterialIcon.REFRESH).fontSize(18))
                        .onClick(this::refresh).peer(),
                ui.button("Create new").variant(ButtonVariant.CONTAINED)
                        .startIcon(ui.icon(MaterialIcon.ADD).fontSize(18))
                        .onClick(() -> navigate(CrudPage.CREATE)).peer()).peer();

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

        String segment = rootPath.substring(rootPath.lastIndexOf('/') + 1);
        table.exportFileName(segment.isBlank() ? "items" : segment);
        table.printOptions(new ExportOptions<T>().fileName(resourceTitle));
        gridSetup.accept(table);
        return ui.stack().gap(Theme.GAP).add(toolbar).grow(table.peer()).peer();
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
                .disableExport(true)
                .formatter(item -> "")
                .renderer(renderer);
    }

    private JComponent buildFormCard() {
        formProblem.peer().setVisible(false);
        return scrollingCard(ui.stack().gap(Theme.PAD).add(
                formRows.peer(),
                formProblem.peer(),
                ui.row().gap(Theme.GAP).justify(Justify.END).add(cancelButton.peer(), saveButton.peer()).peer())
                .peer());
    }

    private JComponent buildShowCard() {
        return scrollingCard(ui.stack().gap(24).add(
                showRows.peer(),
                ui.row().gap(Theme.GAP).add(
                        ui.button("Edit").variant(ButtonVariant.CONTAINED)
                                .startIcon(ui.icon(MaterialIcon.EDIT).fontSize(18))
                                .onClick(() -> navigate(CrudPage.EDIT, currentId)).peer(),
                        ui.button("Delete").color(ButtonColor.ERROR)
                                .startIcon(ui.icon(MaterialIcon.DELETE).fontSize(18))
                                .onClick(() -> requestDelete(currentId)).peer()).peer())
                .peer());
    }

    private void populateForm() {
        for (CrudField<T> field : fields) {
            CrudField.Editor editor = field.editorFactory().apply(ui);
            editors.put(field, editor);
            formRows.add(editor.component(), 12);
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
        clearFormErrors();
    }

    private void prepareEditForm(T item) {
        formSeed = item;
        for (CrudField<T> field : fields) {
            editors.get(field).write().accept(field.valueOf(item));
        }
        clearFormErrors();
    }

    private void prepareShow(T item) {
        showRows.peer().removeAll();
        Object id = idOf == null || item == null ? null : idOf.apply(item);
        if (id != null) {
            addShowRow("ID", String.valueOf(id));
        }
        for (CrudField<T> field : fields) {
            addShowRow(field.label(), field.valueOf(item));
        }
    }

    private void addShowRow(String label, String value) {
        WrappedText text = new WrappedText(Theme.FONT.deriveFont(14f), Theme::text);
        text.text(value);
        showRows.add(ui.stack().add(mutedLabel(label), text).peer());
    }

    /**
     * Checks every field and shows each message at its field where the editor supports that.
     */
    private boolean validateForm() {
        clearFormErrors();
        for (CrudField<T> field : fields) {
            CrudField.Editor editor = editors.get(field);
            String error = field.validateValue(editor.read().get());
            if (error == null || error.isBlank()) {
                continue;
            }
            if (editor.error() != null) {
                editor.error().accept(error);
            } else if (!formProblem.peer().isVisible()) {
                showFormProblem(error);
            }
            if (formError.isEmpty()) {
                formError = error;
            }
        }
        return formError.isEmpty();
    }

    private void showFormProblem(String message) {
        formError = message;
        formProblem.message(message).peer().setVisible(true);
    }

    private void clearFormErrors() {
        formError = "";
        formProblem.peer().setVisible(false);
        for (CrudField.Editor editor : editors.values()) {
            if (editor.error() != null) {
                editor.error().accept(null);
            }
        }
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
        table.loading(true);
        runAsync("Loading...", dataSource::list, rows -> {
            table.loading(false);
            List<T> safe = rows == null ? List.of() : List.copyOf(rows);
            applyList(safe);
            if (dataSourceCache != null) {
                dataSourceCache.put(rootPath, safe);
            }
            setStatus(safe.isEmpty() ? "No items yet" : safe.size() + " items");
        }, ex -> {
            table.loading(false);
            fail("Could not load: " + message(ex), () -> loadList(true));
        });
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
        }, ex -> fail("Could not load item: " + message(ex), () -> loadItemFor(page, id)));
    }

    private Object requireId(Object id) {
        if (id == null) {
            throw new IllegalArgumentException(currentPage + " requires an id");
        }
        return id;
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

    /**
     * Shows progress or a count, and removes the last problem.
     */
    private void setStatus(String message) {
        // A blank keeps the height of the line, so the page does not jump.
        statusLabel.setText(message.isEmpty() ? " " : message);
        problem.peer().setVisible(false);
    }

    /**
     * Shows a problem with a "Retry" button, or with a close button when `retry` is `null`.
     */
    private void fail(String message, Runnable retry) {
        setStatus("");
        problem.message(message).action(retry == null ? null
                : ui.button("Retry").size(ButtonSize.SMALL).color(ButtonColor.ERROR).onClick(retry).peer());
        problem.peer().setVisible(true);
    }

    private <R> void runAsync(String busyMessage, Callable<R> task,
                              Consumer<R> onSuccess, Consumer<Throwable> onError) {
        setStatus(busyMessage);
        synchronized (workLock) {
            pendingWork++;
        }
        busy.peer().setVisible(true);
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
                    busy.peer().setVisible(isLoading());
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
