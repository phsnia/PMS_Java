package com.example.pms_java.Presentation.Components.FileImportExport;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class XlsxTabularCodecTest {

    @TempDir
    Path tempDir;

    private final XlsxTabularCodec codec = new XlsxTabularCodec();

    @Test
    void roundTripsStringsAndNumbers() throws IOException {
        Path file = tempDir.resolve("data.xlsx");
        List<String> headers = List.of("Name", "Score", "Note");
        List<List<String>> rows = List.of(
                List.of("Ada", "12.5", ""),
                List.of("Zoë", "42", "line\nbreak"));

        codec.write(file, headers, rows);
        TabularCodec.Result result = codec.read(file);

        assertThat(result.headers()).containsExactlyElementsOf(headers);
        assertThat(result.errors()).isEmpty();
        assertThat(result.rows()).hasSize(2);
        assertThat(result.rows().get(0).values()).containsExactlyElementsOf(rows.get(0));
        assertThat(result.rows().get(1).values()).containsExactlyElementsOf(rows.get(1));
    }

    @Test
    void readsStringsNumbersBooleansAndDatesInStableForm() throws IOException {
        Path file = tempDir.resolve("types.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Name");
            header.createCell(1).setCellValue("Count");
            header.createCell(2).setCellValue("Date");
            header.createCell(3).setCellValue("Flag");

            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("Ä");
            row.createCell(1).setCellValue(12.50);
            Cell date = row.createCell(2);
            date.setCellValue(LocalDate.of(2024, 5, 6));
            CellStyle dateStyle = workbook.createCellStyle();
            dateStyle.setDataFormat(workbook.createDataFormat().getFormat("yyyy-mm-dd"));
            date.setCellStyle(dateStyle);
            row.createCell(3).setCellValue(true);

            write(workbook, file);
        }

        TabularCodec.Result result = codec.read(file);

        assertThat(result.errors()).isEmpty();
        assertThat(result.rows()).hasSize(1);
        assertThat(result.rows().get(0).values())
                .containsExactly("Ä", "12.5", "2024-05-06", "true");
    }

    @Test
    void rejectsFormulaCells() throws IOException {
        Path file = tempDir.resolve("formula.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Value");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellFormula("1+1");

            write(workbook, file);
        }

        TabularCodec.Result result = codec.read(file);

        assertThat(result.rows()).isEmpty();
        assertThat(result.errors()).hasSize(1);
        assertThat(result.errors().get(0).rowNumber()).isEqualTo(2);
        assertThat(result.errors().get(0).message()).contains("Formula");
    }

    @Test
    void rejectsAnEmptyWorksheet() throws IOException {
        Path file = tempDir.resolve("empty.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            workbook.createSheet("Data");
            write(workbook, file);
        }

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void rejectsDuplicateHeaders() throws IOException {
        Path file = tempDir.resolve("duplicate.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Name");
            header.createCell(1).setCellValue("Name");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("A");
            row.createCell(1).setCellValue("B");

            write(workbook, file);
        }

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("Duplicate XLSX header");
    }

    @Test
    void reportsExtraCellsAsARowError() throws IOException {
        Path file = tempDir.resolve("extra.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Name");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("A");
            row.createCell(1).setCellValue("unexpected");

            write(workbook, file);
        }

        TabularCodec.Result result = codec.read(file);

        assertThat(result.rows()).isEmpty();
        assertThat(result.errors()).hasSize(1);
        assertThat(result.errors().get(0).message()).contains("more cells");
    }

    @Test
    void rejectsANonExistentFile() {
        assertThatThrownBy(() -> codec.read(tempDir.resolve("missing.xlsx")))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("does not exist");
    }

    @Test
    void rejectsANonXlsxWorkbook() throws IOException {
        Path file = tempDir.resolve("fake.xlsx");
        Files.writeString(file, "not a workbook");

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("XLSX");
    }

    private static void write(XSSFWorkbook workbook, Path file) throws IOException {
        try (OutputStream output = Files.newOutputStream(file)) {
            workbook.write(output);
        }
    }
}
