package com.example.pms_java.Presentation.Components.Feedback;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * @brief Plain text that wraps to its width; used by the feedback components.
 * A `JTextArea` cannot be measured at another width without starting a new layout.
 */
public final class WrappedText extends JComponent {
    /**
     * Widest preferred size, so that a long message does not ask for one endless line.
     */
    private static final int MAX_WIDTH = 600;

    private final Supplier<Color> color;
    private String text = "";

    /**
     * @brief Creates an empty text.
     * @param color read every time the text is painted, so it follows the theme
     */
    public WrappedText(Font font, Supplier<Color> color) {
        this.color = color;
        setFont(font);
    }

    /**
     * @brief Sets the text; `\n` starts a new line and `null` becomes empty.
     */
    public void text(String text) {
        this.text = text == null ? "" : text;
        setVisible(!this.text.isEmpty());
        revalidate();
        repaint();
    }

    /**
     * @brief Returns the text, never `null`.
     */
    public String text() {
        return text;
    }

    /**
     * @brief Returns the height that shows every line at a width; an empty text needs none.
     */
    public int heightFor(int width) {
        return text.isEmpty() ? 0 : lines(width).size() * getFontMetrics(getFont()).getHeight();
    }

    /**
     * @brief Returns the width of the longest line without wrapping, at most 600 pixels.
     */
    public int naturalWidth() {
        FontMetrics metrics = getFontMetrics(getFont());
        return Math.min(MAX_WIDTH, text.lines().mapToInt(metrics::stringWidth).max().orElse(0));
    }

    List<String> lines(int width) {
        FontMetrics metrics = getFontMetrics(getFont());
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n", -1)) {
            String rest = paragraph;
            while (metrics.stringWidth(rest) > width) {
                int fits = 1;
                while (fits < rest.length() && metrics.stringWidth(rest.substring(0, fits + 1)) <= width) {
                    fits++;
                }
                if (fits >= rest.length()) {
                    break; // narrower than one character
                }
                int space = rest.lastIndexOf(' ', fits);
                int end = space > 0 ? space : Character.isLowSurrogate(rest.charAt(fits)) && fits > 1 ? fits - 1 : fits;
                lines.add(rest.substring(0, end));
                rest = rest.substring(end).stripLeading();
            }
            lines.add(rest);
        }
        return lines;
    }

    @Override
    public Dimension getPreferredSize() {
        int width = getWidth() > 0 ? getWidth() : naturalWidth();
        return new Dimension(naturalWidth(), heightFor(width));
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        boolean rewrapped = width != getWidth();
        super.setBounds(x, y, width, height);
        if (rewrapped) {
            // The height depends on the width, which is only known now; a layout pass ignores requests made inside it.
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            if (getToolkit().getDesktopProperty("awt.font.desktophints") instanceof Map<?, ?> hints) {
                g2.addRenderingHints(hints);
            } else {
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            }
            g2.setFont(getFont());
            g2.setColor(color.get());
            FontMetrics metrics = g2.getFontMetrics();
            int baseline = metrics.getAscent();
            for (String line : lines(getWidth())) {
                g2.drawString(line, 0, baseline);
                baseline += metrics.getHeight();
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
                    return AccessibleRole.LABEL;
                }

                @Override
                public String getAccessibleName() {
                    return text;
                }
            };
        }
        return accessibleContext;
    }
}
