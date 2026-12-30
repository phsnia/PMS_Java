package com.example.pms_java.Presentation.Components.Switch;

import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * @brief Turns a single setting on or off with immediate effect, modelled on the MUI `Switch`.
 * Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Switch<T extends JComponent> {

    /**
     * @brief Turns the switch on or off without calling the `onChange` handler, default off.
     */
    Switch<T> checked(boolean checked);

    /**
     * @brief Returns whether the switch is on.
     */
    boolean checked();

    /**
     * @brief Sets the label; clicking it also toggles the switch.
     * @param label text beside the control; `null` becomes empty
     */
    Switch<T> label(String label);

    /**
     * @brief Returns the label, never `null`.
     */
    String label();

    /**
     * @brief Sets the side that shows the label, default `END`.
     * @raise NullPointerException when `placement` is `null`
     */
    Switch<T> labelPlacement(SwitchLabelPlacement placement);

    /**
     * @brief Returns the side that shows the label.
     */
    SwitchLabelPlacement labelPlacement();

    /**
     * @brief Shows an asterisk after the label; it does not validate anything.
     */
    Switch<T> required(boolean required);

    /**
     * @brief Returns whether the switch is marked as required.
     */
    boolean isRequired();

    /**
     * @brief Sets the color of the on state, default `PRIMARY`.
     * @raise NullPointerException when `color` is `null`
     */
    Switch<T> color(SwitchColor color);

    /**
     * @brief Returns the color of the on state.
     */
    SwitchColor color();

    /**
     * @brief Sets the size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    Switch<T> size(SwitchSize size);

    /**
     * @brief Returns the size.
     */
    SwitchSize size();

    /**
     * @brief Sets the name read by assistive technology; `null` or blank uses the label.
     */
    Switch<T> accessibleName(String name);

    /**
     * @brief Enables or disables user input, default enabled.
     */
    Switch<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the user can toggle the switch.
     */
    boolean isEnabled();

    /**
     * @brief Sets the handler called with the new state when the user toggles the switch; `null` clears it.
     */
    Switch<T> onChange(Consumer<Boolean> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
