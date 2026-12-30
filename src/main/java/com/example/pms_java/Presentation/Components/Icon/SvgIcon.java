package com.example.pms_java.Presentation.Components.Icon;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.accessibility.AccessibleContext;
import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.util.Objects;

/**
 * @brief Material-style scalable icon.
 * Implements `javax.swing.Icon` so it can be passed to Button/Checkbox/SideBar and also
 * extends `JComponent` so it can be added directly to layouts. The path is authored for a
 * 24x24 viewport and painted from the active `Theme` at paint time.
 */
public class SvgIcon extends JComponent implements javax.swing.Icon {

    /**
     * @brief Width and height of the coordinate system that path data is drawn for.
     */
    public static final int VIEWPORT = 24;

    private Path2D path = new Path2D.Double();
    private String pathData = "";
    private IconColor color = IconColor.INHERIT;
    private Color htmlColor;
    private int fontSize = IconSize.MEDIUM.pixels();
    private String titleAccess = "";

    /**
     * @brief Creates an empty icon; set its shape with `path`.
     */
    public SvgIcon() {
        setOpaque(false);
        setForeground(Theme.text());
    }

    /**
     * @brief Creates an icon from SVG path data.
     */
    public SvgIcon(String pathData) {
        this();
        path(pathData);
    }

    /**
     * @brief Creates an icon from the built-in Material set.
     * @raise NullPointerException when `icon` is `null`
     */
    public SvgIcon(MaterialIcon icon) {
        this(Objects.requireNonNull(icon, "icon").path());
    }

    /**
     * @brief Replaces the shape; `null` clears it.
     * @param pathData content of an SVG `d` attribute for a 24x24 viewport
     */
    public final SvgIcon path(String pathData) {
        this.pathData = pathData == null ? "" : pathData;
        this.path = SvgPath.parse(this.pathData);
        revalidate();
        repaint();
        return this;
    }

    /**
     * @brief Returns the SVG path data.
     */
    public String pathData() {
        return pathData;
    }

    /**
     * @brief Sets the palette role, default `INHERIT`.
     * @raise NullPointerException when `color` is `null`
     */
    public SvgIcon color(IconColor color) {
        this.color = Objects.requireNonNull(color, "color");
        repaint();
        return this;
    }

    /**
     * @brief Returns the palette role.
     */
    public IconColor color() {
        return color;
    }

    /**
     * @brief Sets an explicit color that wins over `color()`; `null` returns to the palette role.
     */
    public SvgIcon htmlColor(Color htmlColor) {
        this.htmlColor = htmlColor;
        repaint();
        return this;
    }

    /**
     * @brief Returns the explicit color, or `null` when the palette role is used.
     */
    public Color htmlColor() {
        return htmlColor;
    }

    /**
     * @brief Sets a standard icon size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    public SvgIcon fontSize(IconSize size) {
        return fontSize(Objects.requireNonNull(size, "size").pixels());
    }

    /**
     * @brief Sets the icon width and height in pixels.
     * @raise IllegalArgumentException when not positive
     */
    public SvgIcon fontSize(int pixels) {
        if (pixels <= 0) {
            throw new IllegalArgumentException("fontSize must be positive");
        }
        this.fontSize = pixels;
        revalidate();
        repaint();
        return this;
    }

    /**
     * @brief Returns the icon width and height in pixels.
     */
    public int fontSize() {
        return fontSize;
    }

    /**
     * @brief Marks a semantic icon; also used as tooltip and accessible name.
     */
    public SvgIcon titleAccess(String title) {
        this.titleAccess = title == null ? "" : title;
        String accessible = titleAccess.isBlank() ? null : titleAccess;
        getAccessibleContext().setAccessibleName(accessible == null ? "" : accessible);
        setToolTipText(accessible);
        repaint();
        return this;
    }

    /**
     * @brief Returns the accessible title; empty for a decorative icon.
     */
    public String titleAccess() {
        return titleAccess;
    }

    /**
     * @brief Returns this icon, which is itself a Swing component.
     */
    public SvgIcon peer() {
        return this;
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleSvgIcon();
        }
        return accessibleContext;
    }

    protected class AccessibleSvgIcon extends AccessibleJComponent {
    }

    @Override
    public int getIconWidth() {
        return fontSize;
    }

    @Override
    public int getIconHeight() {
        return fontSize;
    }

    @Override
    public void paintIcon(Component component, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.translate(x, y);
            double scale = fontSize / (double) VIEWPORT;
            g2.scale(scale, scale);
            g2.setColor(resolveColor(component));
            g2.fill(path);
        } finally {
            g2.dispose();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        paintIcon(this, g, 0, 0);
    }

    @Override
    public Dimension getPreferredSize() {
        if (isPreferredSizeSet()) {
            return super.getPreferredSize();
        }
        return new Dimension(fontSize, fontSize);
    }

    @Override
    public Dimension getMaximumSize() {
        if (isMaximumSizeSet()) {
            return super.getMaximumSize();
        }
        return getPreferredSize();
    }

    @Override
    public Dimension getMinimumSize() {
        if (isMinimumSizeSet()) {
            return super.getMinimumSize();
        }
        return getPreferredSize();
    }

    private Color resolveColor(Component component) {
        if (htmlColor != null) {
            return htmlColor;
        }
        return switch (color) {
            case INHERIT -> component != null ? component.getForeground() : Theme.text();
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ACTION -> Theme.text();
            case ERROR -> Theme.danger();
            case DISABLED -> Theme.border();
        };
    }
}
