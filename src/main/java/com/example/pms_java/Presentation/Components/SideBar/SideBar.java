package com.example.pms_java.Presentation.Components.SideBar;

import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * @brief Navigation rail with configurable layout.
 * Setters return this sidebar for chaining. Item indices count items only, not sections.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface SideBar<T extends JComponent> {

    /**
     * @brief Sets the width in pixels, default `160`; values below 1 become 1.
     */
    SideBar<T> setWidth(double width);

    /**
     * @brief Sets the gap between items in pixels, default `4`; negative values become 0.
     */
    SideBar<T> setSpacing(double spacing);

    /**
     * @brief Stores the preferred window edge, default `LEFT`.
     * @note It does not move a sidebar that is already shown; use `SwingApp.changeDock` for that.
     * @raise IllegalArgumentException when `dock` is `null`
     */
    SideBar<T> setDock(Dock dock);

    /**
     * @brief Returns the preferred window edge.
     */
    Dock dock();

    /**
     * @brief Sets how items are laid out, default `GRID`.
     */
    SideBar<T> setArrangement(Arrangement arrangement);

    /**
     * @brief Returns how items are laid out.
     */
    Arrangement arrangement();

    /**
     * @brief Sets the horizontal alignment of item text, default `LEFT`.
     */
    SideBar<T> setItemAlignment(Alignment alignment);

    /**
     * @brief Returns the horizontal alignment of item text.
     */
    Alignment itemAlignment();

    /**
     * @brief Sets whether items fill the sidebar or size to their content, default `FILL`.
     */
    SideBar<T> setItemWidth(ItemWidth width);

    /**
     * @brief Returns the item width policy.
     */
    ItemWidth itemWidth();

    /**
     * @brief Adds an item without an icon; the first item becomes active.
     * @param label item text
     * @param action runs on click; `null` does nothing
     */
    SideBar<T> addItem(String label, Runnable action);

    /**
     * @brief Adds an item; the first item becomes active.
     * @param label item text
     * @param icon icon before the text; `null` for none
     * @param action runs on click; it must call `setActive` itself to move the highlight
     */
    SideBar<T> addItem(String label, Icon icon, Runnable action);

    /**
     * @brief Adds a non-clickable group heading.
     */
    SideBar<T> addSection(String title);

    /**
     * @brief Highlights an item without running its action.
     * @param index zero-based item index; `-1` or an index out of range clears the highlight
     */
    SideBar<T> setActive(int index);

    /**
     * @brief Returns the highlighted item index, or `-1` when there is none.
     */
    int activeIndex();

    /**
     * @brief Removes every item and section.
     */
    SideBar<T> clear();

    /**
     * @brief Returns the number of items, not counting sections.
     */
    int size();

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
