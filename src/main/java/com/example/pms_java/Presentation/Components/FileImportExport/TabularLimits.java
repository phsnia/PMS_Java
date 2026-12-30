package com.example.pms_java.Presentation.Components.FileImportExport;

/**
 * @brief Bounds applied before trusting an imported file.
 */
final class TabularLimits {

    static final int MAX_DATA_ROWS = 10_000;
    static final int MAX_CELLS = 250_000;
    static final long MAX_FILE_BYTES = 20L * 1024 * 1024;

    private TabularLimits() {
    }
}
