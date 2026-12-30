package com.example.pms_java.Presentation.Components.DataGrid;

import java.util.Comparator;
import java.util.function.Function;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;

/**
 * @brief Describes one grid column: title, value type, getter, and optional formatting, comparison, rendering, editing, and preferred width.
 * @param <T> row item type
 * @param <V> cell value type
 */
public final class Column<T, V> {
    private final String title;
    private final Class<V> valueType;
    private final Function<T, V> getter;

    private Function<? super V, String> formatter;
    private Comparator<? super V> comparator;
    private TableCellRenderer renderer;
    private TableCellEditor editor;
    private int preferredWidth = 120;
    private boolean sortable = true;
    private boolean hideable = true;
    private boolean disableExport = false;

    /**
     * @brief Creates a column.
     * @param title header text
     * @param valueType cell value type
     * @param getter reads the cell value from a row item
     * @raise IllegalArgumentException when an argument is `null`
     */
    public Column(String title, Class<V> valueType, Function<T, V> getter) {
        if (title == null || valueType == null || getter == null) {
            throw new IllegalArgumentException("title, valueType and getter are required");
        }
        this.title = title;
        this.valueType = valueType;
        this.getter = getter;
    }

    /**
     * @brief Creates a column; same as the constructor, with inferred type arguments.
     */
    public static <T, V> Column<T, V> of(String title, Class<V> type, Function<T, V> getter) {
        return new Column<>(title, type, getter);
    }

    /**
     * @brief Sets how non-null values are turned into display text; `null` uses `String.valueOf`.
     */
    public Column<T, V> formatter(Function<? super V, String> formatter) {
        this.formatter = formatter;
        return this;
    }

    /**
     * @brief Sets the sort order of non-null values; `null` uses their natural order.
     */
    public Column<T, V> comparator(Comparator<? super V> comparator) {
        this.comparator = comparator;
        return this;
    }

    /**
     * @brief Sets a custom cell renderer; `null` uses the table default.
     */
    public Column<T, V> renderer(TableCellRenderer renderer) {
        this.renderer = renderer;
        return this;
    }

    /**
     * @brief Stores a custom cell editor.
     * @note It currently has no effect: `SwingDataGrid` cells are read-only.
     */
    public Column<T, V> editor(TableCellEditor editor) {
        this.editor = editor;
        return this;
    }

    /**
     * @brief Sets the preferred width in pixels, default `120`.
     * @raise IllegalArgumentException when not positive
     */
    public Column<T, V> width(int width) {
        if (width < 1) {
            throw new IllegalArgumentException("width must be positive");
        }
        this.preferredWidth = width;
        return this;
    }

    /**
     * @brief Sets whether clicking the header sorts by this column, default `true`.
     */
    public Column<T, V> sortable(boolean sortable) {
        this.sortable = sortable;
        return this;
    }

    /**
     * @brief Sets whether the user can hide this column, default `true`.
     */
    public Column<T, V> hideable(boolean hideable) {
        this.hideable = hideable;
        return this;
    }

    /**
     * @brief Sets whether this column is left out of exports, default `false`.
     */
    public Column<T, V> disableExport(boolean disableExport) {
        this.disableExport = disableExport;
        return this;
    }

    /**
     * @brief Returns the header text.
     */
    public String title() {
        return title;
    }

    /**
     * @brief Returns the cell value type.
     */
    public Class<V> valueType() {
        return valueType;
    }

    /**
     * @brief Reads this column's value from a row item.
     */
    public V valueOf(T item) {
        return getter.apply(item);
    }

    /**
     * @brief Formats a cell value for display; `null` becomes empty.
     * @raise ClassCastException when the value is not of this column's type
     */
    public String format(Object value) {
        if (value == null) {
            return "";
        }
        V typedValue = valueType.cast(value);
        if (formatter != null) {
            String result = formatter.apply(typedValue);
            return result == null ? "" : result;
        }
        return String.valueOf(value);
    }

    /**
     * @brief Compares two row items by this column; `null` values sort first.
     * Values that are not `Comparable` are compared as case-insensitive text.
     */
    public int compare(T first, T second) {
        V a = valueOf(first);
        V b = valueOf(second);
        if (a == b) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        if (comparator != null) {
            return comparator.compare(a, b);
        }
        if (a instanceof Comparable<?>) {
            @SuppressWarnings("unchecked")
            Comparable<Object> comparable = (Comparable<Object>) a;
            return comparable.compareTo(b);
        }
        return String.CASE_INSENSITIVE_ORDER.compare(String.valueOf(a), String.valueOf(b));
    }

    TableCellRenderer cellRenderer() {
        return renderer;
    }

    TableCellEditor cellEditor() {
        return editor;
    }

    boolean isSortable() {
        return sortable;
    }

    boolean isExportDisabled() {
        return disableExport;
    }

    boolean isHideable() {
        return hideable;
    }

    int preferredWidth() {
        return preferredWidth;
    }
}