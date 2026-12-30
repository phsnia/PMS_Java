package com.example.pms_java.Presentation;

import com.example.pms_java.Presentation.Components.Animation.SwingTransition;
import com.example.pms_java.Presentation.Components.Animation.TransitionDirection;
import com.example.pms_java.Presentation.Components.Animation.TransitionType;
import com.example.pms_java.Presentation.Components.Core.SwingApp;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.Crud.CrudDataSource;
import com.example.pms_java.Presentation.Components.Crud.CrudField;
import com.example.pms_java.Presentation.Components.Crud.CrudPage;
import com.example.pms_java.Presentation.Components.Crud.InMemoryCrudDataSourceCache;
import com.example.pms_java.Presentation.Components.Crud.SwingCrud;
import com.example.pms_java.Presentation.Components.Dashboard.Dashboard;
import com.example.pms_java.Presentation.Components.Dashboard.DashboardData;
import com.example.pms_java.Presentation.Components.DataGrid.Column;
import com.example.pms_java.Presentation.Components.DataGrid.ExportOptions;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.DragDrop.SwingFileDropZone;
import com.example.pms_java.Presentation.Components.Feedback.Alert.AlertSeverity;
import com.example.pms_java.Presentation.Components.Feedback.Alert.AlertVariant;
import com.example.pms_java.Presentation.Components.Feedback.Alert.SwingAlert;
import com.example.pms_java.Presentation.Components.Feedback.Dialog.DialogWidth;
import com.example.pms_java.Presentation.Components.Feedback.Dialog.SwingDialog;
import com.example.pms_java.Presentation.Components.Feedback.Progress.CircularProgressVariant;
import com.example.pms_java.Presentation.Components.Feedback.Progress.LinearProgress;
import com.example.pms_java.Presentation.Components.Feedback.Progress.LinearProgressVariant;
import com.example.pms_java.Presentation.Components.Feedback.Progress.ProgressColor;
import com.example.pms_java.Presentation.Components.Feedback.Skeleton.SkeletonAnimation;
import com.example.pms_java.Presentation.Components.Feedback.Skeleton.SkeletonVariant;
import com.example.pms_java.Presentation.Components.Button.ButtonColor;
import com.example.pms_java.Presentation.Components.Button.ButtonSize;
import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Checkbox.CheckboxColor;
import com.example.pms_java.Presentation.Components.Checkbox.CheckboxSize;
import com.example.pms_java.Presentation.Components.Checkbox.SwingCheckbox;
import com.example.pms_java.Presentation.Components.Icon.IconColor;
import com.example.pms_java.Presentation.Components.Icon.IconSize;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Icon.SvgIcon;
import com.example.pms_java.Presentation.Components.ImportExport.FileImportExport;
import com.example.pms_java.Presentation.Components.ImportExport.TabularColumn;
import com.example.pms_java.Presentation.Components.ImportExport.TabularRow;
import com.example.pms_java.Presentation.Components.ImportExport.TabularRowResult;
import com.example.pms_java.Presentation.Components.Layout.Align;
import com.example.pms_java.Presentation.Components.Layout.BoxColor;
import com.example.pms_java.Presentation.Components.Layout.Breakpoint;
import com.example.pms_java.Presentation.Components.Layout.ContainerWidth;
import com.example.pms_java.Presentation.Components.Layout.GridSize;
import com.example.pms_java.Presentation.Components.Layout.Justify;
import com.example.pms_java.Presentation.Components.Layout.SwingContainer;
import com.example.pms_java.Presentation.Components.Layout.SwingGrid;
import com.example.pms_java.Presentation.Components.Layout.SwingStack;
import com.example.pms_java.Presentation.Components.Select.SelectSize;
import com.example.pms_java.Presentation.Components.Select.SelectVariant;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;
import com.example.pms_java.Presentation.Components.SideBar.Dock;
import com.example.pms_java.Presentation.Components.SideBar.SwingSideBar;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;
import com.example.pms_java.Presentation.Components.TextField.TextFieldSize;
import com.example.pms_java.Presentation.Components.TextField.TextFieldVariant;
import com.example.pms_java.Presentation.Components.Slider.SliderColor;
import com.example.pms_java.Presentation.Components.Slider.SliderMark;
import com.example.pms_java.Presentation.Components.Slider.SliderOrientation;
import com.example.pms_java.Presentation.Components.Slider.SliderSize;
import com.example.pms_java.Presentation.Components.Slider.SliderValueLabel;
import com.example.pms_java.Presentation.Components.Switch.SwitchColor;
import com.example.pms_java.Presentation.Components.Switch.SwitchLabelPlacement;
import com.example.pms_java.Presentation.Components.Switch.SwitchSize;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @brief Manual smoke-test frame for every component; needs no database.
 * Run with `./gradlew runUiDemo`.
 */
public final class SwingDemo {

    private SwingDemo() {
    }

    /**
     * @brief Opens the demo window.
     */
    public static void main(String[] args) {
        Theme.install();
        SwingUtilities.invokeLater(SwingDemo::build);
    }

    private static void build() {
        UI ui = new UI();
        SwingApp app = ui.app("HMS Component Demo");
        app.addHeaderAction(ui.themeSelector().peer());

        SwingSideBar sidebar = ui.sidebar();
        sidebar.setWidth(180);
        sidebar.setSpacing(8);
        sidebar.setDock(Dock.RIGHT);
        CardLayout cards = new CardLayout();
        JPanel pages = new JPanel(cards);
        pages.setOpaque(false);

        String[] names = {"Text fields", "Data grid", "File drop",
                "Import / export", "Dashboard", "CRUD", "Button", "Checkbox", "Select",
                "Switch", "Slider", "Pagination", "Icons", "Animation",
                "Alert", "Skeleton", "Progress", "Dialog",
                "Stack", "Grid", "Box", "Container"};
        sidebar.addSection("Components");
        for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            final int index = i;
            sidebar.addItem(name, () -> {
                cards.show(pages, name);
                sidebar.setActive(index);
            });
        }
        sidebar.setActive(0);

        pages.add(textFieldDemo(ui), names[0]);
        pages.add(dataGridDemo(ui, app, names[1]), names[1]);
        pages.add(fileDropDemo(ui), names[2]);
        pages.add(fileImportExportDemo(ui), names[3]);
        pages.add(dashboardDemo(ui), names[4]);
        pages.add(crudDemo(ui), names[5]);
        pages.add(buttonDemo(ui), names[6]);
        pages.add(checkboxDemo(ui), names[7]);
        pages.add(selectDemo(ui), names[8]);
        pages.add(switchDemo(ui), names[9]);
        pages.add(sliderDemo(ui), names[10]);
        pages.add(paginationDemo(ui), names[11]);
        pages.add(iconsDemo(ui), names[12]);
        pages.add(animationDemo(ui), names[13]);
        pages.add(alertDemo(ui), names[14]);
        pages.add(skeletonDemo(ui), names[15]);
        pages.add(progressDemo(ui), names[16]);
        pages.add(dialogDemo(ui), names[17]);
        pages.add(stackDemo(ui), names[18]);
        pages.add(gridDemo(ui), names[19]);
        pages.add(boxDemo(ui), names[20]);
        pages.add(containerDemo(ui), names[21]);

        app.sidebar(sidebar);
        app.setContent(pages);
        app.setStatus("Demo mode - no database connection");
        app.size(1000, 640);
        app.show();
    }

    private static DemoPage page(String title) {
        return new DemoPage(title);
    }

    /**
     * Demo page whose rows keep their preferred size. The body is pinned to the
     * top and scrolled if needed, so fields are not stretched over the remaining
     * page height.
     */
    private static final class DemoPage extends JPanel {
        private final SwingStack body = SwingStack.column().gap(8);

        private DemoPage(String title) {
            super(new BorderLayout());
            setBackground(Theme.surface());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.border()),
                    BorderFactory.createEmptyBorder(16, 16, 16, 16)));

            JLabel heading = new JLabel(title);
            heading.setFont(Theme.FONT_BOLD);
            add(heading, BorderLayout.NORTH);

            body.peer().setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

            JScrollPane scroll = new JScrollPane(body.peer(),
                    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            scroll.setBorder(null);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.getVerticalScrollBar().setUnitIncrement(16);
            add(scroll, BorderLayout.CENTER);
        }

        /**
         * Adds a left-aligned row that respects the component's preferred size.
         */
        private DemoPage addField(JComponent component) {
            body.add(SwingStack.row().align(Align.START).add(component).peer());
            return this;
        }

        /**
         * Adds a component that fills the width and chooses its own height.
         */
        private DemoPage addWide(JComponent component) {
            body.add(new SwingGrid().add(component, 12).peer());
            return this;
        }
    }

    private static DemoPage textFieldDemo(UI ui) {
        DemoPage panel = page("TextField states");
        JLabel events = new JLabel("Events appear here");

        SwingTextField normal = ui.textfield().label("Outlined").placeholder("Your name");
        SwingTextField filled = ui.textfield("Default value").label("Filled")
                .variant(TextFieldVariant.FILLED).helperText("Some important text");
        SwingTextField standard = ui.textfield().label("Standard")
                .variant(TextFieldVariant.STANDARD).required(true);
        SwingTextField small = ui.textfield().label("Small").size(TextFieldSize.SMALL)
                .placeholder("Small field");
        SwingTextField error = ui.textfield("bad@").label("Email")
                .setError("Enter a valid email");
        SwingTextField disabled = ui.textfield("Disabled value").label("Disabled")
                .setEnabled(false);
        SwingTextField password = ui.textfield().label("Password").placeholder("Password")
                .password(true);
        SwingTextField limited = ui.textfield().label("Max 8 characters")
                .placeholder("Type...").maxLength(8);
        SwingTextField readOnly = ui.textfield("Default Value").label("Read only")
                .readOnly(true).helperText("Read only field");
        SwingTextField submit = ui.textfield().label("Press Enter")
                .placeholder("Type and press Enter")
                .onSubmit(value -> events.setText("Submitted: " + value))
                .onChange(value -> events.setText("Typing: " + value));
        SwingTextField multiline = ui.textfield("Line one\nLine two")
                .label("Multiline").multiline(true).minRows(1).maxRows(2)
                .helperText("minRows = 1, maxRows = 2 — grows with content");

        panel.addField(componentRow(normal.peer(), filled.peer()));
        panel.addField(componentRow(standard.peer(), small.peer()));
        panel.addField(componentRow(error.peer(), disabled.peer()));
        panel.addField(componentRow(password.peer(), limited.peer()));
        panel.addField(componentRow(readOnly.peer(), submit.peer()));
        panel.addField(componentRow(multiline.peer()));
        panel.addField(events);

        JLabel values = new JLabel("text() never returns the label or placeholder");
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        javax.swing.JButton read = new javax.swing.JButton("Read values");
        read.addActionListener(e -> values.setText(
                "normal='" + normal.text() + "' password='" + password.text() + "'"));
        actions.add(read);
        panel.addField(values);
        panel.addField(actions);
        return panel;
    }

    private static DemoPage fileDropDemo(UI ui) {
        DemoPage panel = page("File drop");
        JLabel status = new JLabel("Drop local files or an image onto the target");

        SwingFileDropZone zone = (SwingFileDropZone) ui.fileDropZone();
        zone.setPrompt("Drop local files here")
                .onFilesDropped(paths -> status.setText(
                        "Accepted " + paths.size()
                                + " file(s); preview uses the first decodable image: " + paths))
                .onDropRejected(reason -> status.setText("Rejected: " + reason));

        CircleButton removePreview = new CircleButton();
        removePreview.addActionListener(e -> {
            zone.clearPreview();
            status.setText("Preview cleared");
        });

        JPanel imageArea = new PreviewOverlay(zone, removePreview);
        imageArea.setPreferredSize(new Dimension(520, 240));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        javax.swing.JButton toggle = new javax.swing.JButton("Toggle enabled");
        toggle.addActionListener(e -> {
            boolean enable = !zone.peer().isEnabled();
            zone.setEnabled(enable);
            status.setText("Drop zone " + (enable ? "enabled" : "disabled"));
        });
        actions.add(toggle);

        panel.addField(imageArea);
        panel.addField(status);
        panel.addField(actions);
        return panel;
    }

    /**
     * Demo-only overlay that keeps the drop target full-size and moves the clear
     * button to the top-right of the drawn preview. Preview updates revalidate
     * the target, so this layout runs again when the image appears or clears.
     */
    private static final class PreviewOverlay extends JPanel {
        private static final int BUTTON_INSET = 6;

        private final SwingFileDropZone zone;
        private final JPanel target;
        private final CircleButton remove;

        private PreviewOverlay(SwingFileDropZone zone, CircleButton remove) {
            super(null);
            this.zone = zone;
            this.target = zone.peer();
            this.remove = remove;
            setOpaque(false);
            add(target);
            add(remove);
            // Index 0 is the top of Swing's z-order.
            setComponentZOrder(remove, 0);
            remove.setVisible(false);
            zone.onPreviewChanged(this::updateRemoveButton);
        }

        @Override
        public void doLayout() {
            target.setBounds(0, 0, getWidth(), getHeight());
            updateRemoveButton();
        }

        private void updateRemoveButton() {
            Rectangle preview = zone.previewBounds();
            boolean visible = preview.width > 0 && preview.height > 0;
            remove.setVisible(visible);
            if (visible) {
                remove.setBounds(clearButtonBounds(preview));
            }
            remove.repaint();
            repaint();
        }

        /**
         * Bounds of the clear button, pinned to the preview's top-right. A
         * preview narrower than the button keeps the button inside the target
         * instead of sliding past the preview's left edge.
         */
        private static Rectangle clearButtonBounds(Rectangle preview) {
            int size = CircleButton.SIZE;
            int x = Math.max(preview.x,
                    preview.x + preview.width - size - BUTTON_INSET);
            int y = preview.y + BUTTON_INSET;
            return new Rectangle(x, y, size, size);
        }
    }

    /**
     * Small translucent circular X button drawn over the top-right of the drop
     * target. It only paints itself, so it stays legible on any image.
     */
    private static final class CircleButton extends JButton {
        private static final int SIZE = 26;

        private CircleButton() {
            setPreferredSize(new Dimension(SIZE, SIZE));
            setMinimumSize(new Dimension(SIZE, SIZE));
            setMaximumSize(new Dimension(SIZE, SIZE));
            setToolTipText("Remove preview");
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                Rectangle circle = circleBounds();
                g2.setColor(getModel().isRollover()
                        ? new Color(190, 40, 40, 210)
                        : new Color(0, 0, 0, 150));
                g2.fillOval(circle.x, circle.y, circle.width, circle.height);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(Math.max(1.5f, circle.width / 10f),
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                drawX(g2, xSquare(circle, Math.max(5, circle.width / 4)));
            } finally {
                g2.dispose();
            }
        }

        /**
         * Largest square centered inside the button; the circle fills it.
         */
        private Rectangle circleBounds() {
            int diameter = Math.min(getWidth(), getHeight());
            return new Rectangle((getWidth() - diameter) / 2,
                    (getHeight() - diameter) / 2, diameter, diameter);
        }

        /**
         * Square inset from the circle's bounds; its diagonals are the X strokes.
         */
        private static Rectangle xSquare(Rectangle circle, int pad) {
            return new Rectangle(circle.x + pad, circle.y + pad,
                    circle.width - 2 * pad, circle.height - 2 * pad);
        }

        /**
         * Draws the X as the two diagonals of the given square.
         */
        private static void drawX(Graphics2D g2, Rectangle square) {
            g2.drawLine(square.x, square.y,
                    square.x + square.width, square.y + square.height);
            g2.drawLine(square.x + square.width, square.y,
                    square.x, square.y + square.height);
        }
    }

    /**
     * Demonstrates the screen-owned import/export contract: the component owns
     * file selection, parsing, preview, and errors, while the demo owns the
     * mapper and the decision to append confirmed rows to its table.
     */
    private static JPanel fileImportExportDemo(UI ui) {
        JPanel panel = new JPanel(new BorderLayout(0, Theme.GAP));
        panel.setBackground(Theme.surface());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border()),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        SwingDataGrid<MangaRow> table = ui.dataGrid();
        table.addColumn(Column.of("ID", String.class, MangaRow::id).width(80))
                .addColumn(Column.of("Title", String.class, MangaRow::title).width(240))
                .addColumn(Column.of("Status", String.class, MangaRow::status).width(120))
                .addColumn(Column.of("Year", Short.class, MangaRow::year).width(80))
                .addColumn(Column.of("Author", String.class, MangaRow::author).width(160));
        table.rows(samples());
        table.pageSize(8);
        // This page shows the separate import/export toolbar, so the grid leaves out its own button.
        ExportOptions<MangaRow> off = new ExportOptions<MangaRow>().disableToolbarButton(true);
        table.csvOptions(off).excelOptions(off).printOptions(off);

        JLabel count = new JLabel();
        Runnable updateCount = () -> count.setText("Table rows: " + table.rowCount()
                + "  |  Export includes every row, not only this page.");
        updateCount.run();

        FileImportExport<MangaRow, JPanel> transfer = ui.<MangaRow>fileImportExport()
                .setColumns(List.of(
                        TabularColumn.of("ID", MangaRow::id),
                        TabularColumn.of("Title", MangaRow::title),
                        TabularColumn.of("Status", MangaRow::status),
                        TabularColumn.of("Year", MangaRow::year),
                        TabularColumn.of("Author", MangaRow::author)))
                .setItems(table::rows)
                .setRowMapper(SwingDemo::mapMangaRow)
                .setImportHandler(rows -> {
                    rows.forEach(table::addRow);
                    updateCount.run();
                });

        panel.add(transfer.peer(), BorderLayout.NORTH);
        panel.add(table.peer(), BorderLayout.CENTER);
        panel.add(count, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Header-keyed mapping and validation owned by the consuming screen.
     */
    private static TabularRowResult<MangaRow> mapMangaRow(TabularRow row) {
        String id = row.valueOrDefault("ID", "").trim();
        if (id.isEmpty()) {
            return TabularRowResult.invalid("ID", "ID is required.");
        }
        String title = row.valueOrDefault("Title", "").trim();
        if (title.isEmpty()) {
            return TabularRowResult.invalid("Title", "Title is required.");
        }
        String status = row.valueOrDefault("Status", "").trim().toLowerCase(Locale.ROOT);
        if (!status.equals("ongoing") && !status.equals("completed") && !status.equals("hiatus")) {
            return TabularRowResult.invalid("Status",
                    "Status must be ongoing, completed, or hiatus.");
        }
        String yearText = row.valueOrDefault("Year", "").trim();
        Short year = null;
        if (!yearText.isEmpty()) {
            year = parseYear(yearText);
            if (year == null) {
                return TabularRowResult.invalid("Year", "Year must be a whole number.");
            }
        }
        String author = row.valueOrDefault("Author", "").trim();
        return TabularRowResult.valid(new MangaRow(id, title, status, year, author));
    }

    /**
     * Values-only dashboard example: the demo builds a snapshot from local
     * sample values, exactly as a screen would map raw query results.
     */
    private static JComponent dashboardDemo(UI ui) {
        Dashboard<JScrollPane> dashboard = ui.dashboard();
        dashboard.setTitle("Library overview");

        AtomicInteger tick = new AtomicInteger();
        dashboard.setRefreshHandler(() ->
                dashboard.setData(dashboardSamples(tick.incrementAndGet())));
        dashboard.setData(dashboardSamples(0));
        return dashboard.peer();
    }

    private static DashboardData dashboardSamples(int tick) {
        int active = 120 + tick * 6;
        int overdue = 8 + tick;
        int returned = 42 + tick * 3;
        return DashboardData.builder()
                .kpi("Active loans", String.valueOf(active),
                        "+" + (6 + tick) + " this week")
                .kpi("Overdue", String.valueOf(overdue), "Needs review")
                .kpi("Returned", String.valueOf(returned), "This month")
                .kpi("Members", "1,284", "+24 new")
                .lineChart("Loans per month",
                        List.of("Jan", "Feb", "Mar", "Apr", "May", "Jun"),
                        List.of(42.0 + tick, 58.0 + tick, 51.0,
                                72.0, 65.0, 84.0 + tick))
                .barChart("Loan status",
                        List.of("Active", "Overdue", "Returned", "Reserved"),
                        List.of((double) active, (double) overdue,
                                (double) returned, 18.0))
                .build();
    }

    private static DemoPage switchDemo(UI ui) {
        DemoPage panel = page("Switch");
        JLabel result = new JLabel("Toggle the live switch");
        panel.addField(componentRow(ui.switchInput("Live switch")
                .onChange(on -> result.setText("Switch: " + (on ? "on" : "off"))).peer()));
        panel.addField(result);
        panel.addField(componentRow(
                ui.switchInput("Label").checked(true).peer(),
                ui.switchInput("Required").required(true).peer(),
                ui.switchInput("Disabled").setEnabled(false).peer(),
                ui.switchInput("Disabled on").checked(true).setEnabled(false).peer()));
        panel.addField(componentRow(
                ui.switchInput("Primary").checked(true).peer(),
                ui.switchInput("Secondary").checked(true).color(SwitchColor.SECONDARY).peer(),
                ui.switchInput("Error").checked(true).color(SwitchColor.ERROR).peer(),
                ui.switchInput("Default").checked(true).color(SwitchColor.DEFAULT).peer()));
        panel.addField(componentRow(
                ui.switchInput("Small").size(SwitchSize.SMALL).checked(true).peer(),
                ui.switchInput("Medium").checked(true).peer(),
                ui.switchInput("Label first").labelPlacement(SwitchLabelPlacement.START).peer()));
        return panel;
    }

    private static DemoPage sliderDemo(UI ui) {
        DemoPage panel = page("Slider");
        JLabel result = new JLabel("Drag a thumb, or focus it and use the arrow keys");
        SliderMark[] temperatures = {new SliderMark(0, "0°C"), new SliderMark(20, "20°C"),
                new SliderMark(37, "37°C"), new SliderMark(100, "100°C")};
        panel.addField(componentRow(
                ui.slider().value(30).valueLabel(SliderValueLabel.AUTO)
                        .onChange(values -> result.setText("Moving: " + values))
                        .onChangeCommitted(values -> result.setText("Selected: " + values)).peer(),
                ui.slider().value(70).size(SliderSize.SMALL).color(SliderColor.SECONDARY).peer(),
                ui.slider().value(40).setEnabled(false).peer()));
        panel.addField(result);
        panel.addField(componentRow(
                ui.slider(10, 110).value(30).step(10).marks(true).valueLabel(SliderValueLabel.AUTO).peer(),
                ui.slider().value(80).step(10).marks(temperatures).valueLabel(SliderValueLabel.ON)
                        .valueLabelFormat(value -> Math.round(value) + "°C").peer()));
        panel.addField(componentRow(
                ui.slider().values(20, 40).valueLabel(SliderValueLabel.AUTO).accessibleName("Price").peer(),
                ui.slider().value(20).marks(temperatures).marksOnly(true).color(SliderColor.ERROR).peer()));
        panel.addField(componentRow(
                ui.slider().orientation(SliderOrientation.VERTICAL).value(30).valueLabel(SliderValueLabel.AUTO).peer(),
                ui.slider().orientation(SliderOrientation.VERTICAL).values(20, 37).marks(temperatures).peer()));
        return panel;
    }

    private static DemoPage alertDemo(UI ui) {
        DemoPage panel = page("Alert");
        for (AlertSeverity severity : AlertSeverity.values()) {
            panel.addWide(ui.alert(severity, "This is the standard alert for " + severity + ".").peer());
        }
        panel.addWide(ui.alert(AlertSeverity.INFO, "Outlined").variant(AlertVariant.OUTLINED).peer());
        panel.addWide(ui.alert(AlertSeverity.ERROR, "Filled").variant(AlertVariant.FILLED).peer());
        panel.addWide(ui.alert(AlertSeverity.WARNING, "The order was saved, but the printer did not answer. "
                + "Check that it is switched on and connected, then print the receipt again from the order page.")
                .title("Receipt not printed")
                .action(ui.button("Retry").size(ButtonSize.SMALL).variant(ButtonVariant.TEXT).peer()).peer());

        SwingAlert closable = ui.alert("Close me").showIcon(false);
        SwingTransition collapse = ui.collapse(closable.peer()).show();
        closable.onClose(collapse::hide);
        panel.addWide(collapse.peer());
        panel.addField(ui.button("Show again").variant(ButtonVariant.OUTLINED).onClick(collapse::show).peer());
        return panel;
    }

    private static DemoPage skeletonDemo(UI ui) {
        DemoPage panel = page("Skeleton");
        SwingButton loaded = ui.button("Loaded button");
        CardLayout cards = new CardLayout();
        JPanel content = new JPanel(cards);
        content.setOpaque(false);
        content.add(componentRow(ui.skeleton().sizeOf(loaded.peer()).variant(SkeletonVariant.ROUNDED).peer()), "loading");
        content.add(componentRow(loaded.peer()), "loaded");
        panel.addField(ui.checkbox("Loaded").onChange(on -> cards.show(content, on ? "loaded" : "loading")).peer());
        panel.addField(content);
        for (SkeletonAnimation animation : SkeletonAnimation.values()) {
            panel.addField(componentRow(new JLabel(animation.name()),
                    ui.skeleton(SkeletonVariant.CIRCULAR).width(40).height(40).animation(animation).peer(),
                    ui.skeleton(SkeletonVariant.RECTANGULAR).width(120).height(60).animation(animation).peer(),
                    ui.skeleton(SkeletonVariant.ROUNDED).width(120).height(60).animation(animation).peer()));
            panel.addWide(ui.skeleton().animation(animation).peer());
        }
        panel.addWide(ui.skeleton().font(Theme.TITLE_FONT).peer());
        return panel;
    }

    private static DemoPage progressDemo(UI ui) {
        DemoPage panel = page("Progress");
        List<JComponent> circles = new ArrayList<>();
        for (ProgressColor color : ProgressColor.values()) {
            circles.add(ui.circularProgress().color(color).peer());
        }
        panel.addField(componentRow(circles.toArray(JComponent[]::new)));
        panel.addField(componentRow(
                ui.circularProgress().size(24).peer(),
                ui.circularProgress().variant(CircularProgressVariant.DETERMINATE).showTrack(true).value(25).peer(),
                ui.circularProgress().variant(CircularProgressVariant.DETERMINATE).showTrack(true).size(56)
                        .showLabel(true).value(70).peer()));
        panel.addWide(ui.linearProgress().peer());
        panel.addWide(ui.linearProgress().variant(LinearProgressVariant.QUERY).color(ProgressColor.SECONDARY).peer());
        panel.addWide(ui.linearProgress().variant(LinearProgressVariant.BUFFER).valueBuffer(60).value(30).peer());

        LinearProgress upload = ui.linearProgress().variant(LinearProgressVariant.DETERMINATE)
                .bounds(0, 8).showLabel(true).labelFormat(files -> Math.round(files) + " of 8 files")
                .accessibleName("Upload");
        panel.addWide(upload.peer());
        Timer timer = new Timer(500, null);
        timer.addActionListener(e -> {
            upload.value(upload.value() + 1);
            if (upload.value() == upload.max()) {
                timer.stop();
            }
        });
        panel.addField(ui.button("Upload").onClick(() -> {
            upload.value(0);
            timer.restart();
        }).peer());
        return panel;
    }

    private static DemoPage dialogDemo(UI ui) {
        DemoPage panel = page("Dialog");
        JLabel result = new JLabel("Open a dialog");

        SwingDialog confirm = ui.dialog(panel).title("Delete this order?").text("This cannot be undone.").alert(true)
                .onClose(reason -> result.setText("Dismissed: " + reason));
        confirm.actions(
                ui.button("Cancel").variant(ButtonVariant.TEXT).onClick(confirm::close),
                ui.button("Delete").color(ButtonColor.ERROR).onClick(() -> {
                    confirm.close();
                    result.setText("Deleted");
                }));

        SwingTextField name = ui.textfield().label("Name").fullWidth(true);
        SwingSelect role = ui.select("Cashier", "Manager").label("Role");
        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.add(name.peer());
        fields.add(Box.createVerticalStrut(8));
        fields.add(role.peer());
        SwingDialog form = ui.dialog(panel).title("New user").content(fields)
                .maxWidth(DialogWidth.XS).fullWidth(true);
        form.actions(
                ui.button("Delete...").variant(ButtonVariant.TEXT).onClick(confirm::open),
                ui.button("Save").onClick(() -> {
                    form.close();
                    result.setText("Saved: " + name.text());
                }));

        SwingDialog terms = ui.dialog(panel).title("Terms").dividers(true)
                .text("Every sale is final unless the law says otherwise.\n".repeat(60));
        terms.actions(ui.button("Agree").onClick(terms::close));

        SwingDialog full = ui.dialog(panel).title("Full screen").fullScreen(true).text("Press Escape to go back.");
        full.actions(ui.button("Close").onClick(full::close));

        SwingDialog floating = ui.dialog(panel).title("Not modal").modal(false).text("The page can still be used.");
        floating.actions(ui.button("Close").onClick(floating::close));

        panel.addField(result);
        panel.addField(componentRow(
                ui.button("Alert dialog").onClick(confirm::open).peer(),
                ui.button("Form").onClick(form::open).peer(),
                ui.button("Long text").onClick(terms::open).peer(),
                ui.button("Full screen").onClick(full::open).peer(),
                ui.button("Not modal").onClick(floating::open).peer()));
        return panel;
    }

    private static DemoPage paginationDemo(UI ui) {
        DemoPage panel = page("Pagination");
        JLabel result = new JLabel("Page 5 of 10");
        panel.addField(componentRow(ui.pagination(10).page(5)
                .onChange(number -> result.setText("Page " + number + " of 10")).peer()));
        panel.addField(result);
        panel.addField(componentRow(ui.pagination(4).peer()));
        panel.addField(componentRow(ui.pagination(100).page(50).boundaryCount(1).siblingCount(1).peer()));
        panel.addField(componentRow(ui.pagination(10).setEnabled(false).peer()));
        return panel;
    }

    private static DemoPage buttonDemo(UI ui) {
        DemoPage panel = page("Button");
        JLabel result = new JLabel("Click a button");

        panel.addField(componentRow(
                ui.button("Text").peer(),
                ui.button("Contained").variant(ButtonVariant.CONTAINED).peer(),
                ui.button("Outlined").variant(ButtonVariant.OUTLINED).peer()));

        panel.addField(componentRow(
                ui.button("Secondary").variant(ButtonVariant.CONTAINED)
                        .color(ButtonColor.SECONDARY).peer(),
                ui.button("Error").variant(ButtonVariant.OUTLINED).color(ButtonColor.ERROR).peer(),
                ui.button("Disabled").variant(ButtonVariant.CONTAINED)
                        .setEnabled(false).peer()));

        panel.addField(componentRow(
                ui.button("Small").variant(ButtonVariant.CONTAINED).size(ButtonSize.SMALL).peer(),
                ui.button("Medium").variant(ButtonVariant.CONTAINED).size(ButtonSize.MEDIUM).peer(),
                ui.button("Large").variant(ButtonVariant.CONTAINED).size(ButtonSize.LARGE).peer()));

        panel.addField(componentRow(
                ui.button("Delete").variant(ButtonVariant.OUTLINED)
                        .color(ButtonColor.ERROR)
                        .startIcon(ui.icon(MaterialIcon.DELETE)).peer(),
                ui.button("Send").variant(ButtonVariant.CONTAINED)
                        .endIcon(ui.icon(MaterialIcon.ARROW_FORWARD)).peer()));

        SwingButton save = ui.button("Save").variant(ButtonVariant.CONTAINED);
        save.onClick(() -> {
            save.loading(true);
            result.setText("Saving...");
            Timer timer = new Timer(900, e -> {
                save.loading(false);
                result.setText("Saved");
            });
            timer.setRepeats(false);
            timer.start();
        });
        SwingButton clickDemo = ui.button("Click demo").variant(ButtonVariant.TEXT)
                .onClick(() -> result.setText("Click demo clicked"));
        panel.addField(componentRow(save.peer(), clickDemo.peer()));

        SwingButton fullWidth = ui.button("Full width").variant(ButtonVariant.CONTAINED)
                .fullWidth(true)
                .onClick(() -> result.setText("Full width clicked"));
        JPanel holder = new JPanel(new BorderLayout());
        holder.setOpaque(false);
        holder.setPreferredSize(new Dimension(420, 36));
        holder.setMaximumSize(new Dimension(420, 36));
        holder.add(fullWidth.peer(), BorderLayout.CENTER);
        panel.addField(holder);

        panel.addField(result);
        return panel;
    }

    private static DemoPage checkboxDemo(UI ui) {
        DemoPage panel = page("Checkbox");
        JLabel result = new JLabel("Toggle the live checkbox");

        panel.addField(componentRow(
                ui.checkbox("Label").checked(true).peer(),
                ui.checkbox("Required").required(true).peer(),
                ui.checkbox("Disabled").setEnabled(false).peer(),
                ui.checkbox("Disabled checked").checked(true).setEnabled(false).peer()));

        panel.addField(componentRow(
                ui.checkbox("Primary").checked(true).peer(),
                ui.checkbox("Secondary").checked(true).color(CheckboxColor.SECONDARY).peer(),
                ui.checkbox("Error").checked(true).color(CheckboxColor.ERROR).peer(),
                ui.checkbox("Default").checked(true).color(CheckboxColor.DEFAULT).peer()));

        panel.addField(componentRow(
                ui.checkbox("Small").size(CheckboxSize.SMALL).checked(true).peer(),
                ui.checkbox("Medium").size(CheckboxSize.MEDIUM).checked(true).peer(),
                ui.checkbox("Indeterminate").indeterminate(true).peer()));

        SwingCheckbox live = ui.checkbox("Live checkbox");
        live.onChange(value -> result.setText("Checkbox: " + value));
        panel.addField(componentRow(live.peer()));

        panel.addField(result);
        return panel;
    }

    private static DemoPage selectDemo(UI ui) {
        DemoPage panel = page("Select");
        JLabel result = new JLabel("Choose tags");

        panel.addField(componentRow(
                ui.select("Option 1", "Option 2", "Option 3").label("Outlined")
                        .placeholder("Choose...").peer(),
                ui.select("Option 1", "Option 2", "Option 3").label("Filled")
                        .variant(SelectVariant.FILLED).value("Option 2").peer(),
                ui.select("Option 1", "Option 2", "Option 3").label("Standard")
                        .variant(SelectVariant.STANDARD).value("Option 3").peer()));

        panel.addField(componentRow(
                ui.select("Small", "Medium", "Large").label("Small")
                        .size(SelectSize.SMALL).peer(),
                ui.select("A", "B", "C").label("Medium").value("B").peer(),
                ui.select("A", "B", "C").label("Required").required(true)
                        .setError("Please choose an option").peer()));

        SwingSelect tags = ui.select("Java", "Swing", "SQL", "Docker").multiple(true)
                .label("Multiple").placeholder("Select tags").values("Java");
        tags.onChange(values -> result.setText("Select: " + String.join(", ", values)));
        panel.addField(componentRow(
                tags.peer(),
                ui.select("A", "B").label("Disabled").setEnabled(false)
                        .placeholder("Disabled").peer()));

        panel.addField(result);
        return panel;
    }

    private static JPanel tile(UI ui, String text) {
        return ui.box(new JLabel(text)).padding(12).color(BoxColor.BACKGROUND).border(true).rounded(6).peer();
    }

    private static DemoPage stackDemo(UI ui) {
        DemoPage panel = page("Stack");
        SwingStack row = ui.row().gap(8).align(Align.CENTER)
                .add(tile(ui, "One"), tile(ui, "Two"), ui.button("Button").peer());
        SwingSelect align = ui.select("STRETCH", "START", "CENTER", "END").label("Align").value("CENTER")
                .onChange(value -> row.align(Align.valueOf(value.getFirst())));
        SwingSelect justify = ui.select("START", "CENTER", "END", "SPACE_BETWEEN").label("Justify").value("START")
                .onChange(value -> row.justify(Justify.valueOf(value.getFirst())));
        panel.addField(ui.row().gap(16).align(Align.CENTER).add(align.peer(), justify.peer(),
                ui.checkbox("Dividers").onChange(row::dividers).peer()).peer());
        panel.addWide(ui.slider(0, 48).value(8).onChange(value -> row.gap(value.getFirst().intValue())).peer());
        panel.addWide(row.peer());

        panel.addWide(ui.stack().gap(8).add(
                new JLabel("A search field that takes the remaining space, and text that wraps:"),
                ui.row().gap(8).align(Align.CENTER).grow(ui.textfield().label("Search").peer())
                        .add(ui.button("Search").peer()).peer(),
                ui.alert(AlertSeverity.INFO, "Make the window narrower. This alert needs more lines then, and "
                        + "everything below it moves down without any code in the page.").peer(),
                ui.row().gap(8).justify(Justify.END).add(ui.button("Cancel").variant(ButtonVariant.TEXT).peer(),
                        ui.button("Save").peer()).peer()).peer());
        return panel;
    }

    private static DemoPage gridDemo(UI ui) {
        DemoPage panel = page("Grid");
        SwingGrid cards = ui.grid().gap(12);
        GridSize size = GridSize.of(12).from(Breakpoint.SM, 6).from(Breakpoint.MD, 3);
        for (String name : List.of("Rooms", "Guests", "Orders", "Revenue")) {
            cards.add(tile(ui, name), size);
        }
        panel.addWide(cards.peer());
        panel.addWide(ui.grid().gap(12)
                .add(ui.textfield().label("First name").peer(), 6)
                .add(ui.textfield().label("Last name").peer(), 6)
                .add(ui.textfield().label("Street").peer(), 8)
                .add(ui.select("Hanoi", "Hue").label("City").peer(), 4)
                .add(ui.button("Save").peer(), GridSize.auto()).peer());
        panel.addWide(ui.grid().gap(4).add(tile(ui, "grow")).add(tile(ui, "natural width"), GridSize.auto())
                .add(tile(ui, "grow")).peer());
        return panel;
    }

    private static DemoPage boxDemo(UI ui) {
        DemoPage panel = page("Box");
        panel.addWide(ui.grid().gap(16)
                .add(ui.box(new JLabel("Padding only")).padding(16).peer(), GridSize.auto())
                .add(ui.box(new JLabel("Background")).padding(16).color(BoxColor.BACKGROUND).peer(), GridSize.auto())
                .add(ui.box(new JLabel("Border")).padding(16).border(true).peer(), GridSize.auto())
                .add(ui.box(new JLabel("Rounded card")).padding(16, 32).color(BoxColor.BACKGROUND).border(true)
                        .rounded(12).peer(), GridSize.auto()).peer());
        return panel;
    }

    private static DemoPage containerDemo(UI ui) {
        DemoPage panel = page("Container");
        SwingContainer container = ui.container(tile(ui, "Centered content")).maxWidth(ContainerWidth.XS);
        SwingSelect width = ui.select("XS", "SM", "MD", "LG", "XL", "NONE").label("Largest width").value("XS")
                .onChange(value -> container.maxWidth(ContainerWidth.valueOf(value.getFirst())));
        panel.addField(ui.row().gap(16).align(Align.CENTER).add(width.peer(),
                ui.checkbox("Side padding").checked(true).onChange(container::gutters).peer()).peer());
        panel.addWide(ui.box(container.peer()).border(true).peer());
        return panel;
    }

    private static JPanel componentRow(JComponent... components) {
        return SwingStack.row().gap(8).align(Align.START).add(components).peer();
    }

    private static DemoPage iconsDemo(UI ui) {
        DemoPage panel = page("Icons — Material SVG icons");

        JPanel gallery = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 8));
        gallery.setOpaque(false);
        for (MaterialIcon icon : MaterialIcon.values()) {
            String name = icon.name().toLowerCase(Locale.ROOT).replace('_', ' ');
            gallery.add(ui.icon(icon).titleAccess(name).peer());
        }
        panel.addField(gallery);

        panel.addField(componentRow(
                ui.icon(MaterialIcon.STAR).color(IconColor.INHERIT).peer(),
                ui.icon(MaterialIcon.STAR).color(IconColor.PRIMARY).peer(),
                ui.icon(MaterialIcon.STAR).color(IconColor.SECONDARY).peer(),
                ui.icon(MaterialIcon.STAR).color(IconColor.ACTION).peer(),
                ui.icon(MaterialIcon.ERROR).color(IconColor.ERROR).peer(),
                ui.icon(MaterialIcon.STAR).color(IconColor.DISABLED).peer()));

        panel.addField(componentRow(
                ui.icon(MaterialIcon.HOME).fontSize(IconSize.SMALL).peer(),
                ui.icon(MaterialIcon.HOME).fontSize(IconSize.MEDIUM).peer(),
                ui.icon(MaterialIcon.HOME).fontSize(IconSize.LARGE).peer(),
                ui.icon(MaterialIcon.HOME).fontSize(40).htmlColor(new Color(46, 125, 50)).peer()));

        panel.addField(componentRow(
                ui.button("Delete").variant(ButtonVariant.OUTLINED)
                        .color(ButtonColor.ERROR)
                        .startIcon(ui.icon(MaterialIcon.DELETE)).peer(),
                ui.button("Save").variant(ButtonVariant.CONTAINED)
                        .startIcon(ui.icon(MaterialIcon.SAVE)).peer(),
                ui.button("Next").variant(ButtonVariant.TEXT)
                        .endIcon(ui.icon(MaterialIcon.ARROW_FORWARD)).peer()));

        SvgIcon custom = ui.icon("M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z")
                .color(IconColor.PRIMARY).titleAccess("Custom path home");
        panel.addField(componentRow(
                new JLabel("Custom path:"), custom.peer(),
                new JLabel("Hover an icon to see its title")));
        return panel;
    }

    // Package-private so the smoke test can drive the page without a window.
    static JPanel animationDemo(UI ui) {
        DemoPage panel = page("Animation — Fade / Grow / Slide / Zoom / Collapse");
        for (TransitionType type : TransitionType.values()) {
            String name = type.name().charAt(0) + type.name().substring(1).toLowerCase(Locale.ROOT);
            JLabel card = new JLabel(name + " content");
            card.setOpaque(true);
            card.setBackground(Theme.tableHeader());
            card.setBorder(Theme.cardBorder());

            SwingTransition transition = ui.transition(type, card)
                    .direction(TransitionDirection.LEFT)
                    .duration(0).show().duration(600);
            JPanel controls = componentRow(
                    ui.button("Show " + name).variant(ButtonVariant.OUTLINED)
                            .onClick(transition::show).peer(),
                    ui.button("Hide " + name).variant(ButtonVariant.OUTLINED)
                            .onClick(transition::hide).peer());

            if (type == TransitionType.COLLAPSE) {
                // Added without addField: its fixed row height would stop the wrapper from growing.
                panel.addField(controls);
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
                panel.body.add(transition.peer());
                panel.addField(new JLabel("This line follows the collapsing content"));
            } else {
                JPanel row = componentRow(controls, transition.peer());
                // Reserve the space so the page does not jump when the wrapper hides.
                row.setPreferredSize(row.getPreferredSize());
                panel.addField(row);
            }
        }
        return panel;
    }

    private static JComponent crudDemo(UI ui) {
        DemoNoteSource source = new DemoNoteSource();
        source.seed("1", "Welcome", "created with Crud", "draft");
        source.seed("2", "Release notes", "v1.0", "published");

        SwingCrud<DemoNote> crud = ui.<DemoNote>crud()
                .dataSource(source)
                .dataSourceCache(new InMemoryCrudDataSourceCache())
                .rootPath("/notes")
                .initialPageSize(10)
                .defaultValues(() -> new DemoNote(null, "New note", "", "draft"))
                .pageTitles(CrudPage.CREATE, "New Note")
                .pageTitles(CrudPage.EDIT, id -> "Note " + id + " - Edit")
                .pageTitles(CrudPage.SHOW, id -> "Note " + id)
                .columns(List.of(
                        Column.<DemoNote, String>of("ID", String.class, note -> note.id).width(80),
                        Column.<DemoNote, String>of("Title", String.class, note -> note.title).width(220),
                        Column.<DemoNote, String>of("Status", String.class, note -> note.status).width(100)))
                .fields(List.of(
                        CrudField.<DemoNote>text("Title", note -> note.title,
                                (note, value) -> note.title = value).required(),
                        CrudField.<DemoNote>of("Body", fieldUi -> {
                            SwingTextField body = fieldUi.textfield().label("Body").fullWidth(true).multiline(true);
                            return new CrudField.Editor(body.peer(), body::text, body::text);
                        }, note -> note.body, (note, value) -> note.body = value),
                        CrudField.<DemoNote>drop("Status", List.of("draft", "published"),
                                note -> note.status, (note, value) -> note.status = value).required(),
                        CrudField.<DemoNote>toggle("Pinned", note -> note.pinned,
                                (note, value) -> note.pinned = value)))
                .idOf(note -> note.id)
                .dataGrid(grid -> grid.csvOptions(new ExportOptions<DemoNote>().utf8WithBom(true)))
                .build();
        return crud.peer();
    }

    private static JPanel dataGridDemo(UI ui, SwingApp app, String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        SwingDataGrid<MangaRow> table = ui.dataGrid();
        table.addColumn(Column.of("ID", String.class, MangaRow::id).width(80))
                .addColumn(Column.of("Title", String.class, MangaRow::title).width(260))
                .addColumn(Column.of("Status", String.class, MangaRow::status).width(120))
                .addColumn(Column.of("Year", Short.class, MangaRow::year).width(80))
                .addColumn(Column.of("Author", String.class, MangaRow::author).width(160));

        table.rows(samples());
        table.pageSize(5);
        table.checkboxSelection(true);
        table.setCrudEnabled(true);
        table.setCreateHandler(() -> showForm(ui, app, title, null));
        table.setEditHandler(row -> showForm(ui, app, title, row));
        table.exportFileName("manga");
        table.csvOptions(new ExportOptions<MangaRow>().utf8WithBom(true));

        JLabel status = new JLabel("Select a row");
        table.onRowSelectionModelChange(rows -> status.setText(rows.isEmpty() ? "Select a row"
                : "Selected: " + String.join(", ", rows.stream().map(MangaRow::title).toList())));
        table.onRowDoubleClick(row -> status.setText("Double-clicked: " + row.title()));

        panel.add(table.peer(), BorderLayout.CENTER);
        panel.add(status, BorderLayout.SOUTH);
        return panel;
    }

    private static Optional<MangaRow> showForm(UI ui, SwingApp app, String title, MangaRow existing) {
        SwingTextField titleBox = ui.textfield(existing == null ? "" : existing.title())
                .label("Title");
        SwingTextField authorBox = ui.textfield(existing == null ? "" : existing.author())
                .label("Author");
        SwingTextField yearBox = ui.textfield(existing == null || existing.year() == null
                ? "" : String.valueOf(existing.year())).label("Year");
        SwingSelect statusBox = ui.select("ongoing", "completed", "hiatus")
                .placeholder("Status")
                .value(existing == null ? "ongoing" : existing.status().toLowerCase(Locale.ROOT));

        return ui.<MangaRow>form(app.frame(), title)
                .addText(titleBox)
                .addText(authorBox)
                .addDrop("Status", statusBox)
                .addText(yearBox)
                .validate(() -> {
                    if (titleBox.text().isBlank()) {
                        return "Title is required.";
                    }
                    if (!yearBox.text().isBlank() && parseYear(yearBox.text()) == null) {
                        return "Year must be a number.";
                    }
                    return null;
                })
                .result(() -> {
                    Short year = yearBox.text().isBlank() ? null : parseYear(yearBox.text());
                    String status = statusBox.selected() == null ? "ongoing" : statusBox.selected();
                    String id = existing == null ? UUID.randomUUID().toString() : existing.id();
                    return Optional.of(new MangaRow(id, titleBox.text().trim(), status,
                            year, authorBox.text().trim()));
                })
                .show();
    }

    private static Short parseYear(String text) {
        try {
            return Short.valueOf(text.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static List<MangaRow> samples() {
        String[] titles = {"One Piece", "Berserk", "Vinland Saga", "Monster", "Pluto",
                "20th Century Boys", "Fullmetal Alchemist", "Naruto", "Bleach", "Dorohedoro",
                "Chainsaw Man", "Oyasumi Punpun", "Solanin", "Goodnight Punpun", "Akira",
                "Nausicaa", "Blame!", "Knights of Sidonia", "Vagabond", "Slam Dunk",
                "Real", "Kingdom", "Historie", "Hikaru no Go", "Death Note"};
        String[] statuses = {"ongoing", "completed", "hiatus"};
        List<MangaRow> rows = new ArrayList<>();
        for (int i = 0; i < titles.length; i++) {
            rows.add(new MangaRow(
                    String.valueOf(i + 1),
                    titles[i],
                    statuses[i % statuses.length],
                    (short) (1990 + (i % 35)),
                    "Author " + (i + 1)));
        }
        return rows;
    }

    public record MangaRow(String id, String title, String status, Short year, String author) {
    }

    private static final class DemoNote {
        private String id;
        private String title;
        private String body;
        private String status;
        private boolean pinned;

        private DemoNote(String id, String title, String body, String status) {
            this.id = id;
            this.title = title;
            this.body = body;
            this.status = status;
        }

        private DemoNote copy() {
            DemoNote copy = new DemoNote(id, title, body, status);
            copy.pinned = pinned;
            return copy;
        }
    }

    private static final class DemoNoteSource implements CrudDataSource<DemoNote> {
        private final List<DemoNote> notes = new ArrayList<>();
        private int sequence;

        private void seed(String id, String title, String body, String status) {
            notes.add(new DemoNote(id, title, body, status));
            sequence = Math.max(sequence, Integer.parseInt(id));
        }

        @Override
        public List<DemoNote> list() {
            return notes.stream().map(DemoNote::copy).toList();
        }

        @Override
        public DemoNote getOne(Object id) {
            return notes.stream()
                    .filter(note -> note.id.equals(String.valueOf(id)))
                    .findFirst()
                    .map(DemoNote::copy)
                    .orElse(null);
        }

        @Override
        public DemoNote create(DemoNote values) {
            DemoNote created = values.copy();
            created.id = String.valueOf(++sequence);
            notes.add(created);
            return created.copy();
        }

        @Override
        public DemoNote update(Object id, DemoNote values) {
            DemoNote existing = notes.stream()
                    .filter(note -> note.id.equals(String.valueOf(id)))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Note not found"));
            existing.title = values.title;
            existing.body = values.body;
            existing.status = values.status;
            return existing.copy();
        }

        @Override
        public void delete(Object id) {
            notes.removeIf(note -> note.id.equals(String.valueOf(id)));
        }
    }
}
