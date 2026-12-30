package com.example.pms_java.Presentation.Components.Feedback.Alert;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;

import java.awt.Color;

/**
 * @brief Meaning of an `Alert`, which sets its icon and color: `SUCCESS`, `INFO`, `WARNING` or `ERROR`.
 */
public enum AlertSeverity {
    SUCCESS("Success", MaterialIcon.CHECK_CIRCLE),
    INFO("Info", MaterialIcon.INFO),
    WARNING("Warning", MaterialIcon.WARNING),
    ERROR("Error", MaterialIcon.ERROR);

    private final String text;
    private final MaterialIcon icon;

    AlertSeverity(String text, MaterialIcon icon) {
        this.text = text;
        this.icon = icon;
    }

    String text() {
        return text;
    }

    MaterialIcon icon() {
        return icon;
    }

    Color tone() {
        return switch (this) {
            case SUCCESS -> Theme.success();
            case INFO -> Theme.info();
            case WARNING -> Theme.warning();
            case ERROR -> Theme.danger();
        };
    }
}
