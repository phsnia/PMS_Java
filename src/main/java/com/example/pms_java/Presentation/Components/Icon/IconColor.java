package com.example.pms_java.Presentation.Components.Icon;

/**
 * @brief Palette role of an icon, mirroring MUI's `color` prop.
 * - `INHERIT`: foreground color of the component that paints the icon.
 * - `PRIMARY`: theme accent.
 * - `SECONDARY`: muted text.
 * - `ACTION`: normal text.
 * - `ERROR`: theme danger.
 * - `DISABLED`: border color.
 */
public enum IconColor {
    INHERIT,
    PRIMARY,
    SECONDARY,
    ACTION,
    ERROR,
    DISABLED
}
