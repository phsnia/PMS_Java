package com.example.pms_java.Presentation.Components.Checkbox;

import javax.swing.Icon;
import javax.swing.JComponent;
import java.util.function.Consumer;

/**
 * @brief Material-style checkbox with checked, unchecked and indeterminate visual states.
 * Setters return this checkbox for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Checkbox<T extends JComponent> {

    /**
     * @brief Sets the checked state without calling the `onChange` handler.
     */
    Checkbox<T> checked(boolean checked);

    /**
     * @brief Returns whether the checkbox is checked.
     */
    boolean checked();

    /**
     * @brief Shows the dash state visually; the checked value is kept unchanged.
     * The next user click clears it.
     */
    Checkbox<T> indeterminate(boolean indeterminate);

    /**
     * @brief Returns whether the dash state is shown.
     */
    boolean isIndeterminate();

    /**
     * @brief Sets the text beside the box; `null` becomes empty.
     */
    Checkbox<T> label(String label);

    /**
     * @brief Returns the label text.
     */
    String label();

    /**
     * @brief Draws a red asterisk after the label.
     */
    Checkbox<T> required(boolean required);

    /**
     * @brief Returns whether the required marker is drawn.
     */
    boolean isRequired();

    /**
     * @brief Sets the palette role, default `PRIMARY`.
     * @raise NullPointerException when `color` is `null`
     */
    Checkbox<T> color(CheckboxColor color);

    /**
     * @brief Returns the palette role.
     */
    CheckboxColor color();

    /**
     * @brief Sets the box size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    Checkbox<T> size(CheckboxSize size);

    /**
     * @brief Returns the box size.
     */
    CheckboxSize size();

    /**
     * @brief Sets a custom unchecked icon; `null` restores the default painting.
     */
    Checkbox<T> icon(Icon icon);

    /**
     * @brief Sets a custom checked icon; `null` restores the default painting.
     */
    Checkbox<T> checkedIcon(Icon icon);

    /**
     * @brief Sets a custom indeterminate icon; `null` restores the default painting.
     */
    Checkbox<T> indeterminateIcon(Icon icon);

    /**
     * @brief Enables or disables user interaction.
     */
    Checkbox<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the user can toggle the checkbox.
     */
    boolean isEnabled();

    /**
     * @brief Called with the new value after the user toggles the checkbox; `null` clears.
     */
    Checkbox<T> onChange(Consumer<Boolean> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
