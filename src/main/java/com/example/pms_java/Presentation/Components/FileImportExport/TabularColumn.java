package com.example.pms_java.Presentation.Components.FileImportExport;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.temporal.TemporalAccessor;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.function.Function;

/**
 * @brief One export/import column: a stable header plus a value extractor and optional formatter.
 * Import interpretation remains the row mapper's responsibility.
 * @param <T> row item type
 */
public final class TabularColumn<T> {
    private final String header;
    private final Function<T, ?> getter;
    private Function<Object, String> formatter;

    private TabularColumn(String header, Function<T, ?> getter) {
        this.header = header;
        this.getter = getter;
    }

    /**
     * @brief Creates a column whose values use the default stable formatter.
     * @raise IllegalArgumentException when the header is blank
     */
    public static <T> TabularColumn<T> of(String header, Function<T, ?> getter) {
        Objects.requireNonNull(getter, "getter");
        String normalized = header == null ? "" : header.trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Column header is required");
        }
        return new TabularColumn<>(normalized, getter);
    }

    /**
     * @brief Overrides how exported values are rendered.
     * The formatter may return `null`, which becomes an empty cell.
     */
    public TabularColumn<T> formatter(Function<Object, String> formatter) {
        this.formatter = Objects.requireNonNull(formatter, "formatter");
        return this;
    }

    /**
     * @brief Returns the trimmed column header.
     */
    public String header() {
        return header;
    }

    /**
     * @brief Formats one item's value for export.
     * Never returns `null`.
     */
    public String valueOf(T item) {
        Object value = getter.apply(item);
        if (formatter != null) {
            String formatted = formatter.apply(value);
            return formatted == null ? "" : formatted;
        }
        return defaultFormat(value);
    }

    private static String defaultFormat(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof BigDecimal decimal) {
            return decimal.toPlainString();
        }
        if (value instanceof BigInteger integer) {
            return integer.toString();
        }
        if (value instanceof java.sql.Date date) {
            return date.toLocalDate().toString();
        }
        if (value instanceof java.sql.Timestamp timestamp) {
            return timestamp.toLocalDateTime().toString();
        }
        if (value instanceof java.sql.Time time) {
            return time.toLocalTime().toString();
        }
        if (value instanceof java.util.Date date) {
            return DateTimeFormatter.ISO_INSTANT.format(date.toInstant());
        }
        if (value instanceof TemporalAccessor) {
            return value.toString();
        }
        return String.valueOf(value);
    }
}
