package com.example.pms_java.Presentation.Components.Button;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * @brief Default `Button` implementation.
 * Painted directly from the active `Theme` so contained/outlined/text variants and loading
 * state stay correct after a runtime theme switch.
 */
public class SwingButton implements Button<JButton> {

    private static final int ARC = 6;
    private static final int ICON_GAP = 6;
    private static final int SPINNER = 12;

    private final StyledButton button;
    private String text;
    private ButtonVariant variant = ButtonVariant.TEXT;
    private ButtonColor color = ButtonColor.PRIMARY;
    private ButtonSize size = ButtonSize.MEDIUM;
    private Icon startIcon;
    private Icon endIcon;
    private boolean fullWidth;
    private boolean enabled = true;
    private boolean loading;
    private Runnable clickHandler;
    private Timer loadingTimer;

    /**
     * @brief Creates a button without text.
     */
    public SwingButton() {
        this("");
    }

    /**
     * @brief Creates a button.
     * @param text button text; `null` becomes empty
     */
    public SwingButton(String text) {
        this.text = text == null ? "" : text;
        button = new StyledButton(this.text);
        button.setFont(fontFor(size));
        button.getAccessibleContext().setAccessibleName(this.text);
        button.addActionListener(e -> {
            if (clickHandler != null) {
                clickHandler.run();
            }
        });
        sync();
    }

    @Override
    public SwingButton text(String text) {
        this.text = text == null ? "" : text;
        button.setText(this.text);
        button.getAccessibleContext().setAccessibleName(this.text);
        sync();
        return this;
    }

    @Override
    public String text() {
        return text;
    }

    @Override
    public SwingButton variant(ButtonVariant variant) {
        this.variant = java.util.Objects.requireNonNull(variant, "variant");
        sync();
        return this;
    }

    @Override
    public ButtonVariant variant() {
        return variant;
    }

    @Override
    public SwingButton color(ButtonColor color) {
        this.color = java.util.Objects.requireNonNull(color, "color");
        sync();
        return this;
    }

    @Override
    public ButtonColor color() {
        return color;
    }

    @Override
    public SwingButton size(ButtonSize size) {
        this.size = java.util.Objects.requireNonNull(size, "size");
        button.setFont(fontFor(this.size));
        sync();
        return this;
    }

    @Override
    public ButtonSize size() {
        return size;
    }

    @Override
    public SwingButton startIcon(Icon icon) {
        this.startIcon = icon;
        sync();
        return this;
    }

    @Override
    public SwingButton endIcon(Icon icon) {
        this.endIcon = icon;
        sync();
        return this;
    }

    @Override
    public SwingButton fullWidth(boolean fullWidth) {
        this.fullWidth = fullWidth;
        sync();
        return this;
    }

    @Override
    public boolean isFullWidth() {
        return fullWidth;
    }

    @Override
    public SwingButton setEnabled(boolean enabled) {
        this.enabled = enabled;
        sync();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return button.isEnabled();
    }

    @Override
    public SwingButton loading(boolean loading) {
        this.loading = loading;
        button.loading = loading;
        if (loading) {
            if (loadingTimer == null) {
                loadingTimer = new Timer(80, e -> button.repaint());
            }
            loadingTimer.start();
        } else if (loadingTimer != null) {
            loadingTimer.stop();
        }
        sync();
        return this;
    }

    @Override
    public boolean isLoading() {
        return loading;
    }

    @Override
    public SwingButton onClick(Runnable handler) {
        this.clickHandler = handler;
        return this;
    }

    @Override
    public JButton peer() {
        return button;
    }

    private void sync() {
        button.setEnabled(enabled && !loading);
        button.setBackground(backgroundForPaint(enabled));
        button.setForeground(foregroundForPaint(enabled));
        button.setCursor(Cursor.getPredefinedCursor(
                enabled && !loading ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        button.revalidate();
        button.repaint();
    }

    private static Font fontFor(ButtonSize size) {
        float fontSize = switch (size) {
            case SMALL -> 12f;
            case MEDIUM -> 13f;
            case LARGE -> 15f;
        };
        return Theme.FONT.deriveFont(fontSize);
    }

    private static int heightFor(ButtonSize size) {
        return switch (size) {
            case SMALL -> 30;
            case MEDIUM -> 36;
            case LARGE -> 42;
        };
    }

    private static int paddingFor(ButtonSize size) {
        return switch (size) {
            case SMALL -> 10;
            case MEDIUM -> 16;
            case LARGE -> 22;
        };
    }

    private Color tone(ButtonColor color) {
        return switch (color) {
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ERROR -> Theme.danger();
        };
    }

    private Color backgroundForPaint(boolean active) {
        if (variant != ButtonVariant.CONTAINED) {
            return Theme.background();
        }
        if (!active) {
            return Theme.border();
        }
        return color == ButtonColor.SECONDARY ? Theme.border() : tone(color);
    }

    private Color foregroundForPaint(boolean active) {
        if (!active) {
            return Theme.mutedText();
        }
        if (variant == ButtonVariant.CONTAINED) {
            return color == ButtonColor.SECONDARY ? Theme.text() : Theme.surface();
        }
        return tone(color);
    }

    /**
     * Painted button. Style fields live in the outer class; this subclass owns
     * layout, painting and the loading flag.
     */
    private final class StyledButton extends JButton {
        private boolean loading;

        private StyledButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        private int iconGap() {
            return getText() == null || getText().isEmpty() ? 0 : ICON_GAP;
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            FontMetrics metrics = getFontMetrics(getFont());
            String label = getText() == null ? "" : getText();
            int width = metrics.stringWidth(label);
            if (loading) {
                width += SPINNER + iconGap();
            } else {
                if (startIcon != null) {
                    width += startIcon.getIconWidth() + iconGap();
                }
                if (endIcon != null) {
                    width += endIcon.getIconWidth() + iconGap();
                }
            }
            return new Dimension(width + paddingFor(size) * 2, heightFor(size));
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
            // The look and feel's maximum ignores our padding and icons, so BoxLayout would squash us.
            Dimension size = getPreferredSize();
            return fullWidth ? new Dimension(Integer.MAX_VALUE, size.height) : size;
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
                boolean active = SwingButton.this.enabled;
                Color tone = tone(color);
                boolean hover = active && getModel().isRollover();

                switch (variant) {
                    case CONTAINED -> {
                        g2.setColor(backgroundForPaint(active));
                        g2.fillRoundRect(0, 0, width, height, ARC, ARC);
                        if (hover) {
                            g2.setColor(new Color(255, 255, 255, 22));
                            g2.fillRoundRect(0, 0, width, height, ARC, ARC);
                        }
                    }
                    case OUTLINED -> {
                        if (hover) {
                            g2.setColor(withAlpha(tone, 28));
                            g2.fillRoundRect(0, 0, width, height, ARC, ARC);
                        }
                        g2.setColor(active ? tone : Theme.border());
                        g2.setStroke(new BasicStroke(1f));
                        g2.drawRoundRect(0, 0, width - 1, height - 1, ARC, ARC);
                    }
                    case TEXT -> {
                        if (hover) {
                            g2.setColor(withAlpha(tone, 28));
                            g2.fillRoundRect(0, 0, width, height, ARC, ARC);
                        }
                    }
                }

                if (isFocusOwner() && active) {
                    g2.setColor(withAlpha(tone, 90));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawRoundRect(1, 1, width - 3, height - 3, ARC, ARC);
                }

                Color content = foregroundForPaint(active);
                g2.setFont(getFont());
                FontMetrics metrics = g2.getFontMetrics();
                String label = getText() == null ? "" : getText();
                int textWidth = metrics.stringWidth(label);
                boolean drawStart = !loading && startIcon != null;
                boolean drawEnd = !loading && endIcon != null;
                int startWidth = loading ? SPINNER : drawStart ? startIcon.getIconWidth() : 0;
                int endWidth = drawEnd ? endIcon.getIconWidth() : 0;
                int total = startWidth + endWidth + textWidth;
                if (loading || drawStart) {
                    total += iconGap();
                }
                if (drawEnd) {
                    total += iconGap();
                }
                int x = (width - total) / 2;
                int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();

                if (loading) {
                    drawSpinner(g2, x, (height - SPINNER) / 2, content);
                    x += SPINNER + iconGap();
                } else if (drawStart) {
                    startIcon.paintIcon(this, g2, x, (height - startIcon.getIconHeight()) / 2);
                    x += startIcon.getIconWidth() + iconGap();
                }
                if (textWidth > 0) {
                    g2.setColor(content);
                    g2.drawString(label, x, baseline);
                    x += textWidth;
                }
                if (drawEnd) {
                    x += iconGap();
                    endIcon.paintIcon(this, g2, x, (height - endIcon.getIconHeight()) / 2);
                }
            } finally {
                g2.dispose();
            }
        }

        private void drawSpinner(Graphics2D g2, int x, int y, Color color) {
            g2.setColor(color);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int start = (int) ((System.currentTimeMillis() / 4) % 360);
            g2.drawArc(x + 1, y + 1, SPINNER - 2, SPINNER - 2, start, 270);
        }
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
