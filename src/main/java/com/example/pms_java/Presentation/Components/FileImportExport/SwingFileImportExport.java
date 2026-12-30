package com.example.pms_java.Presentation.Components.FileImportExport;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * @brief Default `FileImportExport` implementation: a toolbar that exports the configured columns to CSV/XLSX and imports files through a preview-and-confirm workflow.
 * Parsing, mapping, and writing run in a `SwingWorker`.
 * @param <T> row item type
 */
public class SwingFileImportExport<T> implements FileImportExport<T, JPanel> {
    private static final TabularCodec CSV_CODEC = new CsvTabularCodec();
    private static final TabularCodec XLSX_CODEC = new XlsxTabularCodec();

    private final JPanel peer = new JPanel(new BorderLayout(Theme.GAP, 0));
    private final JButton importButton = new JButton("Import...");
    private final JButton exportButton = new JButton("Export...");
    private final JLabel status = new JLabel(" ");

    private List<TabularColumn<T>> columns = List.of();
    private Supplier<List<T>> itemsSupplier = List::of;
    private TabularRowMapper<T> rowMapper;
    private Consumer<List<T>> importHandler;
    private BiPredicate<Path, TabularImportResult<T>> importConfirmation = this::showImportPreview;
    private boolean enabled = true;
    private boolean busy;

    /**
     * @brief Creates the toolbar; set the columns and handlers to enable its actions.
     */
    public SwingFileImportExport() {
        importButton.addActionListener(e -> chooseImport());
        exportButton.addActionListener(e -> chooseExport());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.GAP, 0));
        actions.setOpaque(false);
        actions.add(importButton);
        actions.add(exportButton);

        status.setFont(Theme.FONT);
        status.setForeground(Theme.mutedText());

        peer.setOpaque(false);
        peer.add(actions, BorderLayout.WEST);
        peer.add(status, BorderLayout.CENTER);
        updateControls();
    }

    @Override
    public SwingFileImportExport<T> setColumns(List<TabularColumn<T>> columns) {
        Objects.requireNonNull(columns, "columns");
        List<TabularColumn<T>> copy = new ArrayList<>(columns.size());
        Set<String> headers = new HashSet<>();
        for (TabularColumn<T> column : columns) {
            Objects.requireNonNull(column, "column");
            if (!headers.add(column.header())) {
                throw new IllegalArgumentException("Duplicate column header: " + column.header());
            }
            copy.add(column);
        }
        this.columns = List.copyOf(copy);
        updateControls();
        return this;
    }

    @Override
    public SwingFileImportExport<T> setItems(Supplier<List<T>> items) {
        itemsSupplier = Objects.requireNonNull(items, "items");
        updateControls();
        return this;
    }

    @Override
    public SwingFileImportExport<T> setRowMapper(TabularRowMapper<T> mapper) {
        rowMapper = Objects.requireNonNull(mapper, "mapper");
        updateControls();
        return this;
    }

    @Override
    public SwingFileImportExport<T> setImportHandler(Consumer<List<T>> handler) {
        importHandler = Objects.requireNonNull(handler, "handler");
        updateControls();
        return this;
    }

    @Override
    public SwingFileImportExport<T> setEnabled(boolean enabled) {
        this.enabled = enabled;
        updateControls();
        return this;
    }

    @Override
    public JPanel peer() {
        return peer;
    }

    private void updateControls() {
        boolean configured = !columns.isEmpty();
        importButton.setEnabled(enabled && !busy && configured
                && rowMapper != null && importHandler != null);
        exportButton.setEnabled(enabled && !busy && configured);
    }

    private void chooseImport() {
        if (!importButton.isEnabled()) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Import table");
        chooser.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter csv = new FileNameExtensionFilter("CSV files (*.csv)", "csv");
        FileNameExtensionFilter xlsx = new FileNameExtensionFilter("Excel workbooks (*.xlsx)", "xlsx");
        chooser.addChoosableFileFilter(csv);
        chooser.addChoosableFileFilter(xlsx);
        chooser.setFileFilter(csv);
        if (chooser.showOpenDialog(peer) == JFileChooser.APPROVE_OPTION) {
            startImport(chooser.getSelectedFile().toPath());
        }
    }

    private void chooseExport() {
        if (!exportButton.isEnabled()) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export table");
        chooser.setAcceptAllFileFilterUsed(false);
        FileNameExtensionFilter csv = new FileNameExtensionFilter("CSV files (*.csv)", "csv");
        FileNameExtensionFilter xlsx = new FileNameExtensionFilter("Excel workbooks (*.xlsx)", "xlsx");
        chooser.addChoosableFileFilter(csv);
        chooser.addChoosableFileFilter(xlsx);
        chooser.setFileFilter(csv);
        chooser.setSelectedFile(new java.io.File("table.csv"));
        if (chooser.showSaveDialog(peer) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        TabularFormat selected = chooser.getFileFilter() == xlsx
                ? TabularFormat.XLSX : TabularFormat.CSV;
        Path path = withExtension(chooser.getSelectedFile().toPath(), selected);
        try {
            TabularFormat.fromPath(path);
        } catch (TabularException ex) {
            showError(ex.getMessage());
            return;
        }
        if (Files.exists(path)) {
            int answer = JOptionPane.showConfirmDialog(peer,
                    "Replace the existing file?\n" + fileName(path),
                    "Overwrite file", JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        startExport(path);
    }

    private void startImport(Path path) {
        try {
            ensureImportConfigured();
            TabularFormat.fromPath(path);
        } catch (TabularException ex) {
            showError(ex.getMessage());
            return;
        }
        busy = true;
        updateControls();
        setStatus("Importing " + fileName(path) + "...", false);

        new SwingWorker<TabularImportResult<T>, Void>() {
            @Override
            protected TabularImportResult<T> doInBackground() throws Exception {
                return importFrom(path);
            }

            @Override
            protected void done() {
                busy = false;
                updateControls();
                try {
                    deliverIfConfirmed(path, get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    setStatus("Import interrupted.", true);
                } catch (ExecutionException ex) {
                    String message = messageFor(ex.getCause());
                    setStatus(message, true);
                    showError(message);
                } catch (CancellationException ex) {
                    setStatus("Import cancelled.", false);
                }
            }
        }.execute();
    }

    private void startExport(Path path) {
        List<T> snapshot;
        try {
            snapshot = snapshotItems();
        } catch (TabularException ex) {
            showError(ex.getMessage());
            return;
        }
        busy = true;
        updateControls();
        setStatus("Exporting " + fileName(path) + "...", false);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                exportTo(path, snapshot);
                return null;
            }

            @Override
            protected void done() {
                busy = false;
                updateControls();
                try {
                    get();
                    setStatus("Exported " + snapshot.size() + " row(s) to "
                            + fileName(path) + ".", false);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    setStatus("Export interrupted.", true);
                } catch (ExecutionException ex) {
                    String message = messageFor(ex.getCause());
                    setStatus(message, true);
                    showError(message);
                } catch (CancellationException ex) {
                    setStatus("Export cancelled.", false);
                }
            }
        }.execute();
    }

    private void deliverIfConfirmed(Path path, TabularImportResult<T> result) {
        boolean confirmed;
        try {
            confirmed = importConfirmation.test(path, result);
        } catch (RuntimeException ex) {
            setStatus("Could not show the import preview.", true);
            return;
        }
        if (!confirmed) {
            setStatus("Import cancelled. " + result.validCount() + " valid, "
                    + result.invalidCount() + " invalid row(s).", false);
            return;
        }
        if (!result.hasValidRows()) {
            setStatus("No valid rows to import. " + result.invalidCount()
                    + " invalid row(s).", true);
            return;
        }
        try {
            importHandler.accept(List.copyOf(result.validRows()));
        } catch (RuntimeException ex) {
            setStatus("The import handler failed.", true);
            return;
        }
        String skipped = result.invalidCount() == 0
                ? "" : " Skipped " + result.invalidCount() + " invalid row(s).";
        setStatus("Imported " + result.validCount() + " row(s) from "
                + fileName(path) + "." + skipped, false);
    }

    /**
     * Parses and maps a file without showing UI. Call off the EDT.
     */
    TabularImportResult<T> importFrom(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        ensureImportConfigured();
        TabularFormat format = TabularFormat.fromPath(path);
        TabularCodec.Result raw = codec(format).read(path);
        validateFileHeaders(raw.headers());

        List<T> validRows = new ArrayList<>();
        List<TabularRowError> errors = new ArrayList<>(raw.errors());
        int totalRows = raw.rows().size() + raw.errors().size();

        for (TabularCodec.Row rawRow : raw.rows()) {
            Map<String, String> values = new LinkedHashMap<>();
            for (int i = 0; i < raw.headers().size(); i++) {
                String value = i < rawRow.values().size() ? rawRow.values().get(i) : "";
                values.put(raw.headers().get(i), value == null ? "" : value);
            }
            TabularRow row = TabularRow.of(rawRow.rowNumber(), values);
            TabularRowResult<T> result;
            try {
                result = rowMapper.map(row);
            } catch (RuntimeException ex) {
                errors.add(new TabularRowError(rawRow.rowNumber(), null,
                        "The row mapper failed for this row."));
                continue;
            }
            if (result == null) {
                errors.add(new TabularRowError(rawRow.rowNumber(), null,
                        "The row mapper returned no result."));
                continue;
            }
            if (result.isValid()) {
                validRows.add(result.item().orElseThrow());
            } else {
                errors.add(new TabularRowError(rawRow.rowNumber(),
                        result.column().orElse(null),
                        result.message().orElse("Invalid row.")));
            }
        }

        errors.sort(Comparator.comparingInt(TabularRowError::rowNumber));
        return new TabularImportResult<>(validRows, errors, totalRows);
    }

    /**
     * Exports an already captured item snapshot without showing UI. Call off the
     * EDT. Use {@link #startExport(Path)} for the worker-based workflow.
     */
    void exportTo(Path path, List<T> items) throws IOException {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(items, "items");
        ensureExportConfigured();
        TabularFormat format = TabularFormat.fromPath(path);
        List<String> headers = columns.stream().map(TabularColumn::header).toList();
        List<List<String>> rows = new ArrayList<>(items.size());
        for (T item : items) {
            if (item == null) {
                throw new TabularException("The item supplier returned a null item.");
            }
            List<String> row = new ArrayList<>(columns.size());
            for (TabularColumn<T> column : columns) {
                try {
                    row.add(column.valueOf(item));
                } catch (RuntimeException ex) {
                    throw new TabularException("Could not format column '"
                            + column.header() + "'.", ex);
                }
            }
            rows.add(row);
        }
        writeAtomically(path, headers, rows, format);
    }

    /**
     * Writes to a sibling temporary file first so a serialization failure cannot
     * truncate an existing export target. Package-private for tests.
     */
    void writeAtomically(Path path, List<String> headers, List<List<String>> rows,
            TabularFormat format) throws IOException {
        Path absolute = path.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent == null) {
            throw new TabularException("The export location is not a directory.");
        }
        Path temp;
        try {
            temp = Files.createTempFile(parent, ".hms-export-", format.extension());
        } catch (IOException ex) {
            throw new TabularException("Could not create a temporary export file: "
                    + ex.getMessage(), ex);
        }
        boolean moved = false;
        try {
            codec(format).write(temp, headers, rows);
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

    /**
     * Package-private test seam: snapshot the supplier and export it.
     */
    void exportNow(Path path) throws IOException {
        exportTo(path, snapshotItems());
    }

    /**
     * Package-private test seam: run the parse/preview/handler workflow.
     */
    void importAndMaybeDeliver(Path path) throws IOException {
        TabularImportResult<T> result = importFrom(path);
        if (!importConfirmation.test(path, result) || !result.hasValidRows()) {
            return;
        }
        importHandler.accept(List.copyOf(result.validRows()));
    }

    /**
     * Package-private test seam replacing the modal preview for workflow tests.
     */
    void setImportConfirmation(BiPredicate<Path, TabularImportResult<T>> confirmation) {
        importConfirmation = Objects.requireNonNull(confirmation, "confirmation");
    }

    List<T> snapshotItems() throws TabularException {
        ensureExportConfigured();
        List<T> items;
        try {
            items = itemsSupplier.get();
        } catch (RuntimeException ex) {
            throw new TabularException("Could not read the table items.", ex);
        }
        if (items == null) {
            throw new TabularException("The item supplier returned null.");
        }
        try {
            return List.copyOf(items);
        } catch (NullPointerException ex) {
            throw new TabularException("The item supplier returned a null item.", ex);
        }
    }

    private void ensureImportConfigured() throws TabularException {
        if (columns.isEmpty()) {
            throw new TabularException("Configure at least one column before importing.");
        }
        if (rowMapper == null) {
            throw new TabularException("No import row mapper is configured.");
        }
        if (importHandler == null) {
            throw new TabularException("No import handler is configured.");
        }
    }

    private void ensureExportConfigured() throws TabularException {
        if (columns.isEmpty()) {
            throw new TabularException("Configure at least one column before exporting.");
        }
    }

    private void validateFileHeaders(List<String> fileHeaders) throws TabularException {
        Set<String> seen = new HashSet<>();
        for (String header : fileHeaders) {
            if (!seen.add(header)) {
                throw new TabularException("Duplicate header: " + header);
            }
        }
        for (TabularColumn<T> column : columns) {
            if (!seen.contains(column.header())) {
                throw new TabularException("Missing required column: " + column.header());
            }
        }
    }

    private static TabularCodec codec(TabularFormat format) {
        return format == TabularFormat.CSV ? CSV_CODEC : XLSX_CODEC;
    }

    private static Path withExtension(Path path, TabularFormat format) {
        Path name = path.getFileName();
        if (name == null) {
            return path;
        }
        String fileName = name.toString();
        if (fileName.lastIndexOf('.') < 1) {
            return path.resolveSibling(fileName + format.extension());
        }
        return path;
    }

    private static String fileName(Path path) {
        Path name = path.getFileName();
        return name == null ? path.toString() : name.toString();
    }

    private void setStatus(String text, boolean error) {
        boolean empty = text == null || text.isBlank();
        status.setText(empty ? " " : text);
        status.setForeground(error ? Theme.danger() : Theme.mutedText());
        status.setToolTipText(empty ? null : text);
    }

    private void showError(String message) {
        setStatus(message, true);
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        JOptionPane.showMessageDialog(peer, message, "File import/export",
                JOptionPane.ERROR_MESSAGE);
    }

    private static String messageFor(Throwable throwable) {
        if (throwable == null) {
            return "Unexpected file error.";
        }
        String message = throwable.getMessage();
        if (throwable instanceof IOException) {
            return message == null || message.isBlank()
                    ? "Could not process the file." : message;
        }
        return message == null || message.isBlank()
                ? "Unexpected file error." : "Unexpected file error: " + message;
    }

    private boolean showImportPreview(Path path, TabularImportResult<T> result) {
        if (GraphicsEnvironment.isHeadless()) {
            return false;
        }
        Window owner = SwingUtilities.getWindowAncestor(peer);
        JDialog dialog;
        if (owner instanceof Frame frame) {
            dialog = new JDialog(frame, "Import preview", true);
        } else if (owner instanceof Dialog dialogOwner) {
            dialog = new JDialog(dialogOwner, "Import preview", true);
        } else {
            dialog = new JDialog((Frame) null, "Import preview", true);
        }
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(Theme.GAP, Theme.GAP));
        content.setBackground(Theme.surface());
        content.setBorder(Theme.padded());

        String summaryText = "File: " + fileName(path) + "   |   "
                + result.validCount() + " valid, " + result.invalidCount() + " invalid row(s).";
        if (result.hasErrors()) {
            summaryText += " Only valid rows will be imported.";
        }
        JLabel summary = new JLabel(summaryText);
        summary.setFont(Theme.FONT_BOLD);

        JTable previewTable = new JTable(new PreviewModel(result.validRows()));
        previewTable.setFillsViewportHeight(true);
        previewTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        for (int i = 0; i < previewTable.getColumnCount(); i++) {
            previewTable.getColumnModel().getColumn(i).setPreferredWidth(140);
        }
        JScrollPane tableScroll = new JScrollPane(previewTable);
        tableScroll.setPreferredSize(new Dimension(640, 220));

        JComponent center = tableScroll;
        if (result.hasErrors()) {
            JTextArea errorArea = new JTextArea(errorText(result), 7, 70);
            errorArea.setEditable(false);
            errorArea.setFont(Theme.FONT);
            errorArea.setForeground(Theme.danger());
            errorArea.setBackground(Theme.background());
            JScrollPane errorScroll = new JScrollPane(errorArea);
            JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                    tableScroll, errorScroll);
            split.setResizeWeight(0.65);
            split.setBorder(null);
            center = split;
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setOpaque(false);
        JButton cancel = new JButton("Cancel");
        JButton confirm = new JButton("Import " + result.validCount() + " row(s)");
        confirm.setEnabled(result.hasValidRows());
        boolean[] confirmed = {false};
        cancel.addActionListener(e -> dialog.dispose());
        confirm.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });
        buttons.add(cancel);
        buttons.add(confirm);

        dialog.getRootPane().setDefaultButton(result.hasValidRows() ? confirm : cancel);
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        content.add(summary, BorderLayout.NORTH);
        content.add(center, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        dialog.setContentPane(content);
        dialog.pack();
        dialog.setLocationRelativeTo(peer);
        dialog.setVisible(true);
        dialog.dispose();
        return confirmed[0];
    }

    private static String errorText(TabularImportResult<?> result) {
        StringBuilder text = new StringBuilder();
        for (TabularRowError error : result.errors()) {
            if (text.length() > 0) {
                text.append('\n');
            }
            text.append(error.display());
        }
        return text.toString();
    }

    private final class PreviewModel extends AbstractTableModel {
        private final List<T> rows;

        private PreviewModel(List<T> rows) {
            this.rows = rows;
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return columns.size();
        }

        @Override
        public String getColumnName(int column) {
            return columns.get(column).header();
        }

        @Override
        public Object getValueAt(int row, int column) {
            return columns.get(column).valueOf(rows.get(row));
        }
    }
}
