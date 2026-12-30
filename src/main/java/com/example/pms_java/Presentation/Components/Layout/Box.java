package com.example.pms_java.Presentation.Components.Layout;

import javax.swing.JComponent;

/**
 * @brief Surrounds one component with padding, a background and a border, modelled on the MUI `Box`.
 * It is transparent by default and as large as its content allows. Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Box<T extends JComponent> {

    /**
     * @brief Replaces the component inside; `null` removes it.
     */
    Box<T> content(JComponent content);

    /**
     * @brief Returns the component inside, or `null`.
     */
    JComponent content();

    /**
     * @brief Sets the space around the content in pixels, default 0.
     * @raise IllegalArgumentException when `pixels` is negative
     */
    Box<T> padding(int pixels);

    /**
     * @brief Sets the space above and below, and the space left and right of the content in pixels.
     * @raise IllegalArgumentException when a value is negative
     */
    Box<T> padding(int vertical, int horizontal);

    /**
     * @brief Sets the background, default `TRANSPARENT`.
     * @raise NullPointerException when `color` is `null`
     */
    Box<T> color(BoxColor color);

    /**
     * @brief Returns the background.
     */
    BoxColor color();

    /**
     * @brief Shows a thin border outside the padding, default `false`.
     */
    Box<T> border(boolean border);

    /**
     * @brief Returns whether the border is shown.
     */
    boolean border();

    /**
     * @brief Sets the corner radius in pixels, default 0.
     * @note The content is not clipped, so keep some padding when it paints its own background.
     * @raise IllegalArgumentException when `radius` is negative
     */
    Box<T> rounded(int radius);

    /**
     * @brief Returns the corner radius in pixels.
     */
    int rounded();

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
