package com.example.pms_java.Presentation.Components.Switch;

import com.example.pms_java.Presentation.Components.Animation.AnimationEasing;
import com.example.pms_java.Presentation.Components.Animation.FrameClock;
import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.JToggleButton;

/**
 * @brief Default `Switch` implementation backed by a custom-painted `JToggleButton`.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingSwitch implements Switch<JToggleButton> {
    private static final int GAP = 8;
    /**
     * Room around the thumb for the hover halo and focus ring.
     */
    private static final int PAD = 4;
    private static final double MOTION_MILLIS = 150;

    private final StyledSwitch toggle = new StyledSwitch();
    private final Runnable frame = this::nextFrame;
    private String label;
    private String accessibleName = "";
    private SwitchLabelPlacement labelPlacement = SwitchLabelPlacement.END;
    private boolean required;
    private SwitchColor color = SwitchColor.PRIMARY;
    private SwitchSize size = SwitchSize.MEDIUM;
    private Consumer<Boolean> changeHandler;

    /**
     * Thumb position: 0 is off, 1 is on.
     */
    private double position;
    private double motionFrom;
    private long motionStart;

    /**
     * @brief Creates a switch that is off and has no label.
     */
    public SwingSwitch() {
        this("");
    }

    /**
     * @brief Creates a switch that is off.
     * @param label text beside the control; `null` becomes empty
     */
    public SwingSwitch(String label) {
        this.label = label == null ? "" : label;
        toggle.setFont(Theme.FONT);
        toggle.addItemListener(e -> moveThumb());
        toggle.addActionListener(e -> {
            if (changeHandler != null) {
                changeHandler.accept(toggle.isSelected());
            }
        });
        sync();
    }

    @Override
    public SwingSwitch checked(boolean checked) {
        toggle.setSelected(checked);
        return this;
    }

    @Override
    public boolean checked() {
        return toggle.isSelected();
    }

    @Override
    public SwingSwitch label(String label) {
        this.label = label == null ? "" : label;
        sync();
        return this;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public SwingSwitch labelPlacement(SwitchLabelPlacement placement) {
        this.labelPlacement = Objects.requireNonNull(placement, "placement");
        sync();
        return this;
    }

    @Override
    public SwitchLabelPlacement labelPlacement() {
        return labelPlacement;
    }

    @Override
    public SwingSwitch required(boolean required) {
        this.required = required;
        sync();
        return this;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Override
    public SwingSwitch color(SwitchColor color) {
        this.color = Objects.requireNonNull(color, "color");
        sync();
        return this;
    }

    @Override
    public SwitchColor color() {
        return color;
    }

    @Override
    public SwingSwitch size(SwitchSize size) {
        this.size = Objects.requireNonNull(size, "size");
        sync();
        return this;
    }

    @Override
    public SwitchSize size() {
        return size;
    }

    @Override
    public SwingSwitch accessibleName(String name) {
        this.accessibleName = name == null ? "" : name;
        sync();
        return this;
    }

    @Override
    public SwingSwitch setEnabled(boolean enabled) {
        toggle.setEnabled(enabled);
        sync();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return toggle.isEnabled();
    }

    @Override
    public SwingSwitch onChange(Consumer<Boolean> handler) {
        this.changeHandler = handler;
        return this;
    }

    @Override
    public JToggleButton peer() {
        return toggle;
    }

    private void sync() {
        boolean enabled = toggle.isEnabled();
        toggle.setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        toggle.getAccessibleContext().setAccessibleName(
                !accessibleName.isBlank() ? accessibleName : !label.isBlank() ? label : "Switch");
        toggle.revalidate();
        toggle.repaint();
    }

    /**
     * Tests override this, because nothing is showing without a display.
     */
    boolean animated() {
        return toggle.isShowing();
    }

    double position() {
        return position;
    }

    private void moveThumb() {
        if (animated()) {
            motionFrom = position;
            motionStart = 0;
            FrameClock.start(frame, toggle.getGraphicsConfiguration());
        } else {
            FrameClock.stop(frame);
            position = goal();
        }
        toggle.repaint();
    }

    private void nextFrame() {
        long now = System.nanoTime();
        if (motionStart == 0) {
            motionStart = now;
        }
        advance((now - motionStart) / 1e6);
    }

    /**
     * Moves the thumb to where it is {@code elapsedMillis} after the motion began.
     */
    void advance(double elapsedMillis) {
        position = motionFrom + (goal() - motionFrom)
                * AnimationEasing.EASE_IN_OUT.apply(elapsedMillis / MOTION_MILLIS);
        if (elapsedMillis >= MOTION_MILLIS) {
            FrameClock.stop(frame);
        }
        toggle.repaint();
    }

    private double goal() {
        return toggle.isSelected() ? 1 : 0;
    }

    private Color tone() {
        return switch (color) {
            case DEFAULT -> Theme.text();
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ERROR -> Theme.danger();
        };
    }

    private int thumbSize() {
        return size == SwitchSize.SMALL ? 16 : 20;
    }

    private int controlWidth() {
        return thumbSize() * 2 + PAD * 2;
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private static Color blend(Color from, Color to, double weight) {
        return new Color(
                (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * weight),
                (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * weight),
                (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * weight));
    }

    private final class StyledSwitch extends JToggleButton {

        private StyledSwitch() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        private int labelWidth() {
            if (label.isEmpty()) {
                return 0;
            }
            FontMetrics metrics = getFontMetrics(getFont());
            return GAP + metrics.stringWidth(label) + (required ? metrics.stringWidth("*") + 2 : 0);
        }

        @Override
        public Dimension getPreferredSize() {
            return isPreferredSizeSet() ? super.getPreferredSize()
                    : new Dimension(controlWidth() + labelWidth(), thumbSize() + PAD * 2);
        }

        @Override
        public Dimension getMinimumSize() {
            return isMinimumSizeSet() ? super.getMinimumSize() : getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            return isMaximumSizeSet() ? super.getMaximumSize() : getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                boolean labelFirst = labelPlacement == SwitchLabelPlacement.START;
                paintControl(g2, labelFirst ? labelWidth() : 0);
                paintLabel(g2, labelFirst ? 0 : controlWidth() + GAP);
            } finally {
                g2.dispose();
            }
        }

        private void paintControl(Graphics2D g2, int left) {
            int thumb = thumbSize();
            int trackHeight = thumb * 7 / 10;
            double centerY = getHeight() / 2.0;
            double thumbX = left + PAD + position * thumb;
            Color tone = tone();
            boolean active = isEnabled();

            Color track = active ? blend(Theme.border(), blend(Theme.surface(), tone, 0.5), position) : Theme.border();
            g2.setColor(track);
            g2.fillRoundRect(left + PAD + 2, (int) Math.round(centerY - trackHeight / 2.0),
                    thumb * 2 - 4, trackHeight, trackHeight, trackHeight);

            if (active && (getModel().isRollover() || isFocusOwner())) {
                g2.setColor(withAlpha(tone, isFocusOwner() ? 90 : 28));
                g2.fill(new Ellipse2D.Double(thumbX - PAD, centerY - thumb / 2.0 - PAD,
                        thumb + PAD * 2, thumb + PAD * 2));
            }
            Ellipse2D knob = new Ellipse2D.Double(thumbX + 0.5, centerY - thumb / 2.0 + 0.5, thumb - 1, thumb - 1);
            g2.setColor(active ? blend(Theme.surface(), tone, position) : Theme.background());
            g2.fill(knob);
            g2.setColor(active ? blend(Theme.mutedText(), tone, position) : Theme.border());
            g2.setStroke(new BasicStroke(1f));
            g2.draw(knob);
        }

        private void paintLabel(Graphics2D g2, int x) {
            if (label.isEmpty()) {
                return;
            }
            g2.setFont(getFont());
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.setColor(isEnabled() ? Theme.text() : Theme.mutedText());
            g2.drawString(label, x, baseline);
            if (required) {
                g2.setColor(isEnabled() ? Theme.danger() : Theme.mutedText());
                g2.drawString("*", x + metrics.stringWidth(label) + 2, baseline);
            }
        }
    }
}
