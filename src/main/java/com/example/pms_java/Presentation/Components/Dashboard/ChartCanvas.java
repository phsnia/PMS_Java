package com.example.pms_java.Presentation.Components.Dashboard;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.accessibility.AccessibleContext;
import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * @brief Small Java2D chart surface embedded in a dashboard card.
 * It paints a line or bar chart from an immutable `ChartData` snapshot and intentionally owns
 * no interaction, animation, or data loading.
 */
final class ChartCanvas extends JComponent {
    private static final int TICKS = 4;
    private static final Color[] SERIES_COLORS = {
            new Color(16, 185, 129),
            new Color(245, 158, 11),
            new Color(139, 92, 246),
            new Color(236, 72, 153)
    };

    private final ChartData data;
    private AccessibleChart accessibleContext;

    ChartCanvas(ChartData data) {
        this.data = Objects.requireNonNull(data, "data");
        setOpaque(true);
        setBackground(Theme.surface());
        setPreferredSize(new Dimension(340, 180));
    }

    ChartData data() {
        return data;
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleChart();
        }
        return accessibleContext;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            paintChart(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintChart(Graphics2D g2) {
        int width = getWidth();
        int height = getHeight();
        if (width < 100 || height < 80) {
            return;
        }

        Font axisFont = Theme.FONT.deriveFont(11f);
        g2.setFont(axisFont);
        FontMetrics metrics = g2.getFontMetrics();

        List<ChartSeries> series = data.series();
        if (series.isEmpty() || series.stream().allMatch(s -> s.values().isEmpty())) {
            paintNoData(g2, width, height);
            return;
        }

        Bounds bounds = bounds(series, data.kind());
        int legendHeight = series.size() > 1 ? metrics.getHeight() + 6 : 0;
        int left = 8 + maxValueLabelWidth(metrics, bounds);
        int right = 8;
        int top = 8 + legendHeight;
        int bottom = metrics.getHeight() + 10;
        int plotWidth = width - left - right;
        int plotHeight = height - top - bottom;
        if (plotWidth < 30 || plotHeight < 30) {
            return;
        }

        paintLegend(g2, metrics, series, left, 2, width);
        paintGrid(g2, metrics, bounds, left, top, plotWidth, plotHeight);
        paintLabels(g2, metrics, data.labels(), left, plotWidth);
        if (data.kind() == ChartKind.LINE) {
            paintLines(g2, series, bounds, left, top, plotWidth, plotHeight);
        } else {
            paintBars(g2, series, bounds, left, top, plotWidth, plotHeight);
        }
    }

    private void paintGrid(Graphics2D g2, FontMetrics metrics, Bounds bounds,
            int plotX, int plotY, int plotWidth, int plotHeight) {
        for (int i = 0; i <= TICKS; i++) {
            double value = bounds.min() + (bounds.max() - bounds.min()) * i / TICKS;
            int y = valueY(value, bounds, plotY, plotHeight);

            g2.setColor(Theme.border());
            g2.drawLine(plotX, y, plotX + plotWidth, y);

            String text = formatValue(value);
            g2.setColor(Theme.mutedText());
            g2.drawString(text, plotX - 6 - metrics.stringWidth(text),
                    y + (metrics.getAscent() - metrics.getDescent()) / 2);
        }
    }

    private void paintLabels(Graphics2D g2, FontMetrics metrics,
            List<String> labels, int plotX, int plotWidth) {
        if (labels.isEmpty()) {
            return;
        }
        double slot = plotWidth / (double) labels.size();
        int maxLabelWidth = 0;
        for (String label : labels) {
            maxLabelWidth = Math.max(maxLabelWidth, metrics.stringWidth(label));
        }
        int step = 1;
        if (slot > 1 && maxLabelWidth > 0) {
            step = Math.max(1, (int) Math.ceil((maxLabelWidth + 8) / slot));
        }

        int baseline = getHeight() - 4;
        for (int i = 0; i < labels.size(); i += step) {
            String label = labels.get(i);
            int textWidth = metrics.stringWidth(label);
            int center = plotX + (int) Math.round(slot * (i + 0.5));
            int x = Math.max(0, Math.min(getWidth() - textWidth, center - textWidth / 2));
            g2.setColor(Theme.mutedText());
            g2.drawString(label, x, baseline);
        }
    }

    private void paintLegend(Graphics2D g2, FontMetrics metrics,
            List<ChartSeries> series, int startX, int top, int maxWidth) {
        if (series.size() <= 1) {
            return;
        }
        int x = startX;
        int swatchY = top + Math.max(0, (metrics.getHeight() - 8) / 2);
        for (int i = 0; i < series.size(); i++) {
            String name = series.get(i).name();
            int itemWidth = 12 + metrics.stringWidth(name);
            if (x + itemWidth > maxWidth) {
                return;
            }
            g2.setColor(color(i));
            g2.fillRoundRect(x, swatchY, 8, 8, 2, 2);
            g2.setColor(Theme.mutedText());
            g2.drawString(name, x + 12, top + metrics.getAscent());
            x += itemWidth + 12;
        }
    }

    private void paintLines(Graphics2D g2, List<ChartSeries> series, Bounds bounds,
            int plotX, int plotY, int plotWidth, int plotHeight) {
        int count = series.get(0).values().size();
        if (count == 0) {
            return;
        }
        double slot = plotWidth / (double) count;
        int baselineY = plotY + plotHeight;

        for (int s = 0; s < series.size(); s++) {
            ChartSeries values = series.get(s);
            Color color = color(s);
            int[] xs = new int[count];
            int[] ys = new int[count];
            for (int i = 0; i < count; i++) {
                xs[i] = plotX + (int) Math.round(slot * (i + 0.5));
                ys[i] = valueY(values.values().get(i), bounds, plotY, plotHeight);
            }

            if (series.size() == 1 && count > 1) {
                Path2D area = new Path2D.Double();
                area.moveTo(xs[0], baselineY);
                for (int i = 0; i < count; i++) {
                    area.lineTo(xs[i], ys[i]);
                }
                area.lineTo(xs[count - 1], baselineY);
                area.closePath();
                g2.setColor(alpha(color, 34));
                g2.fill(area);
            }

            Path2D path = new Path2D.Double();
            path.moveTo(xs[0], ys[0]);
            for (int i = 1; i < count; i++) {
                path.lineTo(xs[i], ys[i]);
            }
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND));
            g2.draw(path);

            if (count <= 30) {
                for (int i = 0; i < count; i++) {
                    g2.fill(new Ellipse2D.Double(xs[i] - 2.5, ys[i] - 2.5, 5, 5));
                }
            }
        }
    }

    private void paintBars(Graphics2D g2, List<ChartSeries> series, Bounds bounds,
            int plotX, int plotY, int plotWidth, int plotHeight) {
        int count = series.get(0).values().size();
        if (count == 0) {
            return;
        }
        double slot = plotWidth / (double) count;
        int zeroY = valueY(0, bounds, plotY, plotHeight);
        double groupWidth = slot * 0.66;
        double barWidth = groupWidth / series.size();

        for (int i = 0; i < count; i++) {
            for (int s = 0; s < series.size(); s++) {
                double value = series.get(s).values().get(i);
                int x = plotX + (int) Math.round(slot * i + (slot - groupWidth) / 2
                        + s * barWidth);
                int y = valueY(value, bounds, plotY, plotHeight);
                int top = Math.min(y, zeroY);
                int height = Math.max(1, Math.abs(y - zeroY));
                g2.setColor(color(s));
                int width = Math.max(1, (int) Math.round(barWidth) - 1);
                if (width < 2) {
                    g2.fillRect(x, top, width, height);
                } else {
                    g2.fillRoundRect(x, top, width, height, 4, 4);
                }
            }
        }
    }

    private void paintNoData(Graphics2D g2, int width, int height) {
        Font font = Theme.FONT.deriveFont(12f);
        g2.setFont(font);
        FontMetrics metrics = g2.getFontMetrics();
        String text = "No data";
        g2.setColor(Theme.mutedText());
        g2.drawString(text, (width - metrics.stringWidth(text)) / 2,
                (height - metrics.getHeight()) / 2 + metrics.getAscent());
    }

    private static int valueY(double value, Bounds bounds, int plotY, int plotHeight) {
        double ratio = (value - bounds.min()) / (bounds.max() - bounds.min());
        return plotY + (int) Math.round((1 - ratio) * plotHeight);
    }

    private static int maxValueLabelWidth(FontMetrics metrics, Bounds bounds) {
        int width = 0;
        for (int i = 0; i <= TICKS; i++) {
            double value = bounds.min() + (bounds.max() - bounds.min()) * i / TICKS;
            width = Math.max(width, metrics.stringWidth(formatValue(value)));
        }
        return width;
    }

    private static Bounds bounds(List<ChartSeries> series, ChartKind kind) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;
        for (ChartSeries values : series) {
            for (double value : values.values()) {
                min = Math.min(min, value);
                max = Math.max(max, value);
            }
        }
        if (!Double.isFinite(min) || !Double.isFinite(max)) {
            return new Bounds(0, 1);
        }

        if (kind == ChartKind.BAR) {
            min = Math.min(0, min);
            max = Math.max(0, max);
        }
        if (min == max) {
            if (kind == ChartKind.BAR) {
                max = max == 0 ? 1 : max * 1.1;
            } else {
                double pad = Math.abs(min) > 0 ? Math.abs(min) * 0.1 : 1;
                min -= pad;
                max += pad;
            }
        } else {
            double pad = (max - min) * 0.08;
            if (kind == ChartKind.LINE) {
                min -= pad;
                max += pad;
            } else {
                if (max > 0) {
                    max += pad;
                }
                if (min < 0) {
                    min -= pad;
                }
            }
        }
        if (max <= min) {
            max = min + 1;
        }
        return new Bounds(min, max);
    }

    private static String formatValue(double value) {
        if (Math.abs(value) >= 1_000_000) {
            return String.format(Locale.ROOT, "%.1fM", value / 1_000_000);
        }
        if (Math.abs(value) >= 1_000) {
            return String.format(Locale.ROOT, "%.1fk", value / 1_000);
        }
        if (Math.abs(value - Math.rint(value)) < 0.0001) {
            return Long.toString((long) Math.rint(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static Color color(int index) {
        int slot = index % (SERIES_COLORS.length + 1);
        return slot == 0 ? Theme.accent() : SERIES_COLORS[slot - 1];
    }

    private static Color alpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private static String description(ChartData data) {
        String kind = data.kind() == ChartKind.LINE ? "Line chart" : "Bar chart";
        return kind + " with " + data.labels().size() + " data point(s)";
    }

    protected class AccessibleChart extends AccessibleJComponent {
        @Override
        public String getAccessibleName() {
            return data.title();
        }

        @Override
        public String getAccessibleDescription() {
            return description(data);
        }
    }

    private record Bounds(double min, double max) {
    }
}
