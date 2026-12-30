package com.example.pms_java.Presentation.Components.Core;

import java.awt.Color;

/**
 * @brief Default light theme matching the original presentation colors.
 */
public final class AntTheme {
    /**
     * @brief Palette with id `ant`; the default theme.
     */
    public static final ThemePalette PALETTE = new ThemePalette(
            "ant",
            "Ant",
            new Color(246, 247, 249),
            Color.WHITE,
            new Color(214, 218, 224),
            new Color(33, 37, 43),
            new Color(110, 115, 125),
            new Color(37, 99, 235),
            new Color(200, 40, 40),
            new Color(0x15803d),
            new Color(0x0277bd),
            new Color(0xb45309),
            new Color(241, 243, 246),
            new Color(249, 250, 251));

    private AntTheme() {
    }
}
