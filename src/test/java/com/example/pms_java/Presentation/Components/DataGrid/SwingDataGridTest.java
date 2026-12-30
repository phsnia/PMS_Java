package com.example.pms_java.Presentation.Components.DataGrid;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTable;
import javax.swing.table.JTableHeader;
import java.awt.Component;
import java.awt.Container;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class SwingDataGridTest {

    @Test
    void itemsAndColumnsFeedTheTableModel() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            table.rows(List.of(new Row("Beta", 2), new Row("Alpha", 1)));

            assertThat(table.rowCount()).isEqualTo(2);
            assertThat(table.rowAt(0)).isEqualTo(new Row("Beta", 2));
            assertThat(table.tableComponent().getColumnCount()).isEqualTo(2);
            assertThat(table.tableComponent().getRowCount()).isEqualTo(2);
            assertThat(table.tableComponent().getValueAt(0, 0)).isEqualTo("Beta");
            assertThat(table.tableComponent().getColumnName(1)).isEqualTo("Score");
        });
    }

    @Test
    void searchFiltersAcrossFormattedColumns() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            table.rows(List.of(
                    new Row("One Piece", 1),
                    new Row("Berserk", 2),
                    new Row("Monster", 3)));

            table.quickFilter("piece");
            assertThat(table.filteredRowCount()).isEqualTo(1);
            assertThat(table.tableComponent().getRowCount()).isEqualTo(1);
            assertThat(table.tableComponent().getValueAt(0, 0)).isEqualTo("One Piece");

            table.quickFilter("");
            assertThat(table.filteredRowCount()).isEqualTo(3);
        });
    }

    @Test
    void sortingTogglesDirectionAndResetsToTheFirstPage() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            table.rows(List.of(
                    new Row("b", 2),
                    new Row("a", 3),
                    new Row("c", 1)));

            table.sortModel(0, true);
            assertThat(table.sortColumn()).isZero();
            assertThat(table.sortAscending()).isTrue();
            assertThat(table.tableComponent().getValueAt(0, 0)).isEqualTo("a");

            table.sortModel(0, false);
            assertThat(table.tableComponent().getValueAt(0, 0)).isEqualTo("c");

            table.sortModel(1, true);
            assertThat(table.tableComponent().getValueAt(0, 1)).isEqualTo(1);
        });
    }

    @Test
    void pagingMovesBetweenSlotsAndClampsWhenDataShrinks() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            table.rows(List.of(
                    new Row("1", 1), new Row("2", 2), new Row("3", 3),
                    new Row("4", 4), new Row("5", 5), new Row("6", 6)));

            table.pageSize(3);
            assertThat(table.pageCount()).isEqualTo(2);
            assertThat(table.page()).isZero();
            assertThat(table.tableComponent().getRowCount()).isEqualTo(3);

            table.page(table.page() + 1);
            assertThat(table.page()).isEqualTo(1);
            table.page(table.page() + 1);
            assertThat(table.page()).isEqualTo(1);
            table.page(table.page() - 1);
            assertThat(table.page()).isZero();

            table.pageSize(6);
            assertThat(table.pageCount()).isEqualTo(1);
        });
    }

    @Test
    void removingRowsClampsTheCurrentPage() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            table.rows(List.of(
                    new Row("1", 1), new Row("2", 2), new Row("3", 3),
                    new Row("4", 4), new Row("5", 5), new Row("6", 6)));
            table.pageSize(3);
            table.page(1);
            assertThat(table.page()).isEqualTo(1);

            table.removeRow(5);
            table.removeRow(4);
            table.removeRow(3);
            table.removeRow(2);

            assertThat(table.rowCount()).isEqualTo(2);
            assertThat(table.pageCount()).isEqualTo(1);
            assertThat(table.page()).isZero();
        });
    }

    @Test
    void selectionCallbackReturnsTheClickedItem() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            Row first = new Row("First", 1);
            table.rows(List.of(first, new Row("Second", 2)));

            AtomicReference<List<Row>> selected = new AtomicReference<>();
            table.onRowSelectionModelChange(selected::set);

            table.tableComponent().setRowSelectionInterval(0, 0);

            assertThat(selected.get()).containsExactly(first);
        });
    }

    @Test
    void optionalShowHandlerIsTriggeredForSelectedRow() {
        onEdt(() -> {
            SwingDataGrid<Row> table = newGrid();
            Row first = new Row("First", 1);
            table.rows(List.of(first, new Row("Second", 2)));
            AtomicReference<Row> shown = new AtomicReference<>();
            table.setShowHandler(shown::set);
            table.setCrudEnabled(true);

            table.showSelectedItem();
            assertThat(shown.get()).isNull();

            table.tableComponent().setRowSelectionInterval(0, 0);
            table.showSelectedItem();
            assertThat(shown.get()).isEqualTo(first);
        });
    }

    @Test
    void columnFormattingAndComparisonAreUsedForDisplayAndSort() {
        Column<Row, String> column = Column.<Row, String>of("Title", String.class, Row::title)
                .formatter(String::toUpperCase);

        assertThat(column.format("abc")).isEqualTo("ABC");
        assertThat(column.format(null)).isEmpty();
        assertThat(column.compare(new Row("a", 0), new Row("b", 0))).isNegative();
    }

    @Test
    void checkboxSelectionSpansPagesAndSurvivesSortingAndFiltering() {
        onEdt(() -> {
            Row a = new Row("a", 3);
            Row b = new Row("b", 2);
            Row c = new Row("c", 1);
            SwingDataGrid<Row> grid = newGrid().rows(List.of(a, b, c)).pageSize(2).checkboxSelection(true);
            List<List<Row>> changes = new ArrayList<>();
            grid.onRowSelectionModelChange(changes::add);
            // A mouse press on the table body needs a display, so this calls what the press calls.
            JTable table = grid.tableComponent();

            table.changeSelection(0, 1, true, false);
            grid.page(1);
            table.changeSelection(0, 1, true, false);
            assertThat(grid.rowSelectionModel()).containsExactly(a, c);

            grid.sortModel(1, true).page(0);
            assertThat(table.getSelectedRows()).containsExactly(0);
            grid.quickFilter("b");
            assertThat(grid.rowSelectionModel()).containsExactly(a, c);
            grid.quickFilter("");

            table.changeSelection(0, 1, true, false);
            assertThat(grid.rowSelectionModel()).containsExactly(a);
            table.changeSelection(1, 1, false, false);
            assertThat(grid.rowSelectionModel()).as("a plain click selects only that row").containsExactly(b);

            grid.removeRow(1);
            assertThat(changes).containsExactly(List.of(a), List.of(a, c), List.of(a), List.of(b), List.of());
        });
    }

    @Test
    void headerCheckboxSelectsEveryFilteredRow() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = newGrid().pageSize(1).checkboxSelection(true)
                    .rows(List.of(new Row("aa", 1), new Row("ab", 2), new Row("c", 3)));
            JTable table = layOut(grid);
            grid.quickFilter("a");

            click(table.getTableHeader(), table.getTableHeader().getHeaderRect(0));
            assertThat(grid.rowSelectionModel()).extracting(Row::title).containsExactly("aa", "ab");
            click(table.getTableHeader(), table.getTableHeader().getHeaderRect(0));
            assertThat(grid.rowSelectionModel()).isEmpty();
        });
    }

    @Test
    void equalRowsAreSelectedSeparately() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = newGrid().rows(List.of(new Row("same", 1), new Row("same", 1)));
            grid.tableComponent().setRowSelectionInterval(1, 1);
            assertThat(grid.rowSelectionModel()).hasSize(1);
            assertThat(grid.rowSelectionModel().get(0)).isSameAs(grid.rowAt(1));
        });
    }

    @Test
    void headerClickCyclesSortingAndSkipsUnsortableColumns() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = newGrid().addColumn(Column.of("Fixed", String.class, Row::title).sortable(false));
            JTable table = layOut(grid);
            JTableHeader header = table.getTableHeader();

            click(header, header.getHeaderRect(0));
            assertThat(grid.sortColumn()).isZero();
            assertThat(grid.sortAscending()).isTrue();
            click(header, header.getHeaderRect(0));
            assertThat(grid.sortAscending()).isFalse();
            click(header, header.getHeaderRect(0));
            assertThat(grid.sortColumn()).isEqualTo(-1);
            click(header, header.getHeaderRect(2));
            assertThat(grid.sortColumn()).isEqualTo(-1);
        });
    }

    @Test
    void hiddenColumnsLeaveTheTableAndTheQuickFilter() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = newGrid().rows(List.of(new Row("One", 1)));
            grid.columnVisibility(0, false);
            assertThat(grid.tableComponent().getColumnCount()).isEqualTo(1);
            assertThat(grid.tableComponent().getColumnName(0)).isEqualTo("Score");
            assertThat(grid.quickFilter("one").filteredRowCount()).isZero();

            grid.columnVisibility(0, true);
            assertThat(grid.filteredRowCount()).isEqualTo(1);
        });
    }

    @Test
    void deletingAsksFirstAndRemovesTheRightRowEvenWhenRowsChanged() {
        onEdt(() -> {
            List<Row> deleted = new ArrayList<>();
            SwingDataGrid<Row> grid = newGrid().setCrudEnabled(true).setDeleteHandler(deleted::add);
            grid.rows(List.of(new Row("One", 1), new Row("Two", 2)));
            JRootPane window = new JRootPane();
            window.getContentPane().add(grid.peer());

            grid.tableComponent().setRowSelectionInterval(1, 1);
            grid.deleteSelectedItem();
            dialogButton(window, "Cancel").doClick();
            assertThat(deleted).isEmpty();
            assertThat(grid.rowCount()).isEqualTo(2);

            grid.deleteSelectedItem();
            grid.removeRow(0);
            dialogButton(window, "Delete").doClick();
            assertThat(deleted).containsExactly(new Row("Two", 2));
            assertThat(grid.rowCount()).isZero();
        });
    }

    private static JButton dialogButton(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton button && text.equals(button.getText())) {
                return button;
            }
            if (child instanceof Container container && dialogButton(container, text) != null) {
                return dialogButton(container, text);
            }
        }
        return null;
    }

    @Test
    void toolbarControlsNeverOverlapAndTheButtonsStayAtTheRight() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = newGrid().setCrudEnabled(true);
            JButton export = dialogButton(grid.peer(), "Export");
            JButton add = dialogButton(grid.peer(), "Add");
            JPanel toolbar = (JPanel) export.getParent().getParent();
            for (boolean selector : new boolean[]{true, false}) {
                grid.disableColumnSelector(!selector);
                for (int width : new int[]{460, 760, 1400}) {
                    toolbar.setSize(width, 40);
                    toolbar.doLayout();
                    export.getParent().doLayout();
                    int right = 0;
                    for (Component child : toolbar.getComponents()) {
                        if (child.isVisible()) {
                            assertThat(child.getX()).as("width " + width).isGreaterThanOrEqualTo(right);
                            right = child.getX() + child.getWidth();
                        }
                    }
                    assertThat(right).isEqualTo(width);
                    assertThat(add.getX()).isGreaterThanOrEqualTo(export.getX() + export.getWidth());
                    assertThat(List.of(export.getHeight(), add.getHeight())).containsOnly(40);
                    assertThat(toolbar.getComponent(0).getHeight()).isEqualTo(40);
                }
            }
        });
    }

    @Test
    void overlayExplainsAnEmptyOrLoadingGrid() {
        onEdt(() -> {
            SwingDataGrid<Row> grid = new SwingDataGrid<>();
            assertThat(grid.overlayText()).isEqualTo("No columns");
            grid = newGrid();
            assertThat(grid.overlayText()).isEqualTo("No rows");
            grid.rows(List.of(new Row("One", 1)));
            assertThat(grid.overlayText()).isNull();
            assertThat(grid.quickFilter("zzz").overlayText()).isEqualTo("No results found.");
            assertThat(grid.loading(true).overlayText()).isEqualTo("Loading...");
        });
    }

    private static JTable layOut(SwingDataGrid<Row> grid) {
        JTable table = grid.tableComponent();
        table.setSize(400, 400);
        table.doLayout();
        table.getTableHeader().setSize(400, 36);
        return table;
    }

    private static void click(JComponent target, Rectangle cell) {
        for (int id : new int[]{MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED}) {
            target.dispatchEvent(new MouseEvent(target, id, System.currentTimeMillis(),
                    id == MouseEvent.MOUSE_PRESSED ? MouseEvent.BUTTON1_DOWN_MASK : 0,
                    cell.x + cell.width / 2, cell.y + cell.height / 2, 1, false, MouseEvent.BUTTON1));
        }
    }

    private static SwingDataGrid<Row> newGrid() {
        SwingDataGrid<Row> table = new SwingDataGrid<>();
        table.addColumn(Column.of("Title", String.class, Row::title));
        table.addColumn(Column.of("Score", Integer.class, Row::score));
        return table;
    }

    private static void onEdt(Runnable action) {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }

    private record Row(String title, int score) {
    }
}
