package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager2;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * Base panel of the layout components: it lays out its own children, and measures them at the width they will get.
 */
abstract class LayoutPanel extends JPanel implements Scrollable, LayoutManager2 {

    LayoutPanel() {
        super(null);
        setLayout(this);
        setOpaque(false);
    }

    /**
     * Returns the natural width and the height needed at a width; 0 means that the width is not known yet.
     */
    abstract Dimension measure(int width);

    abstract Dimension minimum(int width);

    /**
     * Places the children in the area inside the insets.
     */
    abstract void arrange(Rectangle area);

    final List<Component> visibleChildren() {
        return Arrays.stream(getComponents()).filter(Component::isVisible).toList();
    }

    /**
     * Gives a child its future width and returns the height it needs there; wrapped text depends on it.
     */
    static int heightAt(Component child, int width) {
        if (child.getWidth() != width) {
            child.setSize(width, child.getHeight());
        }
        return child.getPreferredSize().height;
    }

    static int requireNotNegative(int value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
        return value;
    }

    final void changed() {
        revalidate();
        repaint();
    }

    @Override
    public void setBounds(int x, int y, int width, int height) {
        boolean widthChanged = width != getWidth();
        super.setBounds(x, y, width, height);
        if (widthChanged) {
            // The parent asked for the height at the old width; a layout pass ignores requests made inside it.
            SwingUtilities.invokeLater(this::revalidate);
        }
    }

    private int innerWidth() {
        Insets insets = getInsets();
        return Math.max(0, getWidth() - insets.left - insets.right);
    }

    private Dimension withInsets(Dimension size) {
        Insets insets = getInsets();
        return new Dimension(size.width + insets.left + insets.right, size.height + insets.top + insets.bottom);
    }

    @Override
    public final Dimension preferredLayoutSize(Container parent) {
        return withInsets(measure(innerWidth()));
    }

    @Override
    public final Dimension minimumLayoutSize(Container parent) {
        return withInsets(minimum(innerWidth()));
    }

    @Override
    public Dimension maximumLayoutSize(Container parent) {
        return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public final void layoutContainer(Container parent) {
        Insets insets = getInsets();
        arrange(new Rectangle(insets.left, insets.top, innerWidth(),
                Math.max(0, getHeight() - insets.top - insets.bottom)));
    }

    @Override
    public void addLayoutComponent(Component child, Object constraints) {
        changed();
    }

    @Override
    public void addLayoutComponent(String name, Component child) {
        addLayoutComponent(child, name);
    }

    @Override
    public void removeLayoutComponent(Component child) {
        changed();
    }

    @Override
    public float getLayoutAlignmentX(Container target) {
        return CENTER_ALIGNMENT;
    }

    @Override
    public float getLayoutAlignmentY(Container target) {
        return CENTER_ALIGNMENT;
    }

    @Override
    public void invalidateLayout(Container target) {
        // Nothing is cached.
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
        return 16;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
        return Math.max(16, visible.height - 16);
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
