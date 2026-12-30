package com.example.pms_java.Presentation.Components.FileImportExport;

/**
 * @brief One import validation or structural error, tied to a source row.
 * @param rowNumber 1-based source row; the header is row 1
 * @param column column header; blank becomes `null` when the error concerns the whole row
 * @param message user-displayable text
 * @raise IllegalArgumentException when the row number is not positive or the message is blank
 */
public record TabularRowError(int rowNumber, String column, String message) {

    public TabularRowError {
        if (rowNumber < 1) {
            throw new IllegalArgumentException("rowNumber must be positive");
        }
        String text = message == null ? "" : message.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("message is required");
        }
        message = text;
        column = column == null || column.isBlank() ? null : column.trim();
    }

    /**
     * @brief Short, user-displayable text, for example `Row 3, column 'Year': ...`.
     */
    public String display() {
        String location = column == null ? "Row " + rowNumber : "Row " + rowNumber
                + ", column '" + column + "'";
        return location + ": " + message;
    }
}
