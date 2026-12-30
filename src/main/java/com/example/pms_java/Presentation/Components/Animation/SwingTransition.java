package com.example.pms_java.Presentation.Components.Animation;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.VolatileImage;
import java.util.Objects;

/**
 * @brief Default `Transition` implementation: a transparent wrapper panel around one component.
 * It transforms the painting of its child, or its own height for `COLLAPSE`.
 * @note Heavyweight (AWT-native) children cannot be faded or transformed.
 * @note `COLLAPSE` needs a parent layout that honours preferred heights, such as `BoxLayout`.
 */
public class SwingTransition implements Transition {
    private final TransitionType type;
    private final JComponent target;
    private final TransitionPanel panel;
    private final Runnable frame = this::nextFrame;

    private int duration = 225;
    private int delay;
    private AnimationEasing easing = AnimationEasing.EASE_IN_OUT;
    private TransitionDirection direction = TransitionDirection.DOWN;
    private Runnable startHandler;
    private Runnable endHandler;

    /**
     * Eased progress of the current frame: 0 is hidden, 1 is fully shown.
     */
    private double progress;
    private boolean started;
    /**
     * Time of the first frame, or `0` before it.
     */
    private long startNanos;
    private Tween tween = new Tween(0, 0, 0, 0, easing, direction);

    /**
     * @brief Wraps a component in a hidden transition.
     * @param type effect to play
     * @param target component to wrap; it is moved into the wrapper
     * @raise NullPointerException when an argument is `null`
     */
    public SwingTransition(TransitionType type, JComponent target) {
        this.type = Objects.requireNonNull(type, "type");
        this.target = Objects.requireNonNull(target, "target");
        this.panel = new TransitionPanel();
    }

    @Override
    public JComponent peer() {
        return panel;
    }

    @Override
    public SwingTransition duration(int duration) {
        if (duration < 0) {
            throw new IllegalArgumentException("duration cannot be negative");
        }
        this.duration = duration;
        return this;
    }

    @Override
    public int duration() {
        return duration;
    }

    @Override
    public SwingTransition delay(int delay) {
        if (delay < 0) {
            throw new IllegalArgumentException("delay cannot be negative");
        }
        this.delay = delay;
        return this;
    }

    @Override
    public int delay() {
        return delay;
    }

    @Override
    public SwingTransition easing(AnimationEasing easing) {
        this.easing = Objects.requireNonNull(easing, "easing");
        return this;
    }

    @Override
    public AnimationEasing easing() {
        return easing;
    }

    @Override
    public SwingTransition direction(TransitionDirection direction) {
        this.direction = Objects.requireNonNull(direction, "direction");
        return this;
    }

    @Override
    public TransitionDirection direction() {
        return direction;
    }

    @Override
    public SwingTransition onStart(Runnable handler) {
        this.startHandler = handler;
        return this;
    }

    @Override
    public SwingTransition onEnd(Runnable handler) {
        this.endHandler = handler;
        return this;
    }

    @Override
    public SwingTransition show() {
        animateTo(1);
        return this;
    }

    @Override
    public SwingTransition hide() {
        animateTo(0);
        return this;
    }

    @Override
    public void cancel() {
        stop();
    }

    @Override
    public boolean isAnimating() {
        return FrameClock.isRunning(frame);
    }

    @Override
    public boolean isShown() {
        return tween.goal() == 1 || isAnimating();
    }

    TransitionType type() {
        return type;
    }

    double progress() {
        return progress;
    }

    private void animateTo(double goal) {
        boolean settled = progress == goal && panel.isVisible() == (goal == 1);
        if (tween.goal() == goal && (isAnimating() || settled)) {
            return;
        }
        // Options are captured here, so changing them mid-flight cannot make a frame jump.
        tween = new Tween(progress, goal, duration * Math.abs(goal - progress), delay,
                easing, direction);
        started = false;
        startNanos = 0;
        panel.setVisible(true);
        FrameClock.start(frame, panel.getGraphicsConfiguration());
        advance(0);
    }

    /**
     * Time starts at the first frame, so the layout and first paint of the target are not skipped over.
     */
    private void nextFrame() {
        long now = System.nanoTime();
        if (startNanos == 0) {
            startNanos = now;
        }
        advance((now - startNanos) / 1e6);
    }

    private void stop() {
        FrameClock.stop(frame);
        panel.releaseLayer();
    }

    /**
     * Renders the frame at {@code elapsedMillis} since show/hide was called, delay included.
     */
    void advance(double elapsedMillis) {
        Tween current = tween;
        if (!isAnimating() || elapsedMillis < current.delay()) {
            return;
        }
        if (!started) {
            started = true;
            run(startHandler);
            if (tween != current || !isAnimating()) {
                return; // the handler reversed or cancelled this tween
            }
        }
        double active = elapsedMillis - current.delay();
        boolean done = active >= current.millis();
        progress = done ? current.goal()
                : current.from() + (current.goal() - current.from())
                        * current.easing().apply(active / current.millis());
        if (type == TransitionType.COLLAPSE) {
            panel.revalidate();
            Container parent = panel.getParent();
            if (parent != null) {
                parent.revalidate();
            }
        }
        panel.repaint();
        if (done) {
            stop();
            panel.setVisible(current.goal() == 1);
            run(endHandler);
        }
    }

    /**
     * How the current frame paints the target; offsets are in pixels.
     */
    VisualState visualState() {
        double hidden = 1 - progress;
        return switch (type) {
            case FADE -> new VisualState(progress, 1, 0, 0);
            case GROW -> new VisualState(progress, 0.75 + 0.25 * progress, 0, 0);
            case ZOOM -> new VisualState(1, progress, 0, 0);
            case SLIDE -> switch (tween.direction()) {
                case UP -> new VisualState(1, 1, 0, -hidden * panel.getHeight());
                case DOWN -> new VisualState(1, 1, 0, hidden * panel.getHeight());
                case LEFT -> new VisualState(1, 1, -hidden * panel.getWidth(), 0);
                case RIGHT -> new VisualState(1, 1, hidden * panel.getWidth(), 0);
            };
            case COLLAPSE -> new VisualState(1, 1, 0, 0);
        };
    }

    private static void run(Runnable handler) {
        if (handler != null) {
            handler.run();
        }
    }

    record VisualState(double alpha, double scale, double offsetX, double offsetY) {
    }

    private record Tween(double from, double goal, double millis, int delay,
                         AnimationEasing easing, TransitionDirection direction) {
    }

    private final class TransitionPanel extends JPanel {
        private VolatileImage layer;

        private TransitionPanel() {
            super(null);
            setOpaque(false);
            setVisible(false);
            add(target);
        }

        private boolean collapsing() {
            return type == TransitionType.COLLAPSE && isVisible() && progress < 1;
        }

        private boolean transformed() {
            return type != TransitionType.COLLAPSE && progress < 1;
        }

        private int collapsedHeight() {
            return (int) Math.round(target.getPreferredSize().height * progress);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = target.getPreferredSize();
            return collapsing() ? new Dimension(size.width, collapsedHeight()) : size;
        }

        // Min and max are capped too, otherwise BoxLayout would stretch the collapsing row.
        @Override
        public Dimension getMinimumSize() {
            Dimension size = target.getMinimumSize();
            return collapsing()
                    ? new Dimension(size.width, Math.min(size.height, collapsedHeight())) : size;
        }

        @Override
        public Dimension getMaximumSize() {
            Dimension size = target.getMaximumSize();
            return collapsing()
                    ? new Dimension(size.width, Math.min(size.height, collapsedHeight())) : size;
        }

        @Override
        public void doLayout() {
            int height = collapsing()
                    ? Math.max(getHeight(), target.getPreferredSize().height) : getHeight();
            target.setBounds(0, 0, getWidth(), height);
        }

        @Override
        protected void paintChildren(Graphics g) {
            if (!transformed()) {
                super.paintChildren(g);
                return;
            }
            VisualState state = visualState();
            if (state.alpha() <= 0 || state.scale() <= 0) {
                return; // nothing visible, and a zero scale is not invertible
            }
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.clipRect(0, 0, getWidth(), getHeight());
                if (state.alpha() < 1) {
                    g2.setComposite(AlphaComposite.SrcOver.derive((float) state.alpha()));
                }
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.translate(state.offsetX() + getWidth() / 2.0, state.offsetY() + getHeight() / 2.0);
                g2.scale(state.scale(), state.scale());
                g2.translate(-getWidth() / 2.0, -getHeight() / 2.0);
                g2.drawImage(paintLayer(g2.getDeviceConfiguration()), 0, 0, null);
            } finally {
                g2.dispose();
            }
        }

        /**
         * Paints the target unscaled into an off-screen image, like a CSS compositor layer. The
         * effect then moves one image instead of redrawing every glyph, overlapping children fade
         * as one, and native widgets are never asked to paint at a tiny scale.
         */
        private VolatileImage paintLayer(GraphicsConfiguration screen) {
            if (layer == null || layer.getWidth() != getWidth() || layer.getHeight() != getHeight()
                    || layer.validate(screen) == VolatileImage.IMAGE_INCOMPATIBLE) {
                releaseLayer();
                layer = screen.createCompatibleVolatileImage(getWidth(), getHeight(),
                        target.isOpaque() ? Transparency.OPAQUE : Transparency.TRANSLUCENT);
                layer.validate(screen);
            }
            Graphics2D g2 = layer.createGraphics();
            try {
                g2.setComposite(AlphaComposite.Clear);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setComposite(AlphaComposite.SrcOver);
                g2.setClip(0, 0, getWidth(), getHeight());
                g2.setFont(getFont());
                g2.setColor(getForeground());
                super.paintChildren(g2);
            } finally {
                g2.dispose();
            }
            return layer;
        }

        private void releaseLayer() {
            if (layer != null) {
                layer.flush();
                layer = null;
            }
        }

        // A child repainting itself (hover, caret) would otherwise bypass the transform.
        @Override
        protected boolean isPaintingOrigin() {
            return transformed();
        }

        // Child dirty regions are in untransformed coordinates, so repaint the whole wrapper.
        @Override
        public void paintImmediately(int x, int y, int w, int h) {
            if (transformed()) {
                super.paintImmediately(0, 0, getWidth(), getHeight());
            } else {
                super.paintImmediately(x, y, w, h);
            }
        }
    }
}
