package com.example.pms_java.Presentation.Components.ImportExport;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * @brief Package-private format codec.
 * Implementations hide the CSV and POI libraries from the public component API and return raw
 * strings plus structural errors.
 */
interface TabularCodec {

    Result read(Path path) throws IOException;

    /**
     * Writes text, and numbers where the format has them; empty headers write no header row.
     */
    void write(Path path, List<String> headers, List<? extends List<?>> rows) throws IOException;

    /**
     * Raw file contents plus errors that prevent a row from being mapped.
     */
    record Result(List<String> headers, List<Row> rows, List<TabularRowError> errors) {

        public Result {
            headers = List.copyOf(headers);
            rows = List.copyOf(rows);
            errors = List.copyOf(errors);
        }
    }

    /**
     * One non-blank data row with a 1-based source row number.
     */
    record Row(int rowNumber, List<String> values) {

        public Row {
            if (rowNumber < 1) {
                throw new IllegalArgumentException("rowNumber must be positive");
            }
            values = List.copyOf(values);
        }
    }
}
