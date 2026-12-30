package com.example.pms_java.Presentation.Components.Feedback.Alert;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Feedback.WrappedText;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Icon.SvgIcon;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.Objects;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComponent;

/**
 * @brief Default `Alert` implementation: a custom-painted panel.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingAlert implements Alert<JComponent> {
    private static final int PAD_X = 16;
    private static final int PAD_Y = 12;
    private static final int GAP = 12;
    private static final int TITLE_GAP = 4;
    private static final int MIN_TEXT_WIDTH = 60;

    private final Panel panel = new Panel();
    private final WrappedText titleText = new WrappedText(Theme.FONT_BOLD.deriveFont(15f), this::textColor);
    private final WrappedText messageText = new WrappedText(Theme.FONT, this::textColor);
    private final CloseButton closeButton = new CloseButton();

    private AlertSeverity severity = AlertSeverity.SUCCESS;
    private AlertSeverity color;
    private AlertVariant variant = AlertVariant.STANDARD;
    private Icon icon;
    private boolean showIcon = true;
    private JComponent action;
    private Runnable closeHandler;

    /**
     * @brief Creates a success alert.
     * @param message text to show; `null` becomes empty
     */
    public SwingAlert(String message) {
        titleText.text("");
        messageText.text(message);
        closeButton.setVisible(false);
        closeButton.addActionListener(e -> {
            if (closeHandler != null) {
                closeHandler.run();
            }
        });
        closeText("Close");
        panel.add(titleText);
        panel.add(messageText);
        panel.add(closeButton);
    }

    @Override
    public SwingAlert message(String message) {
        messageText.text(message);
        return this;
    }

    @Override
    public String message() {
        return messageText.text();
    }

    @Override
    public SwingAlert title(String title) {
        titleText.text(title);
        return this;
    }

    @Override
    public String title() {
        return titleText.text();
    }

    @Override
    public SwingAlert severity(AlertSeverity severity) {
        this.severity = Objects.requireNonNull(severity, "severity");
        panel.repaint();
        return this;
    }

    @Override
    public AlertSeverity severity() {
        return severity;
    }

    @Override
    public SwingAlert color(AlertSeverity color) {
        this.color = color;
        panel.repaint();
        return this;
    }

    @Override
    public SwingAlert variant(AlertVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        panel.repaint();
        return this;
    }

    @Override
    public AlertVariant variant() {
        return variant;
    }

    @Override
    public SwingAlert icon(Icon icon) {
        this.icon = icon;
        sync();
        return this;
    }

    @Override
    public SwingAlert showIcon(boolean show) {
        this.showIcon = show;
        sync();
        return this;
    }

    @Override
    public SwingAlert action(JComponent action) {
        if (this.action != null) {
            panel.remove(this.action);
        }
        this.action = action;
        if (action != null) {
            panel.add(action);
        }
        sync();
        return this;
    }

    @Override
    public SwingAlert onClose(Runnable handler) {
        this.closeHandler = handler;
        sync();
        return this;
    }

    @Override
    public SwingAlert closeText(String text) {
        closeButton.setToolTipText(text);
        closeButton.getAccessibleContext().setAccessibleName(text);
        return this;
    }

    @Override
    public JComponent peer() {
        return panel;
    }

    private void sync() {
        closeButton.setVisible(closeHandler != null && action == null);
        panel.revalidate();
        panel.repaint();
    }

    private Icon currentIcon() {
        return icon != null ? icon : severity.icon().create().fontSize(22);
    }

    private Color tone() {
        return (color == null ? severity : color).tone();
    }

    Color backgroundColor() {
        return switch (variant) {
            case STANDARD -> Theme.mix(Theme.surface(), tone(), 0.12);
            case OUTLINED -> Theme.surface();
            case FILLED -> tone();
        };
    }

    Color textColor() {
        return variant == AlertVariant.FILLED ? onTone() : Theme.text();
    }

    private Color iconColor() {
        return variant == AlertVariant.FILLED ? onTone() : tone();
    }

    /**
     * Black or white, whichever is easier to read; one of them always reaches a contrast of 4.5 to 1.
     */
    private Color onTone() {
        // 0.179 is the luminance at which black and white have the same contrast.
        return luminance(tone()) > 0.179 ? Color.BLACK : Color.WHITE;
    }

    static double luminance(Color color) {
        return 0.2126 * linear(color.getRed()) + 0.7152 * linear(color.getGreen()) + 0.0722 * linear(color.getBlue());
    }

    private static double linear(int channel) {
        double value = channel / 255.0;
        return value <= 0.03928 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    private final class Panel extends JComponent {

        /**
         * Icons without their own color take the one of the alert.
         */
        @Override
        public Color getForeground() {
            return severity == null ? super.getForeground() : iconColor();
        }

        private JComponent trailing() {
            return action != null ? action : closeButton.isVisible() ? closeButton : null;
        }

        private int textX() {
            return PAD_X + (showIcon ? currentIcon().getIconWidth() + GAP : 0);
        }

        private int trailingWidth() {
            return trailing() == null ? 0 : GAP + trailing().getPreferredSize().width;
        }

        private int titleHeight(int width) {
            int height = titleText.heightFor(width);
            return height == 0 || messageText.text().isEmpty() ? height : height + TITLE_GAP;
        }

        private int contentHeight(int width) {
            int height = titleHeight(width) + messageText.heightFor(width);
            if (showIcon) {
                height = Math.max(height, currentIcon().getIconHeight());
            }
            return trailing() == null ? height : Math.max(height, trailing().getPreferredSize().height);
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            int around = textX() + trailingWidth() + PAD_X;
            int natural = Math.max(titleText.naturalWidth(), messageText.naturalWidth());
            int width = getWidth() > 0 ? Math.max(MIN_TEXT_WIDTH, getWidth() - around) : natural;
            return new Dimension(natural + around, contentHeight(width) + PAD_Y * 2);
        }

        @Override
        public Dimension getMinimumSize() {
            return isMinimumSizeSet() ? super.getMinimumSize()
                    : new Dimension(textX() + MIN_TEXT_WIDTH + trailingWidth() + PAD_X, getPreferredSize().height);
        }

        @Override
        public Dimension getMaximumSize() {
            return isMaximumSizeSet() ? super.getMaximumSize()
                    : new Dimension(Short.MAX_VALUE, getPreferredSize().height);
        }

        @Override
        public void doLayout() {
            int width = Math.max(MIN_TEXT_WIDTH, getWidth() - textX() - trailingWidth() - PAD_X);
            int title = titleHeight(width);
            int message = messageText.heightFor(width);
            // A single line is centered on the icon; more lines start at the top.
            int y = PAD_Y + Math.max(0, (Math.min(firstRowHeight(), getHeight() - PAD_Y * 2) - title - message) / 2);
            titleText.setBounds(textX(), y, width, titleText.heightFor(width));
            messageText.setBounds(textX(), y + title, width, message);
            if (trailing() != null) {
                Dimension size = trailing().getPreferredSize();
                trailing().setBounds(getWidth() - PAD_X - size.width, PAD_Y, size.width, size.height);
            }
        }

        private int firstRowHeight() {
            int icon = showIcon ? currentIcon().getIconHeight() : 0;
            return trailing() == null ? icon : Math.max(icon, trailing().getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            try {
                g2.setColor(backgroundColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                if (variant == AlertVariant.OUTLINED) {
                    g2.setColor(tone());
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                }
                if (showIcon) {
                    Icon current = currentIcon();
                    int offset = trailing() == null ? 0
                            : Math.max(0, (trailing().getPreferredSize().height - current.getIconHeight()) / 2);
                    current.paintIcon(this, g2, PAD_X, PAD_Y + offset);
                }
            } finally {
                g2.dispose();
            }
        }

        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override
                    public AccessibleRole getAccessibleRole() {
                        return AccessibleRole.ALERT;
                    }

                    @Override
                    public String getAccessibleName() {
                        return severity.text() + ": " + (title().isEmpty() ? "" : title() + ". ") + message();
                    }
                };
            }
            return accessibleContext;
        }
    }

    private final class CloseButton extends JButton {
        private static final int SIZE = 24;
        private final SvgIcon cross = MaterialIcon.CLOSE.create().fontSize(18);

        private CloseButton() {
            setContentAreaFilled(false);
            setBorder(null);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(SIZE, SIZE));
        }

        @Override
        public Color getForeground() {
            return textColorOrDefault();
        }

        private Color textColorOrDefault() {
            // The look and feel asks for the color while the button is being constructed.
            return variant == null ? super.getForeground() : textColor();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            try {
                Color ink = getForeground();
                if (getModel().isRollover() || isFocusOwner()) {
                    g2.setColor(new Color(ink.getRed(), ink.getGreen(), ink.getBlue(), 30));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                if (isFocusOwner()) {
                    g2.setColor(ink);
                    g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                }
                cross.paintIcon(this, g2, (getWidth() - cross.getIconWidth()) / 2,
                        (getHeight() - cross.getIconHeight()) / 2);
            } finally {
                g2.dispose();
            }
        }
    }
}
