package com.example.pms_java.Presentation.Components.Layout;

/**
 * @brief Grid width from which a size applies: `XS` 0, `SM` 600, `MD` 900, `LG` 1200, `XL` 1536 pixels.
 */
public enum Breakpoint {
    XS(0),
    SM(600),
    MD(900),
    LG(1200),
    XL(1536);

    private final int minWidth;

    Breakpoint(int minWidth) {
        this.minWidth = minWidth;
    }

    int minWidth() {
        return minWidth;
    }
}
