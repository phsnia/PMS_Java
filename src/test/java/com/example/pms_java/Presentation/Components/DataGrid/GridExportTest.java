package com.example.pms_java.Presentation.Components.DataGrid;

import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.ImportExport.TabularFormat;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JRootPane;
import javax.swing.JTable;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.io.RandomAccessFile;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.IntStream;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GridExportTest {
    @TempDir
    Path folder;

    private SwingDataGrid<Room> grid;
    private Path target;
    private String suggestion;

    @BeforeEach
    void setUp() throws Exception {
        target = folder.resolve("rooms.csv");
        onEdt(() -> {
            grid = new SwingDataGrid<>();
            grid.addColumn(Column.of("Name", String.class, Room::name));
            grid.addColumn(Column.<Room, Integer>of("Price", Integer.class, Room::price)
                    .formatter(price -> price + " ₫"));
            grid.addColumn(Column.of("Note", String.class, Room::note));
            grid.export().chooser = (format, name) -> {
                suggestion = name;
                return target;
            };
            return null;
        });
    }

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(() -> {
            ThemeManager.reset();
            return null;
        });
    }

    @Test
    void exportsVisibleColumnsInTheOrderTheUserDraggedThemTo() throws Exception {
        rows(new Room("A", 5, "x"));
        onEdt(() -> {
            grid.checkboxSelection(true);
            grid.columnVisibility(1, false);
            JTable table = grid.tableComponent();
            table.moveColumn(2, 1);
            return null;
        });
        assertThat(csv()).isEqualTo("Note,Name\r\nx,A\r\n");
    }

    @Test
    void hiddenColumnsComeBackInTheirPlaceButDisabledOnesStayOut() throws Exception {
        onEdt(() -> {
            grid.columns(List.of(
                    Column.of("Name", String.class, Room::name),
                    Column.of("Price", Integer.class, Room::price),
                    Column.<Room, String>of("Note", String.class, Room::note).disableExport(true),
                    Column.of("Length", Integer.class, room -> room.name().length())));
            grid.columnVisibility(0, false).columnVisibility(1, false).columnVisibility(2, false);
            return grid.csvOptions(new ExportOptions<Room>().allColumns(true));
        });
        rows(new Room("A", 5, "secret"));
        assertThat(csv()).isEqualTo("Name,Price,Length\r\nA,5,1\r\n");
    }

    @Test
    void namedColumnsOverrideTheOtherOptionsAndUnknownOnesAreRejected() throws Exception {
        rows(new Room("A", 5, "x"));
        onEdt(() -> grid.columnVisibility(1, false)
                .csvOptions(new ExportOptions<Room>().fields("Price", "Name")));
        assertThat(csv()).isEqualTo("Price,Name\r\n5 ₫,A\r\n");

        onEdt(() -> grid.csvOptions(new ExportOptions<Room>().fields("Year")));
        assertThatThrownBy(() -> onEdt(() -> {
            grid.exportDataAsCsv();
            return null;
        })).hasMessage("Unknown column: Year");
        onEdt(() -> {
            ((JMenuItem) grid.export().menu().getComponent(0)).doClick();
            return null;
        });
        assertThat(message()).contains("Unknown column: Year");
    }

    @Test
    void exportsEveryMatchingRowInSortedOrderOrOnlyTheChosenOnes() throws Exception {
        rows(IntStream.range(0, 100).mapToObj(i -> new Room("R" + i, i, i % 10 < 3 ? "sea" : "yard"))
                .toArray(Room[]::new));
        onEdt(() -> grid.pageSize(10).quickFilter("sea").sortModel(1, false));
        List<String> matching = names();
        assertThat(matching).hasSize(30).startsWith("R92", "R91", "R90", "R82").endsWith("R0");

        assertThat(names(ExportRows.CURRENT_PAGE)).isEqualTo(matching.subList(0, 10));
        assertThat(names(ExportRows.ALL)).hasSize(100).startsWith("R99", "R98");

        // Two pages, chosen in the wrong order; one of them no longer matches the search.
        onEdt(() -> {
            grid.checkboxSelection(true);
            grid.quickFilter("");
            grid.tableComponent().changeSelection(5, 1, true, false);
            grid.page(3);
            grid.tableComponent().changeSelection(0, 1, true, false);
            grid.page(0);
            grid.tableComponent().changeSelection(8, 1, true, false);
            return grid.quickFilter("sea");
        });
        assertThat(names(ExportRows.SELECTED_OR_FILTERED)).containsExactly("R94", "R91", "R69");
        assertThat(names(ExportRows.CURRENT_PAGE)).isEqualTo(matching.subList(0, 10));
        assertThat(names(ExportRows.FILTERED)).isEqualTo(matching);

        onEdt(() -> grid.csvOptions(new ExportOptions<Room>().rowsToExport(() -> List.of(new Room("own", 1, "")))));
        assertThat(names()).containsExactly("own");
    }

    @Test
    void anEmptyResultLeavesTheTitles() throws Exception {
        rows(new Room("A", 5, "x"));
        onEdt(() -> grid.quickFilter("nothing like this"));
        assertThat(csv()).isEqualTo("Name,Price,Note\r\n");
    }

    @Test
    void aGridWithoutVisibleColumnsSaysSo() throws Exception {
        onEdt(() -> grid.columnVisibility(0, false).columnVisibility(1, false).columnVisibility(2, false));
        save(TabularFormat.CSV);
        assertThat(message()).isEqualTo("There are no columns to export.");
        assertThat(target).doesNotExist();
    }

    @Test
    void formulasAreEscapedInTextAndTitlesButNumbersStay() throws Exception {
        onEdt(() -> {
            grid.columns(List.of(
                    Column.of("=Name", String.class, Room::name),
                    Column.of("Price", Integer.class, Room::price)));
            return null;
        });
        rows(new Room("=1+2", -5, ""), new Room("+1", 1, ""), new Room("-1", 1, ""), new Room("@a", 1, ""),
                new Room("a=b", 1, ""), new Room("\t=1", 1, ""), new Room("", 1, ""));
        assertThat(csv()).isEqualTo("'=Name,Price\r\n'=1+2,-5\r\n'+1,1\r\n'-1,1\r\n'@a,1\r\na=b,1\r\n'\t=1,1\r\n\"\",1\r\n");

        onEdt(() -> grid.csvOptions(new ExportOptions<Room>().escapeFormulas(false).includeHeaders(false)));
        Files.delete(target);
        assertThat(csv()).startsWith("=1+2,-5\r\n");
    }

    @Test
    void excelGetsNumbersAndUnescapedText() throws Exception {
        target = folder.resolve("rooms.xlsx");
        rows(new Room("=1+2", 1_200_000, "x"));
        save(TabularFormat.XLSX);
        assertThat(message()).isEqualTo("Saved 1 row to rooms.xlsx.");
        assertThat(suggestion).isEqualTo("table.xlsx");
        try (XSSFWorkbook workbook = new XSSFWorkbook(Files.newInputStream(target))) {
            assertThat(workbook.getSheetAt(0).getRow(0).getCell(1).getStringCellValue()).isEqualTo("Price");
            assertThat(workbook.getSheetAt(0).getRow(1).getCell(0).getStringCellValue()).isEqualTo("=1+2");
            assertThat(workbook.getSheetAt(0).getRow(1).getCell(1).getNumericCellValue()).isEqualTo(1_200_000);
        }
    }

    @Test
    void theSuggestedNameComesFromTheOptionsThenTheGrid() throws Exception {
        onEdt(() -> grid.exportFileName("rooms"));
        csv();
        assertThat(suggestion).isEqualTo("rooms.csv");
        Files.delete(target);
        onEdt(() -> grid.csvOptions(new ExportOptions<Room>().fileName("free-rooms")));
        csv();
        assertThat(suggestion).isEqualTo("free-rooms.csv");
    }

    @Test
    void askingBeforeAFileIsReplaced() throws Exception {
        Files.writeString(target, "old");
        rows(new Room("A", 5, "x"));
        JRootPane window = onEdt(() -> {
            JRootPane pane = new JRootPane();
            pane.getContentPane().add(grid.peer());
            grid.exportDataAsCsv();
            button(pane, "Cancel").doClick();
            return pane;
        });
        waitUntilWritten();
        assertThat(target).hasContent("old");
        assertThat(onEdt(() -> grid.export().result.peer().isVisible())).isFalse();

        onEdt(() -> {
            grid.exportDataAsCsv();
            // Changes after the choice must not reach the file.
            grid.rows(List.of());
            button(window, "Replace").doClick();
            assertThat(grid.export().button.peer().isEnabled()).isFalse();
            grid.rows(List.of(new Room("B", 6, "y")));
            return null;
        });
        waitUntilWritten();
        assertThat(Files.readString(target)).isEqualTo("Name,Price,Note\r\nA,5 ₫,x\r\n");
        assertThat(message()).isEqualTo("Saved 1 row to rooms.csv.");
        assertThat(onEdt(() -> grid.export().button.peer().isEnabled())).isTrue();
    }

    @Test
    @EnabledOnOs(OS.WINDOWS)
    void aLockedFileIsReportedAndTheExportCanBeRepeated() throws Exception {
        Files.writeString(target, "old");
        rows(new Room("A", 5, "x"));
        JRootPane window = onEdt(() -> {
            JRootPane pane = new JRootPane();
            pane.getContentPane().add(grid.peer());
            return pane;
        });
        try (RandomAccessFile lock = new RandomAccessFile(target.toFile(), "rw")) {
            replace(window);
            assertThat(message()).startsWith("Could not save rooms.csv.").contains("open in another program");
            assertThat(lock.length()).isEqualTo(3);
        }
        assertThat(target).hasContent("old");
        try (var files = Files.list(folder)) {
            assertThat(files).containsExactly(target);
        }
        replace(window);
        assertThat(message()).isEqualTo("Saved 1 row to rooms.csv.");
    }

    @Test
    void cancellingTheFileDialogDoesNothing() throws Exception {
        target = null;
        save(TabularFormat.CSV);
        assertThat(onEdt(() -> grid.export().result.peer().isVisible())).isFalse();
    }

    @Test
    void menuShowsTheEntriesAndTheirRowCount() throws Exception {
        rows(IntStream.range(0, 25).mapToObj(i -> new Room("R" + i, i, "")).toArray(Room[]::new));
        onEdt(() -> {
            assertThat(menuTexts()).containsExactly("CSV (25 rows)", "Excel (25 rows)", "Print (25 rows)");
            grid.excelOptions(new ExportOptions<Room>().rowsToExport(ExportRows.CURRENT_PAGE));
            grid.tableComponent().setRowSelectionInterval(0, 0);
            assertThat(menuTexts()).containsExactly(
                    "CSV (1 selected row)", "Excel (10 rows)", "Print (1 selected row)");

            ExportOptions<Room> off = new ExportOptions<Room>().disableToolbarButton(true);
            grid.printOptions(off);
            assertThat(menuTexts()).containsExactly("CSV (1 selected row)", "Excel (10 rows)");
            assertThat(grid.export().button.peer().isVisible()).isTrue();
            grid.csvOptions(off).excelOptions(off);
            assertThat(grid.export().button.peer().isVisible()).isFalse();
            return null;
        });
    }

    @Test
    void printsEveryRowOnceWithTitlesOnEachPageInDarkOnWhite() throws Exception {
        rows(IntStream.range(0, 200).mapToObj(i -> new Room("Room " + i, i, "")).toArray(Room[]::new));
        onEdt(() -> {
            ThemeManager.setTheme("tokyo-night");
            grid.exportFileName("Guests' {rooms}");
            JTable table = grid.export().printTable(
                    grid.exportColumns(new ExportOptions<>()), grid.exportRows(new ExportOptions<>()));
            assertThat(table.getRowCount()).isEqualTo(200);
            assertThat(table.getValueAt(199, 1)).isEqualTo("199 ₫");
            assertThat(grid.export().printHeader().format(new Object[]{1})).isEqualTo("Guests' {rooms}");
            assertThat(grid.export().printFooter().format(new Object[]{1})).isEqualTo("Page 1");

            Printable printable = table.getPrintable(JTable.PrintMode.FIT_WIDTH,
                    grid.export().printHeader(), grid.export().printFooter());
            int bodyLines = 0;
            int page = 0;
            while (true) {
                BufferedImage image = new BufferedImage(595, 842, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = image.createGraphics();
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, 595, 842);
                if (printable.print(g, format(), page) == Printable.NO_SUCH_PAGE) {
                    break;
                }
                page++;
                // Smoothed glyphs have coloured edges, so count the plain colours only.
                assertThat(pixels(image, Color.WHITE)).isGreaterThan(595 * 842 * 8 / 10);
                assertThat(pixels(image, Color.BLACK)).as("more than the header line").isGreaterThan(1200);
                assertThat(blackLines(image)).as("frame and line below the titles on page " + page).isEqualTo(3);
                bodyLines += greyLines(image);
            }
            assertThat(page).isBetween(4, 8);
            // Each printed row ends with one grid line.
            assertThat(bodyLines).isEqualTo(200);
            return null;
        });
    }

    @Test
    void anEmptyGridIsNotPrinted() throws Exception {
        onEdt(() -> {
            grid.exportDataAsPrint();
            return null;
        });
        assertThat(message()).isEqualTo("There are no rows to print.");
    }

    @Test
    void printOptionsControlTitleAndFooter() throws Exception {
        onEdt(() -> {
            assertThat(grid.export().printHeader()).isNull();
            grid.printOptions(new ExportOptions<Room>().fileName("Rooms").hideFooter(true));
            assertThat(grid.export().printHeader().format(new Object[]{1})).isEqualTo("Rooms");
            assertThat(grid.export().printFooter()).isNull();
            return null;
        });
    }

    private static PageFormat format() {
        Paper paper = new Paper();
        paper.setSize(595, 842);
        paper.setImageableArea(40, 40, 515, 762);
        PageFormat format = new PageFormat();
        format.setPaper(paper);
        return format;
    }

    private static long pixels(BufferedImage image, Color color) {
        return Arrays.stream(image.getRGB(0, 0, 595, 842, null, 0, 595)).filter(rgb -> rgb == color.getRGB()).count();
    }

    private static int blackLines(BufferedImage image) {
        return lines(image, 0, 60);
    }

    private static int greyLines(BufferedImage image) {
        return lines(image, 150, 230);
    }

    /**
     * Counts lines of pixels that have one colour in this range over 60 pixels at the table's left edge.
     */
    private static int lines(BufferedImage image, int from, int to) {
        int left = IntStream.range(0, 595).filter(x -> IntStream.range(80, 200)
                .anyMatch(y -> (image.getRGB(x, y) & 255) < 235)).findFirst().orElse(0);
        int count = 0;
        for (int y = 40; y < 800; y++) {
            int row = y;
            if (IntStream.range(left + 2, left + 62).map(x -> image.getRGB(x, row) & 255)
                    .allMatch(value -> value >= from && value <= to)) {
                count++;
            }
        }
        return count;
    }

    private List<String> menuTexts() {
        return Arrays.stream(grid.export().menu().getComponents()).map(item -> ((JMenuItem) item).getText()).toList();
    }

    private void rows(Room... rows) throws Exception {
        onEdt(() -> grid.rows(List.of(rows)));
    }

    private List<String> names(ExportRows rows) throws Exception {
        onEdt(() -> grid.csvOptions(new ExportOptions<Room>().rowsToExport(rows)));
        return names();
    }

    private List<String> names() throws Exception {
        List<String> names = new ArrayList<>();
        for (String line : csv().split("\r\n")) {
            names.add(line.split(",")[0]);
        }
        return names.subList(1, names.size());
    }

    private String csv() throws Exception {
        Files.deleteIfExists(target);
        save(TabularFormat.CSV);
        assertThat(message()).startsWith("Saved ");
        return Files.readString(target);
    }

    private void save(TabularFormat format) throws Exception {
        onEdt(() -> {
            if (format == TabularFormat.CSV) {
                grid.exportDataAsCsv();
            } else {
                grid.exportDataAsExcel();
            }
            return null;
        });
        waitUntilWritten();
    }

    private void replace(JRootPane window) throws Exception {
        onEdt(() -> {
            grid.exportDataAsCsv();
            button(window, "Replace").doClick();
            return null;
        });
        waitUntilWritten();
    }

    private void waitUntilWritten() throws Exception {
        long deadline = System.nanoTime() + 20_000_000_000L;
        while (onEdt(() -> grid.export().writing)) {
            assertThat(System.nanoTime()).isLessThan(deadline);
            Thread.sleep(10);
        }
    }

    private String message() throws Exception {
        return onEdt(() -> grid.export().result.peer().isVisible() ? grid.export().result.message() : "");
    }

    private static JButton button(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button && text.equals(button.getText())) {
                return button;
            }
            if (child instanceof Container container && button(container, text) != null) {
                return button(container, text);
            }
        }
        return null;
    }

    private static <V> V onEdt(Callable<V> action) throws Exception {
        List<V> value = new ArrayList<>();
        try {
            invokeAndWait(() -> {
                try {
                    value.add(action.call());
                } catch (RuntimeException ex) {
                    throw ex;
                } catch (Exception ex) {
                    throw new IllegalStateException(ex);
                }
            });
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Error error) {
                throw error;
            }
            throw (Exception) ex.getCause();
        }
        return value.get(0);
    }

    private record Room(String name, int price, String note) {
    }
}
