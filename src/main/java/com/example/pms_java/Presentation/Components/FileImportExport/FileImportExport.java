package com.example.pms_java.Presentation.Components.FileImportExport;

import javax.swing.JComponent;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * @brief Import/export actions for a typed table.
 * The screen supplies the export schema, a stable item snapshot supplier, an import row
 * mapper, and the confirmed-row handler. The component owns file selection, CSV/XLSX handling,
 * preview, validation display, and background I/O.
 * @param <T> row item type
 * @param <P> Swing peer type exposed by `peer()`
 */
public interface FileImportExport<T, P extends JComponent> {

    /**
     * @brief Defines the ordered export columns and the required import headers.
     */
    FileImportExport<T, P> setColumns(List<TabularColumn<T>> columns);

    /**
     * @brief Supplies the full item set for export.
     * The supplier is called on the EDT and its result is snapshotted before the background export
     * starts.
     */
    FileImportExport<T, P> setItems(Supplier<List<T>> items);

    /**
     * @brief Maps each imported file row to an item or a validation error.
     */
    FileImportExport<T, P> setRowMapper(TabularRowMapper<T> mapper);

    /**
     * @brief Receives the confirmed valid rows exactly once per confirmed import.
     * The handler decides whether to append, replace, or persist them.
     */
    FileImportExport<T, P> setImportHandler(Consumer<List<T>> handler);

    /**
     * @brief Enables or disables both actions.
     * A busy component stays disabled.
     */
    FileImportExport<T, P> setEnabled(boolean enabled);

    /**
     * @brief Toolbar with Import, Export, and status text.
     */
    P peer();
}
