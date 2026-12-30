package com.example.pms_java.Presentation.Components.Feedback.Progress;

import com.example.pms_java.Presentation.Components.Animation.AnimationEasing;
import com.example.pms_java.Presentation.Components.Animation.FrameClock;
import com.example.pms_java.Presentation.Components.Animation.ShowingAnimation;
import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;
import java.util.function.DoubleFunction;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.accessibility.AccessibleValue;
import javax.swing.JComponent;

/**
 * @brief Shared value, animation and accessibility code of the Swing progress indicators.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
abstract class SwingProgress<S extends Progress<S>> implements Progress<S> {
    private static final double MOTION_MILLIS = 200;
    static final Font LABEL_FONT = Theme.FONT.deriveFont(12f);

    final Canvas canvas = new Canvas();
    private final ShowingAnimation endless = new ShowingAnimation(canvas, canvas::repaint);
    private final Runnable frame = this::nextFrame;

    private double min = 0;
    private double max = 100;
    private double value = 0;
    private ProgressColor color = ProgressColor.PRIMARY;
    private boolean showLabel;
    private DoubleFunction<String> labelFormat;
    private String accessibleName = "";

    /**
     * Filled share that is painted; it follows the value within {@link #MOTION_MILLIS}.
     */
    private double shown;
    private double motionFrom;
    private long motionStart;

    /**
     * Whether the current variant shows the value.
     */
    abstract boolean determinate();

    abstract Dimension naturalSize();

    abstract Dimension largestSize();

    abstract void paintProgress(Graphics2D g2);

    @SuppressWarnings("unchecked")
    private S self() {
        return (S) this;
    }

    @Override
    public S value(double value) {
        requireFinite(value);
        double before = this.value;
        this.value = clamp(value);
        moveToValue();
        if (determinate()) {
            canvas.getAccessibleContext().firePropertyChange(
                    AccessibleContext.ACCESSIBLE_VALUE_PROPERTY, before, this.value);
        }
        return self();
    }

    @Override
    public double value() {
        return value;
    }

    @Override
    public S bounds(double min, double max) {
        requireFinite(min);
        requireFinite(max);
        if (min >= max) {
            throw new IllegalArgumentException("min must be below max");
        }
        this.min = min;
        this.max = max;
        boundsChanged();
        return self();
    }

    void boundsChanged() {
        value = clamp(value);
        moveToValue();
        canvas.revalidate();
    }

    @Override
    public double min() {
        return min;
    }

    @Override
    public double max() {
        return max;
    }

    @Override
    public S color(ProgressColor color) {
        this.color = Objects.requireNonNull(color, "color");
        canvas.repaint();
        return self();
    }

    @Override
    public S showLabel(boolean show) {
        this.showLabel = show;
        resized();
        return self();
    }

    @Override
    public S labelFormat(DoubleFunction<String> format) {
        this.labelFormat = format;
        resized();
        return self();
    }

    @Override
    public S accessibleName(String name) {
        this.accessibleName = name == null ? "" : name;
        return self();
    }

    @Override
    public JComponent peer() {
        return canvas;
    }

    void variantChanged() {
        endless.enabled(!determinate());
        resized();
    }

    void resized() {
        canvas.revalidate();
        canvas.repaint();
    }

    double clamp(double value) {
        return Math.max(min, Math.min(max, value));
    }

    double share(double value) {
        return (value - min) / (max - min);
    }

    double shown() {
        return shown;
    }

    boolean labelled() {
        return showLabel && determinate();
    }

    String label(double value) {
        String text = labelFormat == null ? Math.round(share(value) * 100) + "%" : labelFormat.apply(value);
        return text == null ? "" : text;
    }

    Color tone() {
        return color.tone();
    }

    Color trackColor() {
        Color tone = tone();
        return new Color(tone.getRed(), tone.getGreen(), tone.getBlue(), 80);
    }

    static double cycle(double millis) {
        return System.nanoTime() / 1e6 % millis / millis;
    }

    static void requireFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be finite");
        }
    }

    // ---- movement to a new value ----

    /**
     * Tests override this, because nothing is showing without a display.
     */
    boolean animated() {
        return canvas.isShowing() && determinate();
    }

    private void moveToValue() {
        if (animated()) {
            motionFrom = shown;
            motionStart = 0;
            FrameClock.start(frame, canvas.getGraphicsConfiguration());
        } else {
            FrameClock.stop(frame);
            shown = share(value);
        }
        canvas.repaint();
    }

    private void nextFrame() {
        long now = System.nanoTime();
        if (motionStart == 0) {
            motionStart = now;
        }
        advance((now - motionStart) / 1e6);
    }

    void advance(double elapsedMillis) {
        shown = motionFrom + (share(value) - motionFrom)
                * AnimationEasing.EASE_OUT.apply(Math.min(1, elapsedMillis / MOTION_MILLIS));
        if (elapsedMillis >= MOTION_MILLIS) {
            FrameClock.stop(frame);
        }
        canvas.repaint();
    }

    final class Canvas extends JComponent {

        FontMetrics labelMetrics() {
            return getFontMetrics(LABEL_FONT);
        }

        @Override
        public Dimension getPreferredSize() {
            return isPreferredSizeSet() ? super.getPreferredSize() : naturalSize();
        }

        @Override
        public Dimension getMinimumSize() {
            return isMinimumSizeSet() ? super.getMinimumSize()
                    : new Dimension(Math.min(40, naturalSize().width), naturalSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return isMaximumSizeSet() ? super.getMaximumSize() : largestSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(LABEL_FONT);
                paintProgress(g2);
            } finally {
                g2.dispose();
            }
        }

        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleProgress();
            }
            return accessibleContext;
        }

        private final class AccessibleProgress extends AccessibleJComponent implements AccessibleValue {
            @Override
            public String getAccessibleName() {
                String own = SwingProgress.this.accessibleName;
                return own.isBlank() ? "Progress" : own;
            }

            @Override
            public String getAccessibleDescription() {
                return determinate() ? label(value) : null;
            }

            @Override
            public AccessibleRole getAccessibleRole() {
                return AccessibleRole.PROGRESS_BAR;
            }

            @Override
            public AccessibleStateSet getAccessibleStateSet() {
                AccessibleStateSet states = super.getAccessibleStateSet();
                if (!determinate()) {
                    states.add(AccessibleState.BUSY);
                }
                return states;
            }

            @Override
            public AccessibleValue getAccessibleValue() {
                return determinate() ? this : null;
            }

            @Override
            public Number getCurrentAccessibleValue() {
                return value;
            }

            @Override
            public boolean setCurrentAccessibleValue(Number value) {
                return false;
            }

            @Override
            public Number getMinimumAccessibleValue() {
                return min;
            }

            @Override
            public Number getMaximumAccessibleValue() {
                return max;
            }
        }
    }
}
