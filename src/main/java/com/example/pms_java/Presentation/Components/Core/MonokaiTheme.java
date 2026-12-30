package com.example.pms_java.Presentation.Components.Core;

import java.awt.Color;

/**
 * @brief Dark Monokai theme.
 */
public final class MonokaiTheme {
    /**
     * @brief Palette with id `monokai`.
     */
    public static final ThemePalette PALETTE = new ThemePalette(
            "monokai",
            "Monokai",
            new Color(0x272822),
            new Color(0x32332c),
            new Color(0x49483e),
            new Color(0xf8f8f2),
            new Color(0x75715e),
            new Color(0xa6e22e),
            new Color(0xf92672),
            new Color(0x7fbf3f),
            new Color(0x66d9ef),
            new Color(0xfd971f),
            new Color(0x1e1f1c),
            new Color(0x2e2f2a));

    private MonokaiTheme() {
    }
}
