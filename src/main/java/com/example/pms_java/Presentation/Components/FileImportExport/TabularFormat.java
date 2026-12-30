package com.example.pms_java.Presentation.Components.FileImportExport;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Objects;

/**
 * @brief File formats supported by the import/export component.
 * The format is chosen from the file extension; unknown extensions are rejected instead of
 * guessed.
 */
public enum TabularFormat {
    CSV(".csv"),
    XLSX(".xlsx");

    private final String extension;

    TabularFormat(String extension) {
        this.extension = extension;
    }

    /**
     * @brief Lower-case extension including the leading dot, for example `".csv"`.
     */
    public String extension() {
        return extension;
    }

    /**
     * @brief Resolves the format from the file name.
     * @raise TabularException when the extension is not `.csv` or `.xlsx`
     */
    public static TabularFormat fromPath(Path path) throws TabularException {
        Objects.requireNonNull(path, "path");
        Path name = path.getFileName();
        if (name == null) {
            throw new TabularException("The selected file has no file name.");
        }
        String lower = name.toString().toLowerCase(Locale.ROOT);
        for (TabularFormat format : values()) {
            if (lower.endsWith(format.extension)) {
                return format;
            }
        }
        throw new TabularException("Unsupported file type. Choose a .csv or .xlsx file.");
    }
}
