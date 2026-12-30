package com.example.pms_java.Presentation.Components.DataGrid;

/**
 * @brief Rows that a `DataGrid` exports: `SELECTED_OR_FILTERED` (the selected rows, or the filtered rows of every page when nothing is selected), `CURRENT_PAGE`, `FILTERED` or `ALL`.
 * They are always exported in the sorted order.
 */
public enum ExportRows {
    SELECTED_OR_FILTERED,
    CURRENT_PAGE,
    FILTERED,
    ALL
}
