package com.example.pms_java.Presentation.Components.Dashboard;

import java.util.List;
import java.util.Objects;

/**
 * @brief One chart card: a title, a rendering style, category labels and numeric series.
 * The component never queries data; callers map raw query values into this snapshot.
 * @param title card title
 * @param kind rendering style
 * @param labels category labels
 * @param series series with exactly one value per label
 * @raise IllegalArgumentException when the title is blank or a series has the wrong length
 */
public record ChartData(String title, ChartKind kind, List<String> labels, List<ChartSeries> series) {

    public ChartData {
        title = requireText(title, "title");
        kind = Objects.requireNonNull(kind, "kind");
        labels = List.copyOf(Objects.requireNonNull(labels, "labels"));
        series = List.copyOf(Objects.requireNonNull(series, "series"));
        for (ChartSeries values : series) {
            if (values.values().size() != labels.size()) {
                throw new IllegalArgumentException(
                        "Series '" + values.name() + "' has " + values.values().size()
                                + " value(s) but there are " + labels.size() + " label(s)");
            }
        }
    }

    /**
     * @brief Creates a line chart with one series named `Values`.
     */
    public static ChartData line(String title, List<String> labels, List<Double> values) {
        return line(title, labels, ChartSeries.of("Values", values));
    }

    /**
     * @brief Creates a line chart with any number of series.
     */
    public static ChartData line(String title, List<String> labels, ChartSeries... series) {
        return new ChartData(title, ChartKind.LINE, labels, List.of(series));
    }

    /**
     * @brief Creates a bar chart with one series named `Values`.
     */
    public static ChartData bar(String title, List<String> labels, List<Double> values) {
        return bar(title, labels, ChartSeries.of("Values", values));
    }

    /**
     * @brief Creates a bar chart with any number of series.
     */
    public static ChartData bar(String title, List<String> labels, ChartSeries... series) {
        return new ChartData(title, ChartKind.BAR, labels, List.of(series));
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
