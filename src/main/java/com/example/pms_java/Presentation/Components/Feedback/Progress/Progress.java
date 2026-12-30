package com.example.pms_java.Presentation.Components.Feedback.Progress;

import java.util.function.DoubleFunction;
import javax.swing.JComponent;

/**
 * @brief Options shared by `CircularProgress` and `LinearProgress`.
 * @param <S> type returned by the setters for chaining
 */
public interface Progress<S extends Progress<S>> {

    /**
     * @brief Sets the value, moved to the nearest bound when outside; default is the minimum.
     * It is shown once the variant is one with a value.
     * @raise IllegalArgumentException when the value is not finite
     */
    S value(double value);

    /**
     * @brief Returns the value.
     */
    double value();

    /**
     * @brief Sets the lowest and highest value, default `0` and `100`, and moves the value inside.
     * @raise IllegalArgumentException when a bound is not finite or `min` is not below `max`
     */
    S bounds(double min, double max);

    /**
     * @brief Returns the lowest value.
     */
    double min();

    /**
     * @brief Returns the highest value.
     */
    double max();

    /**
     * @brief Sets the color, default `PRIMARY`.
     * @raise NullPointerException when `color` is `null`
     */
    S color(ProgressColor color);

    /**
     * @brief Shows the value as text, default hidden; an unknown duration has no text.
     */
    S showLabel(boolean show);

    /**
     * @brief Sets the text for a value; `null` shows a whole percentage.
     */
    S labelFormat(DoubleFunction<String> format);

    /**
     * @brief Sets the name read by assistive technology; `null` or blank uses "Progress".
     */
    S accessibleName(String name);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    JComponent peer();
}
