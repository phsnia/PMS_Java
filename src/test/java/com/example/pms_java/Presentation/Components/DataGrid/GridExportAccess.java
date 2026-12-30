package com.example.pms_java.Presentation.Components.DataGrid;

import java.nio.file.Path;

/**
 * Lets tests of other packages answer the file dialog of an export.
 */
public final class GridExportAccess {

    private GridExportAccess() {
    }

    public static void acceptSuggestedNameIn(SwingDataGrid<?> grid, Path folder) {
        grid.export().chooser = (format, name) -> folder.resolve(name);
    }
}
