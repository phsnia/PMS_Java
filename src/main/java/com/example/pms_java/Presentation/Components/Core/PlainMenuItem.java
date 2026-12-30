package com.example.pms_java.Presentation.Components.Core;

import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.plaf.basic.BasicMenuItemUI;

/**
 * @brief Text-only popup menu entry in the colors of the theme, without the icon column of the look and feel.
 */
public final class PlainMenuItem extends JMenuItem {

    /**
     * @brief Creates an entry.
     * @param label entry text
     * @param pad space left and right of the text, in pixels
     */
    public PlainMenuItem(String label, int pad) {
        super(label);
        setOpaque(true);
        setFont(Theme.FONT);
        setBorder(BorderFactory.createEmptyBorder(8, pad, 8, pad));
    }

    @Override
    public void updateUI() {
        setUI(new PlainUI());
    }

    private static final class PlainUI extends BasicMenuItemUI {
        @Override
        public Dimension getPreferredSize(JComponent c) {
            FontMetrics metrics = c.getFontMetrics(c.getFont());
            Insets insets = c.getInsets();
            return new Dimension(
                    metrics.stringWidth(menuItem.getText()) + insets.left + insets.right,
                    metrics.getHeight() + insets.top + insets.bottom);
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setColor(menuItem.getModel().isArmed() ? Theme.tableHeader() : Theme.surface());
                g2.fillRect(0, 0, c.getWidth(), c.getHeight());
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setFont(c.getFont());
                g2.setColor(Theme.text());
                FontMetrics metrics = g2.getFontMetrics();
                g2.drawString(menuItem.getText(), c.getInsets().left,
                        (c.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            } finally {
                g2.dispose();
            }
        }
    }
}
