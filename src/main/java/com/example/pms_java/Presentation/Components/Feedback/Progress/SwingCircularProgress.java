package com.example.pms_java.Presentation.Components.Feedback.Progress;

import com.example.pms_java.Presentation.Components.Animation.AnimationEasing;
import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Arc2D;
import java.util.Objects;

/**
 * @brief Default `CircularProgress` implementation.
 */
public class SwingCircularProgress extends SwingProgress<CircularProgress> implements CircularProgress {
    private static final double CYCLE_MILLIS = 1400;

    private CircularProgressVariant variant = CircularProgressVariant.INDETERMINATE;
    private int size = 40;
    private double thickness = 3.6;
    private boolean showTrack;

    /**
     * @brief Creates a turning circle.
     */
    public SwingCircularProgress() {
        variantChanged();
    }

    @Override
    public SwingCircularProgress variant(CircularProgressVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        variantChanged();
        return this;
    }

    @Override
    public CircularProgressVariant variant() {
        return variant;
    }

    @Override
    public SwingCircularProgress size(int size) {
        requirePositive(size);
        this.size = size;
        resized();
        return this;
    }

    @Override
    public SwingCircularProgress thickness(double thickness) {
        requirePositive(thickness);
        this.thickness = thickness;
        resized();
        return this;
    }

    @Override
    public SwingCircularProgress showTrack(boolean show) {
        this.showTrack = show;
        canvas.repaint();
        return this;
    }

    private static void requirePositive(double value) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException("size and thickness must be positive");
        }
    }

    @Override
    boolean determinate() {
        return variant == CircularProgressVariant.DETERMINATE;
    }

    @Override
    Dimension naturalSize() {
        return new Dimension(size, size);
    }

    @Override
    Dimension largestSize() {
        return naturalSize();
    }

    @Override
    void paintProgress(Graphics2D g2) {
        double line = Math.min(thickness, size / 2.0);
        double x = (canvas.getWidth() - size + line) / 2;
        double y = (canvas.getHeight() - size + line) / 2;
        double diameter = size - line;
        g2.setStroke(new BasicStroke((float) line, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER));
        if (showTrack) {
            g2.setColor(trackColor());
            g2.draw(new Arc2D.Double(x, y, diameter, diameter, 0, 360, Arc2D.OPEN));
        }
        g2.setColor(tone());
        double turn = determinate() ? 0 : cycle(CYCLE_MILLIS);
        double start = determinate() ? 0 : turn + tail(turn);
        double length = determinate() ? shown() : head(turn) - tail(turn);
        // Swing measures angles counterclockwise from three o'clock.
        g2.draw(new Arc2D.Double(x, y, diameter, diameter, 90 - start * 360, -length * 360, Arc2D.OPEN));
        if (labelled()) {
            String text = label(value());
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(Theme.text());
            g2.drawString(text, (float) ((canvas.getWidth() - metrics.stringWidth(text)) / 2.0),
                    (float) ((canvas.getHeight() - metrics.getHeight()) / 2.0 + metrics.getAscent()));
        }
    }

    /**
     * End of the arc in turns: it runs ahead in the first half and waits for the tail in the second.
     */
    private static double head(double cycle) {
        return cycle < 0.5 ? 0.01 + 0.9 * ease(cycle * 2) : 0.91 + 0.1 * ease(cycle * 2 - 1);
    }

    private static double tail(double cycle) {
        return cycle < 0.5 ? 0.12 * ease(cycle * 2) : 0.12 + 0.88 * ease(cycle * 2 - 1);
    }

    private static double ease(double progress) {
        return AnimationEasing.EASE_IN_OUT.apply(progress);
    }
}
