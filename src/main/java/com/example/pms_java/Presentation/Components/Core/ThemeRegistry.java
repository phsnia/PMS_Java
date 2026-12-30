package com.example.pms_java.Presentation.Components.Core;

import java.util.List;
import java.util.Optional;

/**
 * @brief Ordered catalog of built-in themes.
 */
public final class ThemeRegistry {
    private static final List<ThemePalette> THEMES = List.of(
            AntTheme.PALETTE,
            TokyoNightTheme.PALETTE,
            MonokaiTheme.PALETTE
    );

    private ThemeRegistry() {
    }

    /**
     * @brief Returns every built-in palette in display order.
     */
    public static List<ThemePalette> all() {
        return THEMES;
    }

    /**
     * @brief Finds a palette by id; empty when there is none.
     */
    public static Optional<ThemePalette> find(String id) {
        return THEMES.stream().filter(theme -> theme.id().equals(id)).findFirst();
    }

    /**
     * @brief Finds a palette by display name; empty when there is none.
     */
    public static Optional<ThemePalette> findByName(String displayName) {
        return THEMES.stream().filter(theme -> theme.displayName().equals(displayName)).findFirst();
    }

    /**
     * @brief Returns the palette with the given id.
     * @raise IllegalArgumentException when no theme has this id
     */
    public static ThemePalette require(String id) {
        return find(id).orElseThrow(() -> new IllegalArgumentException("Unknown theme: " + id));
    }
}
