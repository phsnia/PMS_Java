package com.example.pms_java.Presentation.Components.FileImportExport;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @brief Shared validation and limit checks for both codecs.
 */
final class CodecSupport {

    private CodecSupport() {
    }

    static void checkFileSize(Path path) throws IOException {
        if (!Files.isRegularFile(path)) {
            throw new TabularException("The selected file does not exist.");
        }
        if (Files.size(path) > TabularLimits.MAX_FILE_BYTES) {
            throw new TabularException("The file is too large. The limit is 20 MB.");
        }
    }

    static List<String> trimTrailingBlankHeaders(List<String> headers) {
        int last = headers.size();
        while (last > 0 && headers.get(last - 1).isBlank()) {
            last--;
        }
        return new ArrayList<>(headers.subList(0, last));
    }

    static void validateHeaders(List<String> headers, String format) throws TabularException {
        if (headers.isEmpty()) {
            throw new TabularException("The " + format + " header row is empty.");
        }
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < headers.size(); i++) {
            String header = headers.get(i);
            if (header == null || header.isBlank()) {
                throw new TabularException("The " + format + " header in column " + (i + 1)
                        + " is blank.");
            }
            if (!seen.add(header)) {
                throw new TabularException("Duplicate " + format + " header: " + header);
            }
        }
    }

    static boolean isBlankRow(List<String> values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return false;
            }
        }
        return true;
    }

    static void checkRowLimit(int examinedRows, String format) throws TabularException {
        if (examinedRows > TabularLimits.MAX_DATA_ROWS) {
            throw new TabularException("The " + format + " file has too many data rows. "
                    + "The limit is " + TabularLimits.MAX_DATA_ROWS + ".");
        }
    }

    static void checkCellLimit(int rows, int columns, String format) throws TabularException {
        if ((long) rows * columns > TabularLimits.MAX_CELLS) {
            throw new TabularException("The " + format + " file has too many cells. "
                    + "The limit is " + TabularLimits.MAX_CELLS + ".");
        }
    }

    static void requireDataRows(int rows, int errors, String format) throws TabularException {
        if (rows == 0 && errors == 0) {
            throw new TabularException("The " + format + " file has no data rows.");
        }
    }
}
