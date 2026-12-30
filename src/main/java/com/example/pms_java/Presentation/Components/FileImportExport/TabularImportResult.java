package com.example.pms_java.Presentation.Components.FileImportExport;

import java.util.List;
import java.util.Objects;

/**
 * @brief Parsed and mapped import data: valid items plus every structural or mapper error.
 * The UI can preview valid rows and show errors before confirmation.
 * @param <T> row item type
 */
public final class TabularImportResult<T> {
    private final List<T> validRows;
    private final List<TabularRowError> errors;
    private final int totalRows;

    TabularImportResult(List<T> validRows, List<TabularRowError> errors, int totalRows) {
        this.validRows = List.copyOf(validRows);
        this.errors = List.copyOf(errors);
        if (totalRows < this.validRows.size() + this.errors.size()) {
            throw new IllegalArgumentException("totalRows is smaller than parsed rows");
        }
        this.totalRows = totalRows;
    }

    /**
     * @brief Returns the mapped items in source order.
     */
    public List<T> validRows() {
        return validRows;
    }

    /**
     * @brief Returns every structural and mapping error.
     */
    public List<TabularRowError> errors() {
        return errors;
    }

    /**
     * @brief Number of data records examined, excluding blank rows.
     */
    public int totalRows() {
        return totalRows;
    }

    /**
     * @brief Returns the number of valid rows.
     */
    public int validCount() {
        return validRows.size();
    }

    /**
     * @brief Returns the number of errors.
     */
    public int invalidCount() {
        return errors.size();
    }

    /**
     * @brief Returns whether any row was rejected.
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    /**
     * @brief Returns whether there is anything to import.
     */
    public boolean hasValidRows() {
        return !validRows.isEmpty();
    }

    @Override
    public String toString() {
        return "TabularImportResult[totalRows=" + totalRows + ", validRows=" + validRows.size()
                + ", errors=" + errors.size() + "]";
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof TabularImportResult<?> that)) {
            return false;
        }
        return totalRows == that.totalRows
                && Objects.equals(validRows, that.validRows)
                && Objects.equals(errors, that.errors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(validRows, errors, totalRows);
    }
}
