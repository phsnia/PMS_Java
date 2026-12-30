package com.example.pms_java.Presentation.Components.ImportExport;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * @brief Writes a table of cells to a `.csv` or `.xlsx` file.
 * A failure leaves an existing file unchanged. Call `write` off the event dispatch thread.
 */
public final class TabularWriter {
    private char delimiter = ',';
    private boolean utf8WithBom;

    /**
     * @brief Creates a writer with a comma as the CSV delimiter and no byte order mark.
     */
    public TabularWriter() {
    }

    /**
     * @brief Sets the character between CSV values; it has no effect on `.xlsx` files.
     */
    public TabularWriter delimiter(char delimiter) {
        this.delimiter = delimiter;
        return this;
    }

    /**
     * @brief Sets whether a CSV file starts with a byte order mark, by which Excel recognizes UTF-8.
     */
    public TabularWriter utf8WithBom(boolean utf8WithBom) {
        this.utf8WithBom = utf8WithBom;
        return this;
    }

    /**
     * @brief Writes the file, replacing an existing one.
     * @param path target whose extension selects the format
     * @param headers column titles, or an empty list for a file without them
     * @param rows cells of each row. A `Number` becomes a numeric cell in `.xlsx` unless Excel would
     * round it; everything else is written as text, and `null` as an empty cell
     * @raise TabularException when the extension is unknown or the content does not fit the format
     * @raise IOException when the file cannot be written, for example because Excel has it open
     */
    public void write(Path path, List<String> headers, List<? extends List<?>> rows) throws IOException {
        TabularFormat format = TabularFormat.fromPath(path);
        TabularCodec codec = format == TabularFormat.CSV
                ? new CsvTabularCodec(delimiter, utf8WithBom) : new XlsxTabularCodec();
        Path parent = path.toAbsolutePath().getParent();
        if (parent == null) {
            throw new TabularException("The export location is not a directory.");
        }
        // A sibling file first, so that a failure cannot truncate an existing target.
        Path temp;
        try {
            temp = Files.createTempFile(parent, ".hms-export-", format.extension());
        } catch (IOException ex) {
            throw new TabularException("Could not create a temporary export file: "
                    + ex.getMessage(), ex);
        }
        boolean moved = false;
        try {
            codec.write(temp, headers, rows);
            try {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } finally {
            if (!moved) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException ignored) {
                    // Keep the original failure.
                }
            }
        }
    }
}
