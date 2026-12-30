package com.example.pms_java.Presentation.Components.DataGrid;

import javax.swing.JComponent;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @brief Grid of typed rows modelled on the MUI X `DataGrid`: selection, quick filter, sorting, paging, column visibility and optional CRUD actions.
 * Setters return this grid for chaining. Row indices refer to `rows()`, not to the visible,
 * filtered or sorted rows. Handlers accept `null` to clear them.
 * @param <T> row type
 * @param <P> Swing peer type exposed by `peer()`
 */
public interface DataGrid<T, P extends JComponent> {

    /**
     * @brief Replaces every column and clears sorting and column visibility.
     */
    DataGrid<T, P> columns(List<Column<T, ?>> columns);

    /**
     * @brief Appends a column.
     */
    DataGrid<T, P> addColumn(Column<T, ?> column);

    /**
     * @brief Appends a column with default formatting and sorting.
     */
    <V> DataGrid<T, P> addColumn(String title, Class<V> type, Function<T, V> getter);

    /**
     * @brief Shows or hides a column. The quick filter ignores hidden columns.
     * @param column zero-based column, in the order the columns were added
     * @raise IndexOutOfBoundsException when the column is invalid
     */
    DataGrid<T, P> columnVisibility(int column, boolean visible);

    /**
     * @brief Hides the "Columns" control of the toolbar, default `false`.
     */
    DataGrid<T, P> disableColumnSelector(boolean disabled);

    /**
     * @brief Replaces every row and returns to the first page.
     * Rows that are still present, compared by identity, stay selected.
     * @param rows new rows, copied; `null` clears the grid
     */
    DataGrid<T, P> rows(List<T> rows);

    /**
     * @brief Returns an unmodifiable copy of every row, ignoring filtering, sorting and paging.
     */
    List<T> rows();

    /**
     * @brief Appends a row.
     */
    DataGrid<T, P> addRow(T row);

    /**
     * @brief Replaces a row; it stays selected if it was.
     * @raise IndexOutOfBoundsException when the index is invalid
     */
    DataGrid<T, P> updateRow(int index, T row);

    /**
     * @brief Removes a row.
     * @raise IndexOutOfBoundsException when the index is invalid
     */
    DataGrid<T, P> removeRow(int index);

    /**
     * @brief Returns one row.
     * @raise IndexOutOfBoundsException when the index is invalid
     */
    T rowAt(int index);

    /**
     * @brief Returns the number of rows, ignoring the quick filter.
     */
    int rowCount();

    /**
     * @brief Returns the number of rows that match the quick filter.
     */
    int filteredRowCount();

    /**
     * @brief Sets how rows can be selected, default `SINGLE`, and clears the selection.
     * @raise NullPointerException when `mode` is `null`
     */
    DataGrid<T, P> rowSelection(SelectionMode mode);

    /**
     * @brief Shows or hides a checkbox column, default hidden, and clears the selection.
     * Showing it switches to `MULTIPLE`; hiding it switches back to `SINGLE`. The header checkbox
     * selects every row that matches the quick filter, on all pages.
     */
    DataGrid<T, P> checkboxSelection(boolean enabled);

    /**
     * @brief Returns the selected rows of all pages, in the order of `rows()`.
     */
    List<T> rowSelectionModel();

    /**
     * @brief Sets the handler called with every selected row when the selection changes; the list can be empty.
     */
    DataGrid<T, P> onRowSelectionModelChange(Consumer<List<T>> handler);

    /**
     * @brief Sets the handler called with the row the user clicks; checkbox clicks are ignored.
     */
    DataGrid<T, P> onRowClick(Consumer<T> handler);

    /**
     * @brief Sets the handler called with the row the user double-clicks; checkbox clicks are ignored.
     */
    DataGrid<T, P> onRowDoubleClick(Consumer<T> handler);

    /**
     * @brief Turns sorting off for the whole grid, default `false`. Clicking a header sorts ascending, then descending, then not at all.
     */
    DataGrid<T, P> disableColumnSorting(boolean disabled);

    /**
     * @brief Sorts by one column.
     * @param column zero-based column; `-1` clears sorting
     * @raise IndexOutOfBoundsException when the column is invalid
     */
    DataGrid<T, P> sortModel(int column, boolean ascending);

    /**
     * @brief Filters rows by case-insensitive text and returns to the first page; `null` shows all.
     */
    DataGrid<T, P> quickFilter(String text);

    /**
     * @brief Sets the rows per page, default `10`, and returns to the first page.
     * @raise IllegalArgumentException when not positive
     */
    DataGrid<T, P> pageSize(int size);

    /**
     * @brief Sets the page sizes the user can choose, default `5, 10, 20`. The current size is always offered.
     * @raise IllegalArgumentException when a size is not positive
     */
    DataGrid<T, P> pageSizeOptions(int... sizes);

    /**
     * @brief Opens a page.
     * @param index zero-based page; values past the end open the last page
     * @raise IllegalArgumentException when negative
     */
    DataGrid<T, P> page(int index);

    /**
     * @brief Returns the zero-based index of the visible page.
     */
    int page();

    /**
     * @brief Returns the number of pages after filtering; `0` when nothing matches.
     */
    int pageCount();

    /**
     * @brief Shows or hides the "Loading..." overlay, default hidden.
     */
    DataGrid<T, P> loading(boolean loading);

    /**
     * @brief Returns whether the loading overlay is shown.
     */
    boolean isLoading();

    /**
     * @brief Sets the row height preset, default `STANDARD`.
     * @raise NullPointerException when `density` is `null`
     */
    DataGrid<T, P> density(DataGridDensity density);

    /**
     * @brief Shows or hides the toolbar with the quick filter, columns, Export and Add button, default shown.
     */
    DataGrid<T, P> showToolbar(boolean show);

    /**
     * @brief Hides the footer with the selection count and paging, default `false`.
     */
    DataGrid<T, P> hideFooter(boolean hide);

    /**
     * @brief Sets the options of the CSV export.
     */
    DataGrid<T, P> csvOptions(ExportOptions<T> options);

    /**
     * @brief Sets the options of the Excel export.
     */
    DataGrid<T, P> excelOptions(ExportOptions<T> options);

    /**
     * @brief Sets the options of the print export.
     */
    DataGrid<T, P> printOptions(ExportOptions<T> options);

    /**
     * @brief Sets the file name and print title for options without a `fileName`.
     * @param name name without extension; `null` suggests `table` and prints no title
     */
    DataGrid<T, P> exportFileName(String name);

    /**
     * @brief Asks where to save and writes a CSV file in the background; the grid shows the result.
     * Does nothing while another export is being written.
     * @raise IllegalArgumentException when the options name an unknown column
     */
    void exportDataAsCsv();

    /**
     * @brief Asks where to save and writes an `.xlsx` file in the background; the grid shows the result.
     * Does nothing while another export is being written.
     * @raise IllegalArgumentException when the options name an unknown column
     */
    void exportDataAsExcel();

    /**
     * @brief Opens the print dialog and prints the table; returns when it is printed or cancelled.
     * @raise IllegalArgumentException when the options name an unknown column
     */
    void exportDataAsPrint();

    /**
     * @brief Shows or hides the Add button and the row context menu, default hidden.
     */
    DataGrid<T, P> setCrudEnabled(boolean enabled);

    /**
     * @brief Sets the "Add" action.
     * @param handler returns the new row to append, or empty to change nothing, for example when it is saved asynchronously
     */
    DataGrid<T, P> setCreateHandler(Supplier<Optional<T>> handler);

    /**
     * @brief Sets the "Edit" action for the selected row.
     * @param handler receives the row and returns its replacement, or empty to change nothing
     */
    DataGrid<T, P> setEditHandler(Function<T, Optional<T>> handler);

    /**
     * @brief Sets the optional read-only "View" action for the selected row.
     */
    DataGrid<T, P> setShowHandler(Consumer<T> handler);

    /**
     * @brief Sets the handler called after the user confirms deletion, before the row is removed from the grid.
     * Screens use it to persist the deletion.
     */
    DataGrid<T, P> setDeleteHandler(Consumer<T> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    P peer();
}
