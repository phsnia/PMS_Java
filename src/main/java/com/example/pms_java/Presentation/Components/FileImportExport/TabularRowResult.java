package com.example.pms_java.Presentation.Components.FileImportExport;

import java.util.Objects;
import java.util.Optional;

/**
 * @brief Result of mapping one `TabularRow`: either a valid item or a user-displayable validation message, optionally tied to a column.
 * @param <T> row item type
 */
public final class TabularRowResult<T> {
    private final T item;
    private final String column;
    private final String message;

    private TabularRowResult(T item, String column, String message) {
        this.item = item;
        this.column = column;
        this.message = message;
    }

    /**
     * @brief Creates a successful result.
     * @raise NullPointerException when `item` is `null`
     */
    public static <T> TabularRowResult<T> valid(T item) {
        return new TabularRowResult<>(Objects.requireNonNull(item, "item"), null, null);
    }

    /**
     * @brief Creates an error for the whole row.
     * @raise IllegalArgumentException when the message is blank
     */
    public static <T> TabularRowResult<T> invalid(String message) {
        return invalid(null, message);
    }

    /**
     * @brief Creates an error for one column.
     * @param column column header; blank means the whole row
     * @param message user-displayable text
     * @raise IllegalArgumentException when the message is blank
     */
    public static <T> TabularRowResult<T> invalid(String column, String message) {
        String text = message == null ? "" : message.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Validation message is required");
        }
        String columnName = column == null || column.isBlank() ? null : column.trim();
        return new TabularRowResult<>(null, columnName, text);
    }

    /**
     * @brief Returns whether the row was mapped to an item.
     */
    public boolean isValid() {
        return item != null;
    }

    /**
     * @brief Returns the mapped item; empty for an error.
     */
    public Optional<T> item() {
        return Optional.ofNullable(item);
    }

    /**
     * @brief Returns the header of the invalid column, if known.
     */
    public Optional<String> column() {
        return Optional.ofNullable(column);
    }

    /**
     * @brief Returns the validation message; empty for a valid row.
     */
    public Optional<String> message() {
        return Optional.ofNullable(message);
    }
}
