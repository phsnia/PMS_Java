package com.example.pms_java.Presentation.Components.Layout;

/**
 * @brief Position of a component in the space across its row or column.
 * `STRETCH` fills that space, but never makes a component larger than its maximum size.
 */
public enum Align {
    START,
    CENTER,
    END,
    STRETCH;

    int offset(int space, int size) {
        return switch (this) {
            case START, STRETCH -> 0;
            case CENTER -> Math.max(0, (space - size) / 2);
            case END -> Math.max(0, space - size);
        };
    }
}
