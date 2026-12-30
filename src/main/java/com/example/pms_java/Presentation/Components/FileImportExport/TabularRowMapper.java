package com.example.pms_java.Presentation.Components.FileImportExport;

/**
 * @brief Maps one header/value row into an application item or a validation error.
 * Implementations must not persist anything and must not rely on column order.
 * @param <T> row item type
 */
@FunctionalInterface public interface TabularRowMapper<T> {

    /**
     * @brief Maps one row.
     * @return `TabularRowResult.valid` with the item, or `TabularRowResult.invalid` with a message
     */
    TabularRowResult<T> map(TabularRow row);
}
