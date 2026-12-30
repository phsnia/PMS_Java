package com.example.pms_java.Presentation.Components.ImportExport;

import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief First-worksheet `.xlsx` codec.
 * Strings, booleans, plain numbers, and dates are supported. Dates are reported as ISO
 * `yyyy-MM-dd` when the time is midnight, otherwise as ISO local date-time; numbers use plain
 * decimal form. Formula and error cells are reported as row/column errors, never evaluated.
 */
final class XlsxTabularCodec implements TabularCodec {
    private static final int EXCEL_MAX_CELL_TEXT = 32_767;
    private static final int EXCEL_MAX_COLUMNS = 16_384;
    private static final int EXCEL_MAX_DIGITS = 15;

    @Override
    public Result read(Path path) throws IOException {
        CodecSupport.checkFileSize(path);
        try (Workbook workbook = WorkbookFactory.create(path.toFile())) {
            if (!(workbook instanceof XSSFWorkbook)) {
                throw new TabularException("Only .xlsx workbooks are supported.");
            }
            if (workbook.getNumberOfSheets() == 0) {
                throw new TabularException("The workbook has no worksheets.");
            }
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getPhysicalNumberOfRows() == 0 || sheet.getLastRowNum() < 0) {
                throw new TabularException("The first worksheet is empty.");
            }
            org.apache.poi.ss.usermodel.Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new TabularException("The first worksheet has no header row.");
            }
            int lastHeaderCell = headerRow.getLastCellNum();
            if (lastHeaderCell <= 0) {
                throw new TabularException("The first worksheet has no header cells.");
            }

            List<String> headers = new ArrayList<>(lastHeaderCell);
            for (int c = 0; c < lastHeaderCell; c++) {
                headers.add(cellText(headerRow.getCell(c)).trim());
            }
            headers = CodecSupport.trimTrailingBlankHeaders(headers);
            CodecSupport.validateHeaders(headers, "XLSX");

            if (sheet.getLastRowNum() > TabularLimits.MAX_DATA_ROWS) {
                throw new TabularException("The workbook has too many data rows. The limit is "
                        + TabularLimits.MAX_DATA_ROWS + ".");
            }
            CodecSupport.checkCellLimit(sheet.getLastRowNum(), headers.size(), "XLSX");

            List<Row> rows = new ArrayList<>();
            List<TabularRowError> errors = new ArrayList<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                org.apache.poi.ss.usermodel.Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }
                List<String> values = new ArrayList<>(headers.size());
                boolean blank = true;
                TabularRowError error = null;

                for (int c = 0; c < headers.size(); c++) {
                    Cell cell = row.getCell(c);
                    if (cell != null) {
                        CellType type = cell.getCellType();
                        if (type == CellType.FORMULA) {
                            error = new TabularRowError(r + 1, headers.get(c),
                                    "Formula cells are not supported.");
                            break;
                        }
                        if (type == CellType.ERROR) {
                            error = new TabularRowError(r + 1, headers.get(c),
                                    "The cell contains an Excel error value.");
                            break;
                        }
                    }
                    String text = cellText(cell);
                    values.add(text);
                    if (!text.isBlank()) {
                        blank = false;
                    }
                }

                if (error == null) {
                    int lastCell = row.getLastCellNum();
                    for (int c = headers.size(); c < lastCell; c++) {
                        Cell extra = row.getCell(c);
                        if (extra == null) {
                            continue;
                        }
                        CellType type = extra.getCellType();
                        if (type == CellType.FORMULA) {
                            error = new TabularRowError(r + 1, null,
                                    "Formula cells are not supported.");
                            break;
                        }
                        if (type == CellType.ERROR) {
                            error = new TabularRowError(r + 1, null,
                                    "The cell contains an Excel error value.");
                            break;
                        }
                        if (!cellText(extra).isBlank()) {
                            error = new TabularRowError(r + 1, null,
                                    "This row has more cells than there are headers.");
                            break;
                        }
                    }
                }

                if (error != null) {
                    errors.add(error);
                    continue;
                }
                if (blank) {
                    continue;
                }
                rows.add(new TabularCodec.Row(r + 1, values));
            }

            CodecSupport.requireDataRows(rows.size(), errors.size(), "XLSX");
            return new TabularCodec.Result(headers, rows, errors);
        } catch (TabularException ex) {
            throw ex;
        } catch (EncryptedDocumentException ex) {
            throw new TabularException("The workbook is encrypted or password-protected.", ex);
        } catch (IOException ex) {
            throw new TabularException("Could not read the XLSX file: " + ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw new TabularException("Could not read the XLSX file: " + ex.getMessage(), ex);
        }
    }

    @Override
    public void write(Path path, List<String> headers, List<? extends List<?>> rows) throws IOException {
        if (headers.size() > EXCEL_MAX_COLUMNS) {
            throw new TabularException("Too many columns for an Excel worksheet. The limit is "
                    + EXCEL_MAX_COLUMNS + ".");
        }
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Data");
            org.apache.poi.ss.usermodel.Row headerRow = sheet.createRow(0);
            for (int c = 0; c < headers.size(); c++) {
                String header = headers.get(c) == null ? "" : headers.get(c);
                checkCellText(header, "Header in column " + (c + 1));
                headerRow.createCell(c).setCellValue(header);
            }
            int firstRow = headers.isEmpty() ? 0 : 1;
            for (int r = 0; r < rows.size(); r++) {
                List<?> values = rows.get(r);
                if (firstRow == 1 && values.size() != headers.size()) {
                    throw new TabularException("Row " + (r + 2) + " has " + values.size()
                            + " value(s) but expected " + headers.size() + ".");
                }
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(r + firstRow);
                for (int c = 0; c < values.size(); c++) {
                    Object value = values.get(c);
                    if (value instanceof Number number && fitsExcel(number)) {
                        row.createCell(c).setCellValue(Double.parseDouble(number.toString()));
                        continue;
                    }
                    String text = value == null ? "" : value.toString();
                    checkCellText(text, "Row " + (r + firstRow + 1) + ", column "
                            + (firstRow == 1 ? "'" + headers.get(c) + "'" : c + 1));
                    row.createCell(c).setCellValue(text);
                }
            }
            try (OutputStream output = Files.newOutputStream(path)) {
                workbook.write(output);
            }
        } catch (TabularException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new TabularException("Could not write the XLSX file: " + ex.getMessage(), ex);
        }
    }

    /**
     * Excel keeps 15 digits, so a longer identifier or amount would be changed. A `double` is already
     * rounded, and Excel stores it as it is.
     */
    private static boolean fitsExcel(Number number) {
        if (number instanceof Double || number instanceof Float) {
            return Double.isFinite(number.doubleValue());
        }
        try {
            return new BigDecimal(number.toString()).stripTrailingZeros().precision() <= EXCEL_MAX_DIGITS;
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    private static void checkCellText(String value, String location) throws TabularException {
        if (value.length() > EXCEL_MAX_CELL_TEXT) {
            throw new TabularException(location + " is too long for Excel. The limit is "
                    + EXCEL_MAX_CELL_TEXT + " characters.");
        }
    }

    private static String cellText(Cell cell) throws TabularException {
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> numericText(cell);
            case BOOLEAN -> Boolean.toString(cell.getBooleanCellValue());
            case BLANK, _NONE -> "";
            case FORMULA -> throw new TabularException("Formula cells are not supported.");
            case ERROR -> throw new TabularException("The cell contains an Excel error value.");
        };
    }

    private static String numericText(Cell cell) throws TabularException {
        if (DateUtil.isCellDateFormatted(cell)) {
            try {
                LocalDateTime value = cell.getLocalDateTimeCellValue();
                if (value.toLocalTime().equals(LocalTime.MIDNIGHT)) {
                    return value.toLocalDate().toString();
                }
                return value.toString();
            } catch (RuntimeException ex) {
                throw new TabularException("The date cell contains an invalid date.", ex);
            }
        }
        return BigDecimal.valueOf(cell.getNumericCellValue())
                .stripTrailingZeros()
                .toPlainString();
    }
}
