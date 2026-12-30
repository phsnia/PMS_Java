package com.example.pms_java.Presentation.Components.DataGrid;

import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Core.PlainMenuItem;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Feedback.Alert.AlertSeverity;
import com.example.pms_java.Presentation.Components.Feedback.Alert.SwingAlert;
import com.example.pms_java.Presentation.Components.Feedback.Dialog.SwingDialog;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.ImportExport.TabularException;
import com.example.pms_java.Presentation.Components.ImportExport.TabularFormat;
import com.example.pms_java.Presentation.Components.ImportExport.TabularWriter;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;
import java.util.function.BiFunction;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.DialogTypeSelection;
import javax.print.attribute.standard.JobName;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 * Export button, menu and result message of a `SwingDataGrid`, and the exports themselves.
 */
final class GridExport<T> {
    private static final int MAX_PRINT_COLUMN_WIDTH = 300;
    private static final int PRINT_PADDING = 6;
    private static final int MENU_PADDING = 14;

    private final SwingDataGrid<T> grid;
    final SwingButton button = new SwingButton("Export").variant(ButtonVariant.OUTLINED)
            .startIcon(SwingDataGrid.icon(MaterialIcon.FILE_DOWNLOAD));
    final SwingAlert result = new SwingAlert("");
    ExportOptions<T> csv = new ExportOptions<>();
    ExportOptions<T> excel = new ExportOptions<>();
    ExportOptions<T> print = new ExportOptions<>();
    String fileName;
    boolean writing;

    /**
     * Asks for the target; tests replace the native dialog.
     */
    BiFunction<TabularFormat, String, Path> chooser = this::choosePath;

    GridExport(SwingDataGrid<T> grid) {
        this.grid = grid;
        button.onClick(() -> guarded(this::openMenu));
        result.onClose(() -> result.peer().setVisible(false));
        result.peer().setVisible(false);
    }

    void optionsChanged() {
        button.peer().setVisible(!csv.disableToolbarButton || !excel.disableToolbarButton
                || !print.disableToolbarButton);
    }

    /**
     * Ends at the right edge of the button, because the button is at the right edge of the grid.
     */
    private void openMenu() {
        JPopupMenu menu = menu();
        Dimension size = menu.getPreferredSize();
        size.width = Math.max(size.width, button.peer().getWidth());
        menu.setPreferredSize(size);
        menu.show(button.peer(), button.peer().getWidth() - size.width, button.peer().getHeight());
    }

    JPopupMenu menu() {
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Theme.surface());
        menu.setBorder(BorderFactory.createLineBorder(Theme.border()));
        addItem(menu, "CSV", csv, () -> save(TabularFormat.CSV));
        addItem(menu, "Excel", excel, () -> save(TabularFormat.XLSX));
        addItem(menu, "Print", print, this::print);
        return menu;
    }

    private void addItem(JPopupMenu menu, String label, ExportOptions<T> options, Runnable action) {
        if (options.disableToolbarButton) {
            return;
        }
        int count = grid.exportRows(options).size();
        JMenuItem item = new PlainMenuItem(
                label + " (" + rowCount(count, grid.exportsSelection(options)) + ")", MENU_PADDING);
        item.addActionListener(e -> guarded(action));
        menu.add(item);
    }

    private static String rowCount(int count, boolean selected) {
        return count + (selected ? " selected" : "") + (count == 1 ? " row" : " rows");
    }

    /**
     * From the menu, a failing formatter or wrong option must reach the user, who sees no console.
     */
    private void guarded(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException ex) {
            show(AlertSeverity.ERROR, "Could not export: " + (ex.getMessage() == null ? ex : ex.getMessage()));
        }
    }

    void save(TabularFormat format) {
        if (writing) {
            return;
        }
        ExportOptions<T> options = format == TabularFormat.CSV ? csv : excel;
        List<Column<T, ?>> columns = columnsOrMessage(options);
        if (columns.isEmpty()) {
            return;
        }
        // Read everything now: rows may change while the user picks a file or the worker writes it.
        boolean escape = format == TabularFormat.CSV && options.escapeFormulas;
        List<String> titles = !options.includeHeaders ? List.of() : columns.stream()
                .map(column -> escape ? escapeFormula(column.title()) : column.title()).toList();
        List<List<Object>> rows = new ArrayList<>();
        for (T item : grid.exportRows(options)) {
            List<Object> cells = new ArrayList<>();
            for (Column<T, ?> column : columns) {
                Object value = column.valueOf(item);
                boolean number = value instanceof Number;
                cells.add(number && format == TabularFormat.XLSX ? value
                        : escape && !number ? escapeFormula(column.format(value)) : column.format(value));
            }
            rows.add(cells);
        }

        String name = options.fileName != null ? options.fileName : fileName != null ? fileName : "table";
        Path path = chooser.apply(format, name + format.extension());
        if (path == null) {
            return;
        }
        TabularWriter writer = new TabularWriter().delimiter(options.delimiter).utf8WithBom(options.utf8WithBom);
        if (Files.exists(path)) {
            SwingDialog.confirm(grid.peer(), "Replace " + path.getFileName() + "?",
                    "The existing file will be overwritten.", "Replace", () -> write(writer, path, titles, rows));
        } else {
            write(writer, path, titles, rows);
        }
    }

    private static String escapeFormula(String text) {
        return !text.isEmpty() && "=+-@\t\r".indexOf(text.charAt(0)) >= 0 ? "'" + text : text;
    }

    private Path choosePath(TabularFormat format, String suggestion) {
        String extension = format.extension();
        JFileChooser dialog = new JFileChooser();
        dialog.setDialogTitle("Export");
        dialog.setAcceptAllFileFilterUsed(false);
        dialog.setFileFilter(new FileNameExtensionFilter(
                (format == TabularFormat.CSV ? "CSV files" : "Excel workbooks") + " (*" + extension + ")",
                extension.substring(1)));
        dialog.setSelectedFile(new File(suggestion));
        if (dialog.showSaveDialog(grid.peer()) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        Path path = dialog.getSelectedFile().toPath();
        String name = path.getFileName().toString();
        return name.toLowerCase(Locale.ROOT).endsWith(extension) ? path : path.resolveSibling(name + extension);
    }

    private void write(TabularWriter writer, Path path, List<String> titles, List<List<Object>> rows) {
        setWriting(true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException {
                writer.write(path, titles, rows);
                return null;
            }

            @Override
            protected void done() {
                setWriting(false);
                try {
                    get();
                    show(AlertSeverity.SUCCESS, "Saved " + rowCount(rows.size(), false) + " to "
                            + path.getFileName() + ".");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    show(AlertSeverity.ERROR, "Could not save " + path.getFileName() + ". " + reason(ex.getCause()));
                }
            }
        }.execute();
    }

    private static String reason(Throwable cause) {
        // The message of a FileSystemException is often only the path.
        return cause instanceof IOException && !(cause instanceof TabularException)
                ? "It may be open in another program, or the folder may be read-only."
                : String.valueOf(cause.getMessage());
    }

    private void setWriting(boolean writing) {
        this.writing = writing;
        button.loading(writing);
        if (writing) {
            result.peer().setVisible(false);
        }
    }

    private void show(AlertSeverity severity, String message) {
        result.severity(severity).message(message).peer().setVisible(true);
    }

    private List<Column<T, ?>> columnsOrMessage(ExportOptions<T> options) {
        List<Column<T, ?>> columns = grid.exportColumns(options);
        if (columns.isEmpty()) {
            show(AlertSeverity.ERROR, "There are no columns to export.");
        }
        return columns;
    }

    void print() {
        List<Column<T, ?>> columns = columnsOrMessage(print);
        if (columns.isEmpty()) {
            return;
        }
        List<T> rows = grid.exportRows(print);
        if (rows.isEmpty()) {
            // JTable has no page for an empty table, so the printer would get nothing.
            show(AlertSeverity.INFO, "There are no rows to print.");
            return;
        }
        PrintRequestAttributeSet attributes = new HashPrintRequestAttributeSet(DialogTypeSelection.NATIVE);
        if (printTitle() != null) {
            attributes.add(new JobName(printTitle(), null));
        }
        try {
            printTable(columns, rows).print(JTable.PrintMode.FIT_WIDTH, printHeader(), printFooter(), true, attributes, true);
        } catch (PrinterException ex) {
            show(AlertSeverity.ERROR, "Could not print: " + ex.getMessage());
        }
    }

    private String printTitle() {
        return print.fileName != null ? print.fileName : fileName;
    }

    MessageFormat printHeader() {
        // Quotes and braces have a meaning in a MessageFormat.
        return printTitle() == null ? null
                : new MessageFormat(printTitle().replace("'", "''").replace("{", "'{'"));
    }

    MessageFormat printFooter() {
        return print.hideFooter ? null : new MessageFormat("Page {0}");
    }

    /**
     * A table of its own: the visible one holds only one page of rows, in the colors of the theme.
     */
    JTable printTable(List<Column<T, ?>> columns, List<T> rows) {
        DefaultTableModel model = new DefaultTableModel(
                columns.stream().map(Column::title).toArray(), 0);
        for (T item : rows) {
            model.addRow(columns.stream().map(column -> (Object) column.format(column.valueOf(item))).toArray());
        }
        JTable table = new JTable(model);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        table.setBackground(Color.WHITE);
        table.setGridColor(Color.LIGHT_GRAY);
        table.getTableHeader().setBackground(Color.WHITE);
        FontMetrics bold = table.getFontMetrics(Theme.FONT_BOLD);
        FontMetrics plain = table.getFontMetrics(Theme.FONT);
        table.setRowHeight(plain.getHeight() + PRINT_PADDING);
        for (int i = 0; i < columns.size(); i++) {
            int width = bold.stringWidth(columns.get(i).title());
            for (int row = 0; row < model.getRowCount(); row++) {
                width = Math.max(width, plain.stringWidth((String) model.getValueAt(row, i)));
            }
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(Math.min(MAX_PRINT_COLUMN_WIDTH, width + PRINT_PADDING * 2 + 2));
            column.setCellRenderer(new PaperRenderer(columns.get(i), false));
            column.setHeaderRenderer(new PaperRenderer(columns.get(i), true));
        }
        // JTable prints at its current size, and nothing has laid this one out.
        table.setSize(table.getPreferredSize());
        table.getTableHeader().setSize(table.getTableHeader().getPreferredSize());
        table.doLayout();
        return table;
    }

    private static final class PaperRenderer extends DefaultTableCellRenderer {
        private final boolean header;

        private PaperRenderer(Column<?, ?> column, boolean header) {
            this.header = header;
            setHorizontalAlignment(SwingDataGrid.alignmentOf(column));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(header ? Theme.FONT_BOLD : Theme.FONT);
            setForeground(Color.BLACK);
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, header ? 1 : 0, 0, Color.BLACK),
                    BorderFactory.createEmptyBorder(0, PRINT_PADDING, 0, PRINT_PADDING)));
            return this;
        }
    }
}
