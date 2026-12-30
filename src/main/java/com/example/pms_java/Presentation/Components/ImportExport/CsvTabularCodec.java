package com.example.pms_java.Presentation.Components.ImportExport;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PushbackReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief UTF-8 CSV codec using Apache Commons CSV.
 * The library owns quoting and embedded-newline handling; this class only maps records to
 * strings and source row numbers.
 */
final class CsvTabularCodec implements TabularCodec {
    private final char delimiter;
    private final boolean utf8WithBom;

    CsvTabularCodec() {
        this(',', false);
    }

    /**
     * The options apply to writing only.
     */
    CsvTabularCodec(char delimiter, boolean utf8WithBom) {
        this.delimiter = delimiter;
        this.utf8WithBom = utf8WithBom;
    }

    @Override
    public Result read(Path path) throws IOException {
        CodecSupport.checkFileSize(path);
        try (Reader raw = new InputStreamReader(Files.newInputStream(path),
                StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT));
                PushbackReader reader = new PushbackReader(raw, 1)) {
            int first = reader.read();
            if (first != -1 && first != '\uFEFF') {
                reader.unread(first);
            }
            try (CSVParser parser = CSVFormat.DEFAULT.builder()
                    .setIgnoreEmptyLines(false)
                    .build()
                    .parse(reader)) {

                Iterator<CSVRecord> records = parser.iterator();
                if (!records.hasNext()) {
                    throw new TabularException("The CSV file is empty; expected a header row.");
                }

                CSVRecord headerRecord = records.next();
                List<String> headers = new ArrayList<>(headerRecord.size());
                for (int i = 0; i < headerRecord.size(); i++) {
                    String value = headerRecord.get(i);
                    headers.add(value == null ? "" : value.trim());
                }
                headers = CodecSupport.trimTrailingBlankHeaders(headers);
                CodecSupport.validateHeaders(headers, "CSV");

                List<Row> rows = new ArrayList<>();
                List<TabularRowError> errors = new ArrayList<>();
                int examined = 0;
                while (records.hasNext()) {
                    CSVRecord record = records.next();
                    List<String> values = new ArrayList<>(record.size());
                    for (int i = 0; i < record.size(); i++) {
                        String value = record.get(i);
                        values.add(value == null ? "" : value);
                    }
                    if (CodecSupport.isBlankRow(values)) {
                        continue;
                    }
                    examined++;
                    CodecSupport.checkRowLimit(examined, "CSV");
                    int rowNumber = (int) record.getRecordNumber();
                    if (values.size() != headers.size()) {
                        errors.add(new TabularRowError(rowNumber, null,
                                "Expected " + headers.size() + " value(s) but found "
                                        + values.size() + "."));
                        continue;
                    }
                    rows.add(new Row(rowNumber, values));
                }

                CodecSupport.requireDataRows(rows.size(), errors.size(), "CSV");
                return new Result(headers, rows, errors);
            }
        } catch (TabularException ex) {
            throw ex;
        } catch (UncheckedIOException ex) {
            Throwable cause = ex.getCause();
            String message = cause == null ? ex.getMessage() : cause.getMessage();
            throw new TabularException("Could not read the CSV file: " + message, cause);
        } catch (IOException ex) {
            throw new TabularException("Could not read the CSV file: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void write(Path path, List<String> headers, List<? extends List<?>> rows) throws IOException {
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8);
                CSVPrinter printer = new CSVPrinter(writer,
                        CSVFormat.DEFAULT.builder().setDelimiter(delimiter).build())) {
            if (utf8WithBom) {
                writer.write('\uFEFF');
            }
            if (!headers.isEmpty()) {
                printer.printRecord(headers);
            }
            for (List<?> row : rows) {
                printer.printRecord(row);
            }
        } catch (IOException ex) {
            throw new TabularException("Could not write the CSV file: " + ex.getMessage(), ex);
        }
    }
}
