package com.example.pms_java.Presentation.Components.Dashboard;

import java.util.List;
import java.util.Objects;

/**
 * @brief One named series of numeric values, aligned by position with the chart's labels.
 * @param name legend text; blank or `null` becomes `Values`
 * @param values finite numbers
 * @raise IllegalArgumentException when a value is NaN or infinite
 */
public record ChartSeries(String name, List<Double> values) {

    public ChartSeries {
        name = name == null || name.isBlank() ? "Values" : name.trim();
        values = List.copyOf(Objects.requireNonNull(values, "values"));
        for (double value : values) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Series values must be finite numbers");
            }
        }
    }

    /**
     * @brief Creates a series; same as the constructor.
     */
    public static ChartSeries of(String name, List<Double> values) {
        return new ChartSeries(name, values);
    }
}
