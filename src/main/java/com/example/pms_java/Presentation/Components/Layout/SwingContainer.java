package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.Objects;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * @brief Swing implementation of `Container`.
 */
public final class SwingContainer implements Container<JPanel> {
    private final Panel peer = new Panel();
    private JComponent content;
    private ContainerWidth maxWidth = ContainerWidth.LG;
    private boolean gutters = true;

    /**
     * @brief Creates a container at most 1200 pixels wide.
     * @param content component inside, or `null`
     */
    public SwingContainer(JComponent content) {
        content(content);
    }

    @Override
    public SwingContainer content(JComponent content) {
        this.content = content;
        peer.replaceContent(content);
        return this;
    }

    @Override
    public JComponent content() {
        return content;
    }

    @Override
    public SwingContainer maxWidth(ContainerWidth width) {
        maxWidth = Objects.requireNonNull(width, "width");
        peer.changed();
        return this;
    }

    @Override
    public ContainerWidth maxWidth() {
        return maxWidth;
    }

    @Override
    public SwingContainer gutters(boolean gutters) {
        this.gutters = gutters;
        peer.changed();
        return this;
    }

    @Override
    public boolean gutters() {
        return gutters;
    }

    @Override
    public JPanel peer() {
        return peer;
    }

    private final class Panel extends SingleChildPanel {

        private int gutter(int width) {
            return !gutters ? 0 : width < Breakpoint.SM.minWidth() ? 16 : 24;
        }

        private int contentWidth(int width) {
            return Math.max(0, Math.min(width, maxWidth.pixels()) - gutter(width) * 2);
        }

        @Override
        Dimension measure(int width) {
            Dimension size = super.measure(width > 0 ? contentWidth(width) : 0);
            // Room for the wide gutters, whatever the final width is.
            size.width = Math.min(maxWidth.pixels(), size.width + gutter(Breakpoint.SM.minWidth()) * 2);
            return size;
        }

        @Override
        Dimension minimum(int width) {
            Dimension size = super.minimum(width);
            return new Dimension(size.width + gutter(0) * 2, size.height);
        }

        @Override
        void arrange(Rectangle area) {
            Component child = child();
            if (child != null) {
                int width = contentWidth(area.width);
                child.setBounds(area.x + (area.width - width) / 2, area.y, width, area.height);
            }
        }
    }
}
