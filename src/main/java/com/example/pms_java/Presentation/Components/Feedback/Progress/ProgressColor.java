package com.example.pms_java.Presentation.Components.Feedback.Progress;

import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.Color;

/**
 * @brief Color of a progress indicator: `PRIMARY`, `SECONDARY`, `ERROR`, `INFO`, `SUCCESS` or `WARNING`.
 */
public enum ProgressColor {
    PRIMARY,
    SECONDARY,
    ERROR,
    INFO,
    SUCCESS,
    WARNING;

    Color tone() {
        return switch (this) {
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ERROR -> Theme.danger();
            case INFO -> Theme.info();
            case SUCCESS -> Theme.success();
            case WARNING -> Theme.warning();
        };
    }
}
