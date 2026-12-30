package com.example.pms_java.Presentation.Components.DropMenu;

import javax.swing.JComponent;
import java.util.function.Consumer;

/**
 * @brief Reusable drop-down / select control.
 * An optional placeholder item can be shown without ever being returned as a real selection:
 * `selected()` returns `null` while it is visible.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface DropMenu<T extends JComponent> {

    /**
     * @brief Replaces every item without calling the `onSelect` handlers; `null` removes all items.
     * The placeholder becomes selected, or the first item when there is no placeholder.
     */
    DropMenu<T> setItems(String... items);

    /**
     * @brief Selects a real item by its zero-based index, not counting the placeholder.
     * An index out of range clears the selection. Unlike `clearSelection()`, selecting an
     * item also calls the `onSelect` handlers.
     */
    DropMenu<T> select(int index);

    /**
     * @brief Returns the selected real item, or `null` for placeholder/no selection.
     */
    String selected();

    /**
     * @brief Returns the selected real item index, or `-1` for placeholder/no selection.
     */
    int selectedIndex();

    /**
     * @brief Returns number of real items, excluding any placeholder.
     */
    int count();

    /**
     * @brief Clears the selection, showing the placeholder if there is one.
     */
    DropMenu<T> clearSelection();

    /**
     * @brief Enables or disables the control.
     */
    DropMenu<T> setEnabled(boolean enabled);

    /**
     * @brief Adds a leading hint item that is never returned by `selected()`.
     * It becomes selected, so call this before `select(int)`.
     */
    DropMenu<T> setPlaceholder(String text);

    /**
     * @brief Adds a handler called with the selected item; earlier handlers are kept.
     * @raise NullPointerException when `fn` is `null`
     */
    DropMenu<T> onSelect(Consumer<String> fn);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
