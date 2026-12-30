package com.example.pms_java.Presentation.Components.Layout;

import com.example.pms_java.Presentation.Components.Core.Theme;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * @brief Swing implementation of `Box`.
 */
public final class SwingBox implements Box<JPanel> {
    private final Panel peer = new Panel();
    private JComponent content;
    private int vertical;
    private int horizontal;
    private BoxColor color = BoxColor.TRANSPARENT;
    private boolean border;
    private int radius;

    /**
     * @brief Creates a transparent box without padding.
     * @param content component inside, or `null`
     */
    public SwingBox(JComponent content) {
        content(content);
    }

    @Override
    public SwingBox content(JComponent content) {
        this.content = content;
        peer.replaceContent(content);
        return this;
    }

    @Override
    public JComponent content() {
        return content;
    }

    @Override
    public SwingBox padding(int pixels) {
        return padding(pixels, pixels);
    }

    @Override
    public SwingBox padding(int vertical, int horizontal) {
        LayoutPanel.requireNotNegative(vertical, "vertical padding");
        LayoutPanel.requireNotNegative(horizontal, "horizontal padding");
        this.vertical = vertical;
        this.horizontal = horizontal;
        updateInsets();
        return this;
    }

    @Override
    public SwingBox color(BoxColor color) {
        this.color = Objects.requireNonNull(color, "color");
        peer.repaint();
        return this;
    }

    @Override
    public BoxColor color() {
        return color;
    }

    @Override
    public SwingBox border(boolean border) {
        this.border = border;
        updateInsets();
        return this;
    }

    @Override
    public boolean border() {
        return border;
    }

    @Override
    public SwingBox rounded(int radius) {
        this.radius = LayoutPanel.requireNotNegative(radius, "radius");
        peer.repaint();
        return this;
    }

    @Override
    public int rounded() {
        return radius;
    }

    @Override
    public JPanel peer() {
        return peer;
    }

    private void updateInsets() {
        int line = border ? 1 : 0;
        peer.setBorder(BorderFactory.createEmptyBorder(
                vertical + line, horizontal + line, vertical + line, horizontal + line));
    }

    private final class Panel extends SingleChildPanel {

        @Override
        public Dimension maximumLayoutSize(Container parent) {
            if (child() == null) {
                return super.maximumLayoutSize(parent);
            }
            Dimension most = child().getMaximumSize();
            Insets insets = getInsets();
            return new Dimension((int) Math.min(Integer.MAX_VALUE, (long) most.width + insets.left + insets.right),
                    (int) Math.min(Integer.MAX_VALUE, (long) most.height + insets.top + insets.bottom));
        }

        @Override
        void arrange(Rectangle area) {
            if (child() != null) {
                child().setBounds(area);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                if (radius > 0) {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                }
                int arc = radius * 2;
                if (color != BoxColor.TRANSPARENT) {
                    g2.setColor(color == BoxColor.SURFACE ? Theme.surface() : Theme.background());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                }
                if (border) {
                    g2.setColor(Theme.border());
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                }
            } finally {
                g2.dispose();
            }
        }
    }
}
