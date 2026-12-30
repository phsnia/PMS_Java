package com.example.pms_java.Presentation.Components.Feedback.Skeleton;

import com.example.pms_java.Presentation.Components.Animation.AnimationEasing;
import com.example.pms_java.Presentation.Components.Animation.ShowingAnimation;
import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Objects;
import javax.swing.JComponent;

/**
 * @brief Default `Skeleton` implementation: a custom-painted component.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingSkeleton implements Skeleton<JComponent> {
    private static final int DEFAULT_WIDTH = 120;
    private static final long CYCLE_NANOS = 2_000_000_000L;

    private final Shimmer shimmer = new Shimmer();
    private final ShowingAnimation motion = new ShowingAnimation(shimmer, this::nextFrame);
    private SkeletonVariant variant;
    private SkeletonAnimation animation = SkeletonAnimation.PULSE;
    private int width = -1;
    private int height = -1;
    private JComponent model;
    private Color painted;

    /**
     * @brief Creates a pulsing line of text.
     */
    public SwingSkeleton() {
        this(SkeletonVariant.TEXT);
    }

    /**
     * @brief Creates a pulsing skeleton.
     * @raise NullPointerException when `variant` is `null`
     */
    public SwingSkeleton(SkeletonVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        shimmer.setFont(Theme.FONT);
        motion.enabled(true);
    }

    @Override
    public SwingSkeleton variant(SkeletonVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        shimmer.repaint();
        return this;
    }

    @Override
    public SkeletonVariant variant() {
        return variant;
    }

    @Override
    public SwingSkeleton animation(SkeletonAnimation animation) {
        this.animation = Objects.requireNonNull(animation, "animation");
        motion.enabled(animation != SkeletonAnimation.NONE);
        shimmer.repaint();
        return this;
    }

    @Override
    public SkeletonAnimation animation() {
        return animation;
    }

    @Override
    public SwingSkeleton width(int width) {
        this.width = requireSize(width);
        shimmer.revalidate();
        return this;
    }

    @Override
    public SwingSkeleton height(int height) {
        this.height = requireSize(height);
        shimmer.revalidate();
        return this;
    }

    @Override
    public SwingSkeleton sizeOf(JComponent component) {
        this.model = component;
        shimmer.revalidate();
        return this;
    }

    @Override
    public SwingSkeleton font(Font font) {
        shimmer.setFont(Objects.requireNonNull(font, "font"));
        return this;
    }

    @Override
    public JComponent peer() {
        return shimmer;
    }

    private static int requireSize(int size) {
        if (size < 0) {
            throw new IllegalArgumentException("size cannot be negative");
        }
        return size;
    }

    private void nextFrame() {
        // The pulse has few distinct shades, so most frames need no repaint.
        if (animation == SkeletonAnimation.WAVE || !color(phase()).equals(painted)) {
            shimmer.repaint();
        }
    }

    /**
     * Position in the cycle from 0 to 1; read from the clock, so all skeletons are in step.
     */
    private static double phase() {
        return (System.nanoTime() % CYCLE_NANOS + CYCLE_NANOS) % CYCLE_NANOS / (double) CYCLE_NANOS;
    }

    Color color(double phase) {
        double strength = 1;
        if (animation == SkeletonAnimation.PULSE) {
            double away = AnimationEasing.EASE_IN_OUT.apply(phase < 0.5 ? phase * 2 : 2 - phase * 2);
            strength = 1 - 0.6 * away;
        }
        return Theme.mix(Theme.surface(), Theme.text(), 0.14 * strength);
    }

    private final class Shimmer extends JComponent {

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            Dimension size = model != null ? model.getPreferredSize()
                    : new Dimension(DEFAULT_WIDTH, getFontMetrics(getFont()).getHeight());
            return new Dimension(width >= 0 ? width : size.width, height >= 0 ? height : size.height);
        }

        @Override
        public Dimension getMinimumSize() {
            return isMinimumSizeSet() ? super.getMinimumSize()
                    : new Dimension(fixedWidth() ? getPreferredSize().width : 0, getPreferredSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return isMaximumSizeSet() ? super.getMaximumSize()
                    : new Dimension(fixedWidth() ? getPreferredSize().width : Short.MAX_VALUE,
                            getPreferredSize().height);
        }

        private boolean fixedWidth() {
            return width >= 0 || model != null;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                double phase = phase();
                painted = color(phase);
                Shape shape = shape();
                g2.setColor(painted);
                g2.fill(shape);
                if (animation == SkeletonAnimation.WAVE && getWidth() > 0) {
                    paintWave(g2, shape, phase);
                }
            } finally {
                g2.dispose();
            }
        }

        private Shape shape() {
            int w = getWidth();
            int h = getHeight();
            return switch (variant) {
                // A line of text is lower than its line height.
                case TEXT -> new RoundRectangle2D.Double(0, h * 0.2, w, h * 0.6, 6, 6);
                case CIRCULAR -> {
                    int diameter = Math.min(w, h);
                    yield new Ellipse2D.Double((w - diameter) / 2.0, (h - diameter) / 2.0, diameter, diameter);
                }
                case RECTANGULAR -> new Rectangle2D.Double(0, 0, w, h);
                case ROUNDED -> new RoundRectangle2D.Double(0, 0, w, h, 8, 8);
            };
        }

        private void paintWave(Graphics2D g2, Shape shape, double phase) {
            float half = getWidth() / 2f;
            float center = (float) (-half + phase * getWidth() * 2);
            Color light = Theme.mix(painted, Theme.surface(), 0.7);
            g2.clip(new Rectangle2D.Float(center - half, 0, half * 2, getHeight()));
            g2.setPaint(new GradientPaint(center - half, 0, painted, center, 0, light, true));
            g2.fill(shape);
        }
    }
}
