package com.example.pms_java.Presentation.Components.Core;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.Window;

/**
 * @brief Central facade for the active theme's colors, plus shared fonts and spacing.
 * Also installs UIManager defaults so every component looks consistent without an external
 * look and feel.
 */
public final class Theme {
    /**
     * @brief Standard gap between components, in pixels.
     */
    public static final int GAP = 8;
    /**
     * @brief Standard padding inside cards and the frame, in pixels.
     */
    public static final int PAD = 16;

    /**
     * @brief Base font, using the platform's usual UI family.
     */
    public static final Font FONT = new Font(fontFamily(), Font.PLAIN, 13);
    /**
     * @brief Bold variant of the base font.
     */
    public static final Font FONT_BOLD = FONT.deriveFont(Font.BOLD);
    /**
     * @brief Large bold font for titles.
     */
    public static final Font TITLE_FONT = FONT.deriveFont(Font.BOLD, 18f);

    private Theme() {
    }

    /**
     * @brief Returns the active window background color.
     */
    public static Color background() {
        return ThemeManager.current().background();
    }

    /**
     * @brief Returns the active card and input background color.
     */
    public static Color surface() {
        return ThemeManager.current().surface();
    }

    /**
     * @brief Returns the active border color.
     */
    public static Color border() {
        return ThemeManager.current().border();
    }

    /**
     * @brief Returns the active primary text color.
     */
    public static Color text() {
        return ThemeManager.current().text();
    }

    /**
     * @brief Returns the active secondary text color.
     */
    public static Color mutedText() {
        return ThemeManager.current().mutedText();
    }

    /**
     * @brief Returns the active accent color.
     */
    public static Color accent() {
        return ThemeManager.current().accent();
    }

    /**
     * @brief Returns the active error color.
     */
    public static Color danger() {
        return ThemeManager.current().danger();
    }

    /**
     * @brief Returns the active success color.
     */
    public static Color success() {
        return ThemeManager.current().success();
    }

    /**
     * @brief Returns the active info color.
     */
    public static Color info() {
        return ThemeManager.current().info();
    }

    /**
     * @brief Returns the active warning color.
     */
    public static Color warning() {
        return ThemeManager.current().warning();
    }

    /**
     * @brief Returns the active table header background color.
     */
    public static Color tableHeader() {
        return ThemeManager.current().tableHeader();
    }

    /**
     * @brief Returns the active alternate table row color.
     */
    public static Color tableAlternate() {
        return ThemeManager.current().tableAlternate();
    }

    /**
     * @brief Mixes two colors.
     * @param weight share of `to`, from 0 to 1
     */
    public static Color mix(Color from, Color to, double weight) {
        return new Color(
                (int) Math.round(from.getRed() + (to.getRed() - from.getRed()) * weight),
                (int) Math.round(from.getGreen() + (to.getGreen() - from.getGreen()) * weight),
                (int) Math.round(from.getBlue() + (to.getBlue() - from.getBlue()) * weight));
    }

    /**
     * @brief Installs the system look and feel and the active palette as `UIManager` defaults.
     * Call before creating components; existing ones are updated by `refreshAll()`.
     */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Keep the cross-platform look and feel.
        }
        ThemePalette palette = ThemeManager.current();
        UIManager.put("Panel.background", palette.background());
        UIManager.put("Viewport.background", palette.surface());
        UIManager.put("Label.foreground", palette.text());
        UIManager.put("Label.font", FONT);
        UIManager.put("Button.font", FONT);
        UIManager.put("Button.background", palette.surface());
        UIManager.put("Button.foreground", palette.text());
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
        UIManager.put("TextField.font", FONT);
        UIManager.put("TextField.background", palette.surface());
        UIManager.put("TextField.foreground", palette.text());
        UIManager.put("ComboBox.font", FONT);
        UIManager.put("ComboBox.background", palette.surface());
        UIManager.put("ComboBox.foreground", palette.text());
        UIManager.put("Table.font", FONT);
        UIManager.put("Table.background", palette.surface());
        UIManager.put("Table.foreground", palette.text());
        UIManager.put("Table.alternateRowColor", palette.tableAlternate());
        UIManager.put("TableHeader.font", FONT_BOLD);
        UIManager.put("TableHeader.background", palette.tableHeader());
        UIManager.put("TableHeader.foreground", palette.text());
        UIManager.put("ToolTip.font", FONT);
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT);
    }

    /**
     * @brief Creates a line border with standard padding in the active border color.
     */
    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border()),
                BorderFactory.createEmptyBorder(PAD, PAD, PAD, PAD));
    }

    /**
     * @brief Creates an empty border with standard padding.
     */
    public static Border padded() {
        return BorderFactory.createEmptyBorder(PAD, PAD, PAD, PAD);
    }

    /**
     * @brief Sets the base font on a window; `null` is ignored.
     */
    public static void apply(Window window) {
        if (window != null) {
            window.setFont(FONT);
        }
    }

    /**
     * @brief Re-applies the active palette colors to an existing component tree.
     * Only colors that belong to a registered palette are replaced; custom colors are kept.
     * @param component root of the tree; `null` is ignored
     */
    public static void refresh(Component component) {
        if (component == null) {
            return;
        }
        Color background = mapColor(component.getBackground());
        if (background != null && !background.equals(component.getBackground())) {
            component.setBackground(background);
        }
        Color foreground = mapColor(component.getForeground());
        if (foreground != null && !foreground.equals(component.getForeground())) {
            component.setForeground(foreground);
        }
        if (component instanceof JComponent jComponent) {
            Border mapped = mapBorder(jComponent.getBorder());
            if (mapped != null) {
                jComponent.setBorder(mapped);
            }
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                refresh(child);
            }
        }
        component.repaint();
    }

    /**
     * @brief Re-applies the active palette to every open window.
     */
    public static void refreshAll() {
        for (Window window : Window.getWindows()) {
            refresh(window);
            window.revalidate();
            window.repaint();
        }
    }

    private static Border mapBorder(Border border) {
        if (border instanceof LineBorder line) {
            Color mapped = mapColor(line.getLineColor());
            if (mapped != null && !mapped.equals(line.getLineColor())) {
                return BorderFactory.createLineBorder(mapped, line.getThickness());
            }
            return null;
        }
        if (border instanceof CompoundBorder compound) {
            Border outside = mapBorder(compound.getOutsideBorder());
            Border inside = mapBorder(compound.getInsideBorder());
            if (outside != null || inside != null) {
                return BorderFactory.createCompoundBorder(
                        outside == null ? compound.getOutsideBorder() : outside,
                        inside == null ? compound.getInsideBorder() : inside);
            }
        }
        return null;
    }

    private static Color mapColor(Color color) {
        if (color == null) {
            return null;
        }
        Color[] target = ThemeManager.current().colors();
        for (ThemePalette palette : ThemeRegistry.all()) {
            Color[] source = palette.colors();
            for (int i = 0; i < source.length; i++) {
                if (source[i].equals(color)) {
                    return target[i];
                }
            }
        }
        return null;
    }

    private static String fontFamily() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) {
            return "Segoe UI";
        }
        if (os.contains("mac")) {
            return "Helvetica Neue";
        }
        return "SansSerif";
    }
}
