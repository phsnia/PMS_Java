package com.example.pms_java.Presentation.Components.Layout;

import javax.swing.JComponent;

/**
 * @brief Centers the content of a page and limits its width, modelled on the MUI `Container`.
 * Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Container<T extends JComponent> {

    /**
     * @brief Replaces the component inside; `null` removes it.
     */
    Container<T> content(JComponent content);

    /**
     * @brief Returns the component inside, or `null`.
     */
    JComponent content();

    /**
     * @brief Sets the largest width, side padding included, default `LG`.
     * @raise NullPointerException when `width` is `null`
     */
    Container<T> maxWidth(ContainerWidth width);

    /**
     * @brief Returns the largest width.
     */
    ContainerWidth maxWidth();

    /**
     * @brief Keeps 24 pixels free at each side, or 16 when narrower than 600 pixels; default `true`.
     */
    Container<T> gutters(boolean gutters);

    /**
     * @brief Returns whether the sides are kept free.
     */
    boolean gutters();

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
