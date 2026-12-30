package com.example.pms_java.Presentation.Components.MenuList;

import javax.swing.JComponent;

/**
 * @brief Button trigger with a hierarchical popup menu.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface MenuList<T extends JComponent> {

    /**
     * @brief Adds an enabled item; missing parent menus are created.
     * @param path slash-separated path, for example `File/New`
     * @param action runs on click; `null` does nothing
     * @raise IllegalArgumentException when the path is blank
     */
    MenuList<T> add(String path, Runnable action);

    /**
     * @brief Adds an item that may start disabled.
     * @param path slash-separated path, for example `File/New`
     * @param action runs on click; `null` does nothing
     * @param enabled whether the item can be clicked
     * @raise IllegalArgumentException when the path is blank
     */
    MenuList<T> add(String path, Runnable action, boolean enabled);

    /**
     * @brief Adds a separator line to the top-level menu.
     */
    MenuList<T> addSeparator();

    /**
     * @brief Removes the item or submenu at the given path.
     * Missing paths are ignored.
     */
    MenuList<T> remove(String path);

    /**
     * @brief Enables or disables the trigger button.
     */
    MenuList<T> setEnabled(boolean enabled);

    /**
     * @brief Removes every item.
     */
    MenuList<T> clear();

    /**
     * @brief Returns the trigger button to add to a layout.
     */
    T peer();
}
