package com.example.pms_java.Presentation.Components.Checkbox;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.Icon;
import javax.swing.JToggleButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * @brief Default `Checkbox` implementation backed by a custom-painted `JToggleButton`.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingCheckbox implements Checkbox<JToggleButton> {

    private static final int GAP = 8;

    private final StyledCheckBox toggle;
    private String label;
    private boolean required;
    private boolean indeterminate;
    private CheckboxColor color = CheckboxColor.PRIMARY;
    private CheckboxSize size = CheckboxSize.MEDIUM;
    private Icon icon;
    private Icon checkedIcon;
    private Icon indeterminateIcon;
    private boolean enabled = true;
    private Consumer<Boolean> changeHandler;

    /**
     * @brief Creates an unchecked checkbox without a label.
     */
    public SwingCheckbox() {
        this(null);
    }

    /**
     * @brief Creates an unchecked checkbox.
     * @param label text beside the box; `null` becomes empty
     */
    public SwingCheckbox(String label) {
        this.label = label == null ? "" : label;
        toggle = new StyledCheckBox();
        toggle.setFont(Theme.FONT);
        toggle.addActionListener(e -> {
            indeterminate = false;
            if (changeHandler != null) {
                changeHandler.accept(toggle.isSelected());
            }
            sync();
        });
        sync();
    }

    @Override
    public SwingCheckbox checked(boolean checked) {
        toggle.setSelected(checked);
        sync();
        return this;
    }

    @Override
    public boolean checked() {
        return toggle.isSelected();
    }

    @Override
    public SwingCheckbox indeterminate(boolean indeterminate) {
        this.indeterminate = indeterminate;
        sync();
        return this;
    }

    @Override
    public boolean isIndeterminate() {
        return indeterminate;
    }

    @Override
    public SwingCheckbox label(String label) {
        this.label = label == null ? "" : label;
        sync();
        return this;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public SwingCheckbox required(boolean required) {
        this.required = required;
        sync();
        return this;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Override
    public SwingCheckbox color(CheckboxColor color) {
        this.color = Objects.requireNonNull(color, "color");
        sync();
        return this;
    }

    @Override
    public CheckboxColor color() {
        return color;
    }

    @Override
    public SwingCheckbox size(CheckboxSize size) {
        this.size = Objects.requireNonNull(size, "size");
        sync();
        return this;
    }

    @Override
    public CheckboxSize size() {
        return size;
    }

    @Override
    public SwingCheckbox icon(Icon icon) {
        this.icon = icon;
        sync();
        return this;
    }

    @Override
    public SwingCheckbox checkedIcon(Icon icon) {
        this.checkedIcon = icon;
        sync();
        return this;
    }

    @Override
    public SwingCheckbox indeterminateIcon(Icon icon) {
        this.indeterminateIcon = icon;
        sync();
        return this;
    }

    @Override
    public SwingCheckbox setEnabled(boolean enabled) {
        this.enabled = enabled;
        sync();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return toggle.isEnabled();
    }

    @Override
    public SwingCheckbox onChange(Consumer<Boolean> handler) {
        this.changeHandler = handler;
        return this;
    }

    @Override
    public JToggleButton peer() {
        return toggle;
    }

    private void sync() {
        toggle.setEnabled(enabled);
        toggle.setCursor(Cursor.getPredefinedCursor(
                enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        toggle.setBackground(Theme.background());
        toggle.setForeground(enabled ? Theme.text() : Theme.mutedText());
        toggle.getAccessibleContext().setAccessibleName(
                label == null || label.isBlank() ? "Checkbox" : label);
        toggle.revalidate();
        toggle.repaint();
    }

    private Color tone(CheckboxColor color) {
        return switch (color) {
            case DEFAULT -> Theme.text();
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ERROR -> Theme.danger();
        };
    }

    private static int sideFor(CheckboxSize size) {
        return size == CheckboxSize.SMALL ? 20 : 24;
    }

    private static int boxFor(CheckboxSize size) {
        return size == CheckboxSize.SMALL ? 14 : 18;
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private final class StyledCheckBox extends JToggleButton {

        private StyledCheckBox() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            int side = sideFor(size);
            int box = boxFor(size);
            int pad = (side - box) / 2;
            if (label.isEmpty()) {
                return new Dimension(side, side);
            }
            FontMetrics metrics = getFontMetrics(getFont());
            int width = pad + box + GAP + metrics.stringWidth(label);
            if (required) {
                width += metrics.stringWidth("*") + 2;
            }
            width += 3;
            return new Dimension(width, side);
        }

        @Override
        public Dimension getMinimumSize() {
            if (isMinimumSizeSet()) {
                return super.getMinimumSize();
            }
            return getPreferredSize();
        }

        @Override
        public Dimension getMaximumSize() {
            if (isMaximumSizeSet()) {
                return super.getMaximumSize();
            }
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                boolean active = enabled;
                int side = sideFor(size);
                int box = boxFor(size);
                int pad = (side - box) / 2;
                int boxX = pad;
                int boxY = (height - box) / 2;
                Color tone = tone(color);
                boolean hover = active && getModel().isRollover();

                if (hover) {
                    g2.setColor(withAlpha(tone, 28));
                    g2.fillOval(boxX + box / 2 - side / 2, boxY + box / 2 - side / 2,
                            side, side);
                }
                if (isFocusOwner() && active) {
                    g2.setColor(withAlpha(tone, 90));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(boxX - 2, boxY - 2, box + 4, box + 4, 8, 8);
                }

                paintBox(g2, boxX, boxY, box, active, tone);
                paintLabel(g2, boxX + box + GAP, height, active);
            } finally {
                g2.dispose();
            }
        }

        private void paintBox(Graphics2D g2, int x, int y, int box, boolean active, Color tone) {
            Icon custom = indeterminate ? indeterminateIcon
                    : isSelected() ? checkedIcon : icon;
            if (custom != null) {
                custom.paintIcon(this, g2, x + (box - custom.getIconWidth()) / 2,
                        y + (box - custom.getIconHeight()) / 2);
                return;
            }
            boolean marked = indeterminate || isSelected();
            if (!marked) {
                g2.setColor(active ? Theme.mutedText() : Theme.border());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x, y, box - 1, box - 1, 6, 6);
                return;
            }
            g2.setColor(active ? tone : Theme.border());
            g2.fillRoundRect(x, y, box, box, 6, 6);
            g2.setColor(active ? Theme.surface() : Theme.mutedText());
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (indeterminate) {
                int cy = y + box / 2;
                g2.drawLine(x + Math.round(box * 0.25f), cy, x + Math.round(box * 0.75f), cy);
            } else {
                Path2D check = new Path2D.Float();
                check.moveTo(x + box * 0.24f, y + box * 0.52f);
                check.lineTo(x + box * 0.42f, y + box * 0.70f);
                check.lineTo(x + box * 0.76f, y + box * 0.30f);
                g2.draw(check);
            }
        }

        private void paintLabel(Graphics2D g2, int textX, int height, boolean active) {
            if (label.isEmpty()) {
                return;
            }
            g2.setFont(getFont());
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.setColor(active ? Theme.text() : Theme.mutedText());
            g2.drawString(label, textX, baseline);
            if (required) {
                g2.setColor(active ? Theme.danger() : Theme.mutedText());
                g2.drawString("*", textX + metrics.stringWidth(label) + 2, baseline);
            }
        }
    }
}
