package com.example.pms_java.Presentation.Components.Layout;

/**
 * @brief Largest width of a `Container`: `XS` 444, `SM` 600, `MD` 900, `LG` 1200, `XL` 1536 pixels, or `NONE`.
 */
public enum ContainerWidth {
    XS(444),
    SM(600),
    MD(900),
    LG(1200),
    XL(1536),
    NONE(Integer.MAX_VALUE);

    private final int pixels;

    ContainerWidth(int pixels) {
        this.pixels = pixels;
    }

    int pixels() {
        return pixels;
    }
}
