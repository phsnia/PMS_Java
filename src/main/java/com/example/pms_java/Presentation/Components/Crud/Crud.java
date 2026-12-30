package com.example.pms_java.Presentation.Components.Crud;

import javax.swing.JComponent;
import java.util.function.Predicate;

/**
 * @brief Generic list/create/edit/show view contract.
 * @param <T> item type
 */
public interface Crud<T> {

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    JComponent peer();

    /**
     * @brief Returns the visible page.
     */
    CrudPage currentPage();

    /**
     * @brief Returns the id shown by the `EDIT` or `SHOW` page, or `null` on other pages.
     */
    Object currentId();

    /**
     * @brief Returns the title of the visible page.
     */
    String pageTitle();

    /**
     * @brief Opens a page that needs no id.
     * @param page `LIST` or `CREATE`
     * @raise IllegalArgumentException for `EDIT` and `SHOW`
     */
    Crud<T> navigate(CrudPage page);

    /**
     * @brief Opens a page; items are loaded in the background.
     * @param page page to open
     * @param id item id, required for `EDIT` and `SHOW`
     * @raise IllegalArgumentException when a required id is `null`
     */
    Crud<T> navigate(CrudPage page, Object id);

    /**
     * @brief Reloads the list, bypassing the cache; any other page returns to the list first.
     */
    Crud<T> refresh();

    /**
     * @brief Replaces the delete confirmation dialog.
     * @param confirmHandler receives the question and returns `true` to delete
     * @raise NullPointerException when `null`
     */
    Crud<T> setConfirmHandler(Predicate<String> confirmHandler);

    /**
     * @brief Blocks until background work finishes; intended for tests, not for the EDT.
     * @param timeoutMillis longest time to wait
     * @return `false` on timeout or interruption
     */
    boolean awaitIdle(long timeoutMillis);

    /**
     * @brief Returns whether background work is running.
     */
    boolean isLoading();
}
