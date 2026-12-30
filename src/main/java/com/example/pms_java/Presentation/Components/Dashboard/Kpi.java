package com.example.pms_java.Presentation.Components.Dashboard;

import java.util.Objects;

/**
 * @brief One KPI tile; all three parts are display strings, so the screen owns formatting.
 * @param label short label
 * @param value preformatted value
 * @param caption supporting text; `null` becomes empty
 * @raise IllegalArgumentException when the label or value is blank
 */
public record Kpi(String label, String value, String caption) {

    public Kpi {
        label = requireText(label, "label");
        value = requireText(value, "value");
        caption = caption == null ? "" : caption.trim();
    }

    /**
     * @brief Creates a tile without a caption.
     */
    public static Kpi of(String label, String value) {
        return new Kpi(label, value, "");
    }

    /**
     * @brief Creates a tile with a caption.
     */
    public static Kpi of(String label, String value, String caption) {
        return new Kpi(label, value, caption);
    }

    private static String requireText(String text, String name) {
        Objects.requireNonNull(text, name);
        String normalized = text.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return normalized;
    }
}
