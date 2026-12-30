package com.example.pms_java.Presentation.Components.Crud;

import java.util.List;

/**
 * @brief Persistence operations for one CRUD resource.
 * Calls are synchronous; the CRUD component runs them off the event dispatch thread.
 * @param <T> item type
 */
public interface CrudDataSource<T> {

    /**
     * @brief Loads every item; `null` is treated as an empty list.
     */
    List<T> list();

    /**
     * @brief Loads one item.
     * @return the item, or `null` when it does not exist
     */
    T getOne(Object id);

    /**
     * @brief Stores a new item.
     * @param values item filled from the create form
     * @return the stored item
     */
    T create(T values);

    /**
     * @brief Stores changes to an existing item.
     * @param id id of the item to change
     * @param values item filled from the edit form
     * @return the stored item
     */
    T update(Object id, T values);

    /**
     * @brief Deletes an item after the user has confirmed.
     */
    void delete(Object id);
}
