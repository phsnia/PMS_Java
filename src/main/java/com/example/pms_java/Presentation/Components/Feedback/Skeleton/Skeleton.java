package com.example.pms_java.Presentation.Components.Feedback.Skeleton;

import java.awt.Font;
import javax.swing.JComponent;

/**
 * @brief Placeholder with the shape of content that is still loading, modelled on the MUI `Skeleton`.
 * Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Skeleton<T extends JComponent> {

    /**
     * @brief Sets the shape, default `TEXT`.
     * @raise NullPointerException when `variant` is `null`
     */
    Skeleton<T> variant(SkeletonVariant variant);

    /**
     * @brief Returns the shape.
     */
    SkeletonVariant variant();

    /**
     * @brief Sets the animation, default `PULSE`.
     * @raise NullPointerException when `animation` is `null`
     */
    Skeleton<T> animation(SkeletonAnimation animation);

    /**
     * @brief Returns the animation.
     */
    SkeletonAnimation animation();

    /**
     * @brief Sets a fixed width; without one the skeleton fills the available width.
     * @raise IllegalArgumentException when negative
     */
    Skeleton<T> width(int width);

    /**
     * @brief Sets a fixed height; without one it is the height of a line of text.
     * @raise IllegalArgumentException when negative
     */
    Skeleton<T> height(int height);

    /**
     * @brief Uses the preferred size of a component, which is neither shown nor moved.
     * `width` and `height` take precedence; `null` stops following the component.
     */
    Skeleton<T> sizeOf(JComponent component);

    /**
     * @brief Sets the font whose line height is used, default the standard font.
     * @raise NullPointerException when `font` is `null`
     */
    Skeleton<T> font(Font font);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
