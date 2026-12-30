package com.example.pms_java.Presentation.Components.Crud;

import java.util.Optional;

/**
 * @brief Optional cache shared between CRUD resources, keyed by resource root path.
 */
public interface CrudDataSourceCache {

    /**
     * @brief Returns the cached value; empty when there is none.
     */
    Optional<Object> get(Object key);

    /**
     * @brief Stores or replaces a value.
     */
    void put(Object key, Object value);

    /**
     * @brief Removes a value so the next read loads it again; missing keys are ignored.
     */
    void invalidate(Object key);
}
