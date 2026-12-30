package com.example.pms_java.Presentation.Components.Slider;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import javax.swing.JComponent;

/**
 * @brief Selects one number, or a start and an end, between two bounds, modelled on the MUI `Slider`.
 * Setters return this component for chaining and never call the handlers.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Slider<T extends JComponent> {

    /**
     * @brief Selects one value, moved to the nearest bound when outside; default is the minimum.
     * The value is not rounded to a step.
     * @raise IllegalArgumentException when the value is not finite
     */
    Slider<T> value(double value);

    /**
     * @brief Returns the value, or the start of a range.
     */
    double value();

    /**
     * @brief Selects a range and shows two thumbs; `value(double)` goes back to one.
     * The arguments can be in any order.
     * @raise IllegalArgumentException when a value is not finite
     */
    Slider<T> values(double first, double second);

    /**
     * @brief Returns the value, or the start and the end of a range.
     */
    List<Double> values();

    /**
     * @brief Returns whether two values are selected.
     */
    boolean isRange();

    /**
     * @brief Sets the lowest and highest value, default `0` and `100`, and moves the values inside.
     * @raise IllegalArgumentException when a bound is not finite or `min` is not below `max`
     */
    Slider<T> bounds(double min, double max);

    /**
     * @brief Returns the lowest value.
     */
    double min();

    /**
     * @brief Returns the highest value.
     */
    double max();

    /**
     * @brief Sets the distance between the values the user can select, counted from the minimum, default `1`.
     * The maximum can always be selected.
     * @raise IllegalArgumentException when not positive
     */
    Slider<T> step(double step);

    /**
     * @brief Sets the distance for Shift with an arrow key and for Page Up and Page Down, default `10`.
     * @raise IllegalArgumentException when not positive
     */
    Slider<T> shiftStep(double step);

    /**
     * @brief Shows a mark at every step, or removes all marks.
     * @note Marks are not drawn when they would be less than 4 pixels apart.
     */
    Slider<T> marks(boolean everyStep);

    /**
     * @brief Shows marks at chosen values, replacing earlier marks; marks outside the bounds are ignored.
     */
    Slider<T> marks(SliderMark... marks);

    /**
     * @brief Lets the user select only the values set with `marks(SliderMark...)`, default `false`.
     * It has no effect while there are none.
     */
    Slider<T> marksOnly(boolean marksOnly);

    /**
     * @brief Sets when the value is shown at the thumb, default `OFF`.
     * @raise NullPointerException when `mode` is `null`
     */
    Slider<T> valueLabel(SliderValueLabel mode);

    /**
     * @brief Sets the text of the value label; `null` shows the plain number.
     */
    Slider<T> valueLabelFormat(DoubleFunction<String> format);

    /**
     * @brief Sets the direction, default `HORIZONTAL`.
     * @raise NullPointerException when `orientation` is `null`
     */
    Slider<T> orientation(SliderOrientation orientation);

    /**
     * @brief Sets the color, default `PRIMARY`.
     * @raise NullPointerException when `color` is `null`
     */
    Slider<T> color(SliderColor color);

    /**
     * @brief Sets the size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    Slider<T> size(SliderSize size);

    /**
     * @brief Sets the name read by assistive technology; `null` or blank uses "Slider".
     */
    Slider<T> accessibleName(String name);

    /**
     * @brief Enables or disables user input, default enabled.
     */
    Slider<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the user can change the value.
     */
    boolean isEnabled();

    /**
     * @brief Sets the handler called with `values()` at every change by the user, also while dragging; `null` clears it.
     */
    Slider<T> onChange(Consumer<List<Double>> handler);

    /**
     * @brief Sets the handler called with `values()` once the user releases the thumb or presses a key; `null` clears it.
     */
    Slider<T> onChangeCommitted(Consumer<List<Double>> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
