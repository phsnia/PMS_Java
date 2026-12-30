package com.example.pms_java.Presentation.Components.FileImportExport;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * @brief One data row presented to a `TabularRowMapper`, keyed by header name.
 * Values are never `null`: empty cells are empty strings, and a missing column makes
 * `value(String)` return an empty `Optional`.
 */
public final class TabularRow {
    private final int rowNumber;
    private final Map<String, String> values;

    private TabularRow(int rowNumber, Map<String, String> values) {
        if (rowNumber < 1) {
            throw new IllegalArgumentException("rowNumber must be positive");
        }
        if (values == null) {
            throw new IllegalArgumentException("values are required");
        }
        Map<String, String> copy = new LinkedHashMap<>();
        values.forEach((header, value) -> copy.put(
                Objects.requireNonNull(header, "header"),
                value == null ? "" : value));
        this.rowNumber = rowNumber;
        this.values = Collections.unmodifiableMap(copy);
    }

    /**
     * @brief Creates a row for programmatic use in a mapper unit test.
     * Row numbers are 1-based and include the header as row 1. Null values become empty strings.
     */
    public static TabularRow of(int rowNumber, Map<String, String> values) {
        return new TabularRow(rowNumber, values);
    }

    /**
     * @brief 1-based source row number; the header is row 1.
     */
    public int rowNumber() {
        return rowNumber;
    }

    /**
     * @brief Returns the cell text; an empty `Optional` when the column does not exist.
     */
    public Optional<String> value(String header) {
        Objects.requireNonNull(header, "header");
        return Optional.ofNullable(values.get(header));
    }

    /**
     * @brief Returns the cell text, or the fallback when the column does not exist.
     * An existing but empty cell returns an empty string, not the fallback.
     */
    public String valueOrDefault(String header, String fallback) {
        return value(header).orElse(fallback);
    }

    /**
     * @brief Returns whether the row has this column.
     */
    public boolean hasColumn(String header) {
        return values.containsKey(header);
    }

    /**
     * @brief Immutable header-to-value map in source order.
     */
    public Map<String, String> values() {
        return values;
    }

    /**
     * @brief Returns the headers in source order.
     */
    public Set<String> headers() {
        return values.keySet();
    }
}
