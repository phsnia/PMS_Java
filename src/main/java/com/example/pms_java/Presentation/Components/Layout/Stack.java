package com.example.pms_java.Presentation.Components.Layout;

import javax.swing.JComponent;

/**
 * @brief Places components below or beside each other with even gaps, modelled on the MUI `Stack`.
 * Children keep their natural size along the stack and are stretched across it, up to their maximum size.
 * Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Stack<T extends JComponent> {

    /**
     * @brief Adds components at the end.
     * @raise NullPointerException when a child is `null`
     */
    Stack<T> add(JComponent... children);

    /**
     * @brief Adds a component that takes the remaining space, shared equally with other such components.
     * It may become larger than its maximum size.
     * @raise NullPointerException when `child` is `null`
     */
    Stack<T> grow(JComponent child);

    /**
     * @brief Sets the space between visible children in pixels, default 0.
     * @raise IllegalArgumentException when `pixels` is negative
     */
    Stack<T> gap(int pixels);

    /**
     * @brief Returns the space between children in pixels.
     */
    int gap();

    /**
     * @brief Sets the position across the stack, default `STRETCH`.
     * @raise NullPointerException when `align` is `null`
     */
    Stack<T> align(Align align);

    /**
     * @brief Returns the position across the stack.
     */
    Align align();

    /**
     * @brief Sets where the children go when space remains and none of them grows, default `START`.
     * @raise NullPointerException when `justify` is `null`
     */
    Stack<T> justify(Justify justify);

    /**
     * @brief Returns where the children go when space remains.
     */
    Justify justify();

    /**
     * @brief Shows a thin line in the middle between visible children, default `false`.
     */
    Stack<T> dividers(boolean dividers);

    /**
     * @brief Returns whether lines are shown between children.
     */
    boolean dividers();

    /**
     * @brief Returns the Swing component to add to a layout. Remove children from it as from any panel.
     */
    T peer();
}
