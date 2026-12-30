package com.example.pms_java.Presentation.Components.Icon;

/**
 * @brief Standard icon sizes, mirroring MUI's `fontSize` prop: `SMALL` (20 px), `MEDIUM` (24 px) and `LARGE` (35 px).
 */
public enum IconSize {
    SMALL(20),
    MEDIUM(24),
    LARGE(35);

    private final int pixels;

    IconSize(int pixels) {
        this.pixels = pixels;
    }

    /**
     * @brief Returns the icon width and height in pixels.
     */
    public int pixels() {
        return pixels;
    }
}
