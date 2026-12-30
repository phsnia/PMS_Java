package com.example.pms_java.Presentation.Components.Core;

import java.awt.Color;

/**
 * @brief Immutable set of visual tokens for a presentation theme.
 * @param id stable identifier used by `ThemeManager.setTheme`
 * @param displayName name shown in the theme selector
 * @param background window background
 * @param surface card and input background
 * @param border border and divider color
 * @param text primary text
 * @param mutedText secondary text
 * @param accent accent and primary actions
 * @param danger errors and destructive actions
 * @param success completed work
 * @param info neutral information
 * @param warning something that needs attention
 * @param tableHeader table header background
 * @param tableAlternate alternate table row background
 * @raise IllegalArgumentException when a text is blank or a color is `null`
 */
public record ThemePalette(
        String id,
        String displayName,
        Color background,
        Color surface,
        Color border,
        Color text,
        Color mutedText,
        Color accent,
        Color danger,
        Color success,
        Color info,
        Color warning,
        Color tableHeader,
        Color tableAlternate) {

    public ThemePalette {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        requireColor(background, "background");
        requireColor(surface, "surface");
        requireColor(border, "border");
        requireColor(text, "text");
        requireColor(mutedText, "mutedText");
        requireColor(accent, "accent");
        requireColor(danger, "danger");
        requireColor(success, "success");
        requireColor(info, "info");
        requireColor(warning, "warning");
        requireColor(tableHeader, "tableHeader");
        requireColor(tableAlternate, "tableAlternate");
    }

    /**
     * @brief Token colors in a fixed order shared by every palette.
     */
    public Color[] colors() {
        return new Color[] {
                background, surface, border, text, mutedText, accent, danger,
                success, info, warning, tableHeader, tableAlternate
        };
    }

    private static void requireColor(Color color, String name) {
        if (color == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
    }
}
