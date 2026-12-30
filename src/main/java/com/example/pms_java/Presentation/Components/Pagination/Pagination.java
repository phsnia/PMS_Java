package com.example.pms_java.Presentation.Components.Pagination;

import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * @brief Page navigation such as `< 1 2 … 5 … 9 10 >`, modelled on the MUI `Pagination`.
 * Pages are numbered from `1`. The row keeps the same number of buttons while the user moves
 * through the pages. Setters return this component for chaining.
 * @param <P> Swing peer type exposed by `peer()`
 */
public interface Pagination<P extends JComponent> {

    /**
     * @brief Sets the number of pages, default `1`; a current page past the end moves to the last page.
     * @raise IllegalArgumentException when negative
     */
    Pagination<P> count(int count);

    /**
     * @brief Returns the number of pages.
     */
    int count();

    /**
     * @brief Opens a page without calling the `onChange` handler.
     * @param page page number from `1`; values past the end open the last page
     * @raise IllegalArgumentException when less than `1`
     */
    Pagination<P> page(int page);

    /**
     * @brief Returns the current page number; `1` when there are no pages.
     */
    int page();

    /**
     * @brief Sets how many pages are always shown at the start and at the end, default `2`.
     * @raise IllegalArgumentException when negative
     */
    Pagination<P> boundaryCount(int count);

    /**
     * @brief Sets how many pages are shown on each side of the current page, default `0`.
     * @raise IllegalArgumentException when negative
     */
    Pagination<P> siblingCount(int count);

    /**
     * @brief Enables or disables every button, default enabled.
     */
    Pagination<P> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the user can change the page.
     */
    boolean isEnabled();

    /**
     * @brief Sets the handler called with the new page number when the user changes the page; `null` clears it.
     */
    Pagination<P> onChange(Consumer<Integer> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    P peer();
}
