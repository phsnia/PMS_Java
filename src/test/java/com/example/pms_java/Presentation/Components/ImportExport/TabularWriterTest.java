package com.example.pms_java.Presentation.Components.ImportExport;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;


import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TabularWriterTest {
    @TempDir
    Path folder;

    @Test
    void csvUsesTheDelimiterAndQuotesOnlyWhatNeedsIt() throws Exception {
        Path file = folder.resolve("a.csv");
        new TabularWriter().delimiter(';').write(file, List.of("A", "B"),
                List.of(List.of("x;y", "1,5"), List.of("say \"hi\"", "two\nlines")));

        assertThat(Files.readString(file)).isEqualTo(
                "A;B\r\n\"x;y\";1,5\r\n\"say \"\"hi\"\"\";\"two\nlines\"\r\n");
    }

    @Test
    void byteOrderMarkIsOptional() throws Exception {
        Path file = folder.resolve("a.csv");
        new TabularWriter().write(file, List.of("Phòng"), List.of(List.of("Phòng đôi")));
        assertThat(Files.readString(file)).isEqualTo("Phòng\r\nPhòng đôi\r\n");

        new TabularWriter().utf8WithBom(true).write(file, List.of("Phòng"), List.of(List.of("Phòng đôi")));
        assertThat(Files.readAllBytes(file)).startsWith(0xEF, 0xBB, 0xBF);
        assertThat(Files.readString(file)).isEqualTo("\uFEFFPhòng\r\nPhòng đôi\r\n");
    }

    @Test
    void headersCanBeLeftOut() throws Exception {
        Path csv = folder.resolve("a.csv");
        new TabularWriter().write(csv, List.of(), List.of(List.of("x", 1)));
        assertThat(Files.readString(csv)).isEqualTo("x,1\r\n");

        Path xlsx = folder.resolve("a.xlsx");
        new TabularWriter().write(xlsx, List.of(), List.of(List.of("x", 1)));
        try (XSSFWorkbook workbook = new XSSFWorkbook(Files.newInputStream(xlsx))) {
            assertThat(workbook.getSheetAt(0).getRow(0).getCell(0).getStringCellValue()).isEqualTo("x");
            assertThat(workbook.getSheetAt(0).getPhysicalNumberOfRows()).isEqualTo(1);
        }
    }

    @Test
    void excelKeepsNumbersAsNumbersUnlessItWouldRoundThem() throws Exception {
        Path file = folder.resolve("a.xlsx");
        List<Object> cells = Arrays.asList(1_200_000, new BigDecimal("0.10"), 123456789012345678L,
                1.0 / 3, 0.1f, Double.NaN, "=1+2", null, 1_000_000_000_000_000_000L);
        new TabularWriter().write(file, List.of("a", "b", "c", "d", "e", "f", "g", "h", "i"), List.of(cells));

        try (XSSFWorkbook workbook = new XSSFWorkbook(Files.newInputStream(file))) {
            Row row = workbook.getSheetAt(0).getRow(1);
            assertThat(row.getCell(0).getNumericCellValue()).isEqualTo(1_200_000);
            assertThat(row.getCell(1).getNumericCellValue()).isEqualTo(0.1);
            assertThat(row.getCell(2).getStringCellValue()).isEqualTo("123456789012345678");
            assertThat(row.getCell(3).getNumericCellValue()).isEqualTo(1.0 / 3);
            assertThat(row.getCell(4).getNumericCellValue()).isEqualTo(0.1);
            assertThat(row.getCell(5).getStringCellValue()).isEqualTo("NaN");
            Cell formula = row.getCell(6);
            assertThat(formula.getCellType()).isEqualTo(CellType.STRING);
            assertThat(formula.getStringCellValue()).isEqualTo("=1+2");
            assertThat(row.getCell(7).getStringCellValue()).isEmpty();
            assertThat(row.getCell(8).getNumericCellValue()).isEqualTo(1e18);
        }
    }

    @Test
    void aFailureKeepsTheOldFileAndLeavesNoOther() throws Exception {
        Path file = folder.resolve("a.xlsx");
        Files.writeString(file, "old");
        List<List<String>> tooLong = List.of(List.of("x".repeat(32_768)));

        assertThatThrownBy(() -> new TabularWriter().write(file, List.of("A"), tooLong))
                .isInstanceOf(TabularException.class).hasMessageContaining("too long");
        assertThat(Files.readString(file)).isEqualTo("old");
        try (var files = Files.list(folder)) {
            assertThat(files).containsExactly(file);
        }
    }
}
