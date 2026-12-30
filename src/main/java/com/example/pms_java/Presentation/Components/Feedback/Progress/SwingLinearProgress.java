package com.example.pms_java.Presentation.Components.Feedback.Progress;

import com.example.pms_java.Presentation.Components.Animation.AnimationEasing;
import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.Objects;

/**
 * @brief Default `LinearProgress` implementation.
 */
public class SwingLinearProgress extends SwingProgress<LinearProgress> implements LinearProgress {
    private static final int LENGTH = 200;
    private static final int THICKNESS = 4;
    private static final int LABEL_GAP = 12;
    private static final int DOT_DISTANCE = 10;
    private static final double CYCLE_MILLIS = 2100;

    private LinearProgressVariant variant = LinearProgressVariant.INDETERMINATE;
    private double valueBuffer;

    /**
     * @brief Creates a moving bar.
     */
    public SwingLinearProgress() {
        variantChanged();
    }

    @Override
    public SwingLinearProgress variant(LinearProgressVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        variantChanged();
        return this;
    }

    @Override
    public LinearProgressVariant variant() {
        return variant;
    }

    @Override
    public SwingLinearProgress valueBuffer(double value) {
        requireFinite(value);
        this.valueBuffer = clamp(value);
        canvas.repaint();
        return this;
    }

    @Override
    public double valueBuffer() {
        return valueBuffer;
    }

    @Override
    void boundsChanged() {
        valueBuffer = clamp(valueBuffer);
        super.boundsChanged();
    }

    @Override
    boolean determinate() {
        return variant == LinearProgressVariant.DETERMINATE || variant == LinearProgressVariant.BUFFER;
    }

    @Override
    Dimension naturalSize() {
        return new Dimension(LENGTH, labelled() ? canvas.labelMetrics().getHeight() : THICKNESS);
    }

    @Override
    Dimension largestSize() {
        return new Dimension(Short.MAX_VALUE, naturalSize().height);
    }

    /**
     * The widest of the end labels and the current one, so the bar rarely changes its length.
     */
    private int labelWidth() {
        FontMetrics metrics = canvas.labelMetrics();
        return Math.max(metrics.stringWidth(label(value())),
                Math.max(metrics.stringWidth(label(min())), metrics.stringWidth(label(max()))));
    }

    @Override
    void paintProgress(Graphics2D g2) {
        double length = canvas.getWidth() - (labelled() ? labelWidth() + LABEL_GAP : 0);
        double top = (canvas.getHeight() - THICKNESS) / 2.0;
        if (labelled()) {
            FontMetrics metrics = g2.getFontMetrics();
            String text = label(value());
            g2.setColor(Theme.mutedText());
            g2.drawString(text, canvas.getWidth() - metrics.stringWidth(text),
                    (canvas.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
        }
        g2.setColor(trackColor());
        if (variant == LinearProgressVariant.BUFFER) {
            double buffered = Math.max(shown(), share(valueBuffer));
            fill(g2, top, length, 0, buffered);
            for (double x = buffered * length + DOT_DISTANCE; x + THICKNESS <= length; x += DOT_DISTANCE) {
                g2.fill(new Ellipse2D.Double(x, top, THICKNESS, THICKNESS));
            }
        } else {
            fill(g2, top, length, 0, 1);
        }
        g2.setColor(tone());
        if (determinate()) {
            fill(g2, top, length, 0, shown());
            return;
        }
        double cycle = cycle(CYCLE_MILLIS);
        paintRunner(g2, top, length, cycle, -0.35, 1.35, 1.9);
        paintRunner(g2, top, length, (cycle + 0.45) % 1, -2, 3.07, 1.08);
    }

    /**
     * One of the two bars that cross the track in the first 60% of their cycle.
     */
    private void paintRunner(Graphics2D g2, double top, double length, double cycle,
                             double tailStart, double tailWay, double headWay) {
        double progress = AnimationEasing.EASE_IN_OUT.apply(Math.min(1, cycle / 0.6));
        double tail = tailStart + tailWay * progress;
        double head = headWay * progress;
        if (variant == LinearProgressVariant.QUERY) {
            fill(g2, top, length, 1 - head, 1 - tail);
        } else {
            fill(g2, top, length, tail, head);
        }
    }

    private static void fill(Graphics2D g2, double top, double length, double from, double to) {
        double start = Math.max(0, from);
        double end = Math.min(1, to);
        if (end > start) {
            g2.fill(new Rectangle2D.Double(start * length, top, (end - start) * length, THICKNESS));
        }
    }
}
