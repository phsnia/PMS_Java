package com.example.pms_java.Presentation.Components.DataGrid;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * @brief Options of one `DataGrid` export, modelled on the export options of MUI X.
 * The same class serves CSV, Excel and print; an option that a format does not have is ignored.
 * Setters return these options for chaining. Set them before passing them to the grid.
 * @param <T> row type
 */
public final class ExportOptions<T> {
    String fileName;
    boolean allColumns;
    List<String> fields;
    ExportRows rows = ExportRows.SELECTED_OR_FILTERED;
    Supplier<List<T>> rowSupplier;
    boolean includeHeaders = true;
    char delimiter = ',';
    boolean utf8WithBom;
    boolean escapeFormulas = true;
    boolean hideFooter;
    boolean disableToolbarButton;

    /**
     * @brief Creates options with the defaults.
     */
    public ExportOptions() {
    }

    /**
     * @brief Sets the suggested file name without extension, or the title of a printout.
     * The default is `DataGrid.exportFileName`.
     */
    public ExportOptions<T> fileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    /**
     * @brief Sets whether hidden columns are exported too, default `false`.
     * Columns with `disableExport` stay out.
     */
    public ExportOptions<T> allColumns(boolean allColumns) {
        this.allColumns = allColumns;
        return this;
    }

    /**
     * @brief Sets the exact columns and their order, overriding `allColumns` and `disableExport`.
     * @param titles column titles; an unknown one makes the export fail
     */
    public ExportOptions<T> fields(String... titles) {
        this.fields = List.of(titles);
        return this;
    }

    /**
     * @brief Sets which rows are exported, default `SELECTED_OR_FILTERED`.
     */
    public ExportOptions<T> rowsToExport(ExportRows rows) {
        this.rows = Objects.requireNonNull(rows, "rows");
        this.rowSupplier = null;
        return this;
    }

    /**
     * @brief Exports the rows of a supplier instead of those of the grid.
     * @param rows called on the event dispatch thread when the export menu opens and when the export starts
     */
    public ExportOptions<T> rowsToExport(Supplier<List<T>> rows) {
        this.rowSupplier = Objects.requireNonNull(rows, "rows");
        return this;
    }

    /**
     * @brief Sets whether a CSV or Excel file starts with the column titles, default `true`.
     */
    public ExportOptions<T> includeHeaders(boolean includeHeaders) {
        this.includeHeaders = includeHeaders;
        return this;
    }

    /**
     * @brief CSV: sets the character between values, default a comma.
     * @raise IllegalArgumentException for a quote or a line break
     */
    public ExportOptions<T> delimiter(char delimiter) {
        if (delimiter == '"' || delimiter == '\n' || delimiter == '\r') {
            throw new IllegalArgumentException("A quote or a line break cannot separate CSV values");
        }
        this.delimiter = delimiter;
        return this;
    }

    /**
     * @brief CSV: sets whether the file starts with a byte order mark, default `false`.
     * Excel needs it to show Vietnamese text correctly.
     */
    public ExportOptions<T> utf8WithBom(boolean utf8WithBom) {
        this.utf8WithBom = utf8WithBom;
        return this;
    }

    /**
     * @brief CSV: sets whether text that a spreadsheet would run as a formula gets a leading apostrophe, default `true`.
     * Turn it off only when users cannot enter the exported text.
     */
    public ExportOptions<T> escapeFormulas(boolean escapeFormulas) {
        this.escapeFormulas = escapeFormulas;
        return this;
    }

    /**
     * @brief Print: sets whether the page number is left out, default `false`.
     */
    public ExportOptions<T> hideFooter(boolean hideFooter) {
        this.hideFooter = hideFooter;
        return this;
    }

    /**
     * @brief Sets whether this export is left out of the toolbar menu, default `false`.
     * It can still be started from code.
     */
    public ExportOptions<T> disableToolbarButton(boolean disableToolbarButton) {
        this.disableToolbarButton = disableToolbarButton;
        return this;
    }
}
