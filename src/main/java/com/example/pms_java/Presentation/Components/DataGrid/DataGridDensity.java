package com.example.pms_java.Presentation.Components.DataGrid;

/**
 * @brief Row height preset for `DataGrid`: `COMPACT` (28 px), `STANDARD` (36 px) or `COMFORTABLE` (48 px).
 */
public enum DataGridDensity {
    COMPACT(28),
    STANDARD(36),
    COMFORTABLE(48);

    private final int rowHeight;

    DataGridDensity(int rowHeight) {
        this.rowHeight = rowHeight;
    }

    int rowHeight() {
        return rowHeight;
    }
}
