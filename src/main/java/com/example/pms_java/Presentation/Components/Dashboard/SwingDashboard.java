package com.example.pms_java.Presentation.Components.Dashboard;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @brief Default `Dashboard` implementation.
 * The shell, KPI tiles, and card headers use standard Swing components; only the chart surface
 * inside each chart card is painted with Java2D.
 */
public class SwingDashboard implements Dashboard<JScrollPane> {
    private final JScrollPane peer;
    private final JPanel content;
    private final JLabel titleLabel;
    private final JButton refreshButton;
    private final JPanel kpiRow;
    private final JPanel chartGrid;
    private final JLabel emptyLabel;
    private final List<KpiTile> kpiTiles = new ArrayList<>();
    private final List<ChartCard> chartCards = new ArrayList<>();

    private DashboardData data = DashboardData.empty();
    private Runnable refreshHandler;

    /**
     * @brief Creates an empty dashboard titled `Dashboard`, without a Refresh button.
     */
    public SwingDashboard() {
        titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.text());

        refreshButton = new JButton("Refresh");
        refreshButton.setFont(Theme.FONT);
        refreshButton.setVisible(false);
        refreshButton.addActionListener(e -> refresh());

        JPanel header = new JPanel(new BorderLayout(Theme.GAP, 0));
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        kpiRow = new JPanel(new GridLayout(1, 1, Theme.GAP, Theme.GAP));
        kpiRow.setOpaque(false);
        kpiRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        chartGrid = new JPanel(new GridLayout(0, 2, Theme.GAP, Theme.GAP));
        chartGrid.setOpaque(false);
        chartGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        emptyLabel = new JLabel("No dashboard data yet.", SwingConstants.CENTER);
        emptyLabel.setFont(Theme.FONT);
        emptyLabel.setForeground(Theme.mutedText());
        emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(32, 0, 32, 0));

        content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(Theme.background());
        content.setBorder(Theme.padded());
        content.add(header);
        content.add(Box.createVerticalStrut(Theme.GAP));
        content.add(kpiRow);
        content.add(Box.createVerticalStrut(Theme.GAP));
        content.add(chartGrid);
        content.add(emptyLabel);

        peer = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        peer.setBorder(null);
        peer.getViewport().setBackground(Theme.background());
        peer.getVerticalScrollBar().setUnitIncrement(16);
        peer.setPreferredSize(new Dimension(760, 520));

        render();
    }

    @Override
    public SwingDashboard setTitle(String title) {
        Objects.requireNonNull(title, "title");
        String normalized = title.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        titleLabel.setText(normalized);
        updateSectionSizes();
        content.revalidate();
        content.repaint();
        return this;
    }

    @Override
    public SwingDashboard setData(DashboardData data) {
        this.data = Objects.requireNonNull(data, "data");
        render();
        return this;
    }

    @Override
    public SwingDashboard setRefreshHandler(Runnable handler) {
        refreshHandler = handler;
        refreshButton.setVisible(handler != null);
        updateSectionSizes();
        content.revalidate();
        content.repaint();
        return this;
    }

    @Override
    public SwingDashboard refresh() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::refresh);
            return this;
        }
        if (refreshHandler != null) {
            refreshHandler.run();
        }
        return this;
    }

    @Override
    public JScrollPane peer() {
        return peer;
    }

    private void render() {
        kpiRow.removeAll();
        chartGrid.removeAll();
        kpiTiles.clear();
        chartCards.clear();

        boolean empty = data.isEmpty();
        emptyLabel.setVisible(empty);
        kpiRow.setVisible(!data.kpis().isEmpty());
        chartGrid.setVisible(!data.charts().isEmpty());

        if (!data.kpis().isEmpty()) {
            int columns = Math.min(4, data.kpis().size());
            kpiRow.setLayout(new GridLayout(0, columns, Theme.GAP, Theme.GAP));
            for (Kpi kpi : data.kpis()) {
                KpiTile tile = new KpiTile(kpi);
                kpiTiles.add(tile);
                kpiRow.add(tile);
            }
        }

        if (!data.charts().isEmpty()) {
            int columns = Math.min(2, data.charts().size());
            chartGrid.setLayout(new GridLayout(0, columns, Theme.GAP, Theme.GAP));
            for (ChartData chart : data.charts()) {
                ChartCard card = new ChartCard(chart);
                chartCards.add(card);
                chartGrid.add(card);
            }
        }

        updateSectionSizes();
        content.revalidate();
        content.repaint();
        peer.repaint();
    }

    private void updateSectionSizes() {
        Component header = content.getComponent(0);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                header.getPreferredSize().height));
        kpiRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                kpiRow.getPreferredSize().height));
        chartGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                chartGrid.getPreferredSize().height));
        emptyLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE,
                emptyLabel.getPreferredSize().height));
    }

    DashboardData data() {
        return data;
    }

    List<KpiTile> kpiTiles() {
        return List.copyOf(kpiTiles);
    }

    List<ChartCard> chartCards() {
        return List.copyOf(chartCards);
    }

    JLabel titleLabel() {
        return titleLabel;
    }

    JButton refreshButton() {
        return refreshButton;
    }

    JLabel emptyLabel() {
        return emptyLabel;
    }

    static final class KpiTile extends JPanel {
        private final JLabel label;
        private final JLabel value;
        private final JLabel caption;

        private KpiTile(Kpi kpi) {
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBackground(Theme.surface());
            setBorder(Theme.cardBorder());
            setAlignmentX(Component.LEFT_ALIGNMENT);

            label = new JLabel(kpi.label());
            label.setFont(Theme.FONT.deriveFont(12f));
            label.setForeground(Theme.mutedText());
            label.setAlignmentX(Component.LEFT_ALIGNMENT);

            value = new JLabel(kpi.value());
            value.setFont(Theme.TITLE_FONT.deriveFont(26f));
            value.setForeground(Theme.text());
            value.setAlignmentX(Component.LEFT_ALIGNMENT);

            caption = new JLabel(kpi.caption());
            caption.setFont(Theme.FONT.deriveFont(12f));
            caption.setForeground(Theme.mutedText());
            caption.setAlignmentX(Component.LEFT_ALIGNMENT);

            add(label);
            add(Box.createVerticalStrut(6));
            add(value);
            if (!kpi.caption().isEmpty()) {
                add(Box.createVerticalStrut(4));
                add(caption);
            }
            setPreferredSize(new Dimension(180, 104));
        }

        String labelText() {
            return label.getText();
        }

        String valueText() {
            return value.getText();
        }

        String captionText() {
            return caption.getText();
        }
    }

    static final class ChartCard extends JPanel {
        private final JLabel title;
        private final ChartCanvas canvas;

        private ChartCard(ChartData chart) {
            super(new BorderLayout(0, Theme.GAP));
            setBackground(Theme.surface());
            setBorder(Theme.cardBorder());
            setAlignmentX(Component.LEFT_ALIGNMENT);

            title = new JLabel(chart.title());
            title.setFont(Theme.FONT_BOLD);
            title.setForeground(Theme.text());

            canvas = new ChartCanvas(chart);
            add(title, BorderLayout.NORTH);
            add(canvas, BorderLayout.CENTER);
            setPreferredSize(new Dimension(340, 230));
        }

        String titleText() {
            return title.getText();
        }

        ChartCanvas canvas() {
            return canvas;
        }
    }
}
