package com.example.pms_java.Presentation.Components.Select;

import javax.swing.JComponent;
import java.util.List;
import java.util.function.Consumer;

/**
 * @brief Material-style select box with single or multiple selection and an error state.
 * Setters return this select for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Select<T extends JComponent> {

    /**
     * @brief Replaces every option; each value is also its label.
     * Selected values that no longer exist are dropped.
     */
    Select<T> options(String... values);

    /**
     * @brief Adds an option, or relabels the one with the same value.
     * @param value value returned by `selected()`
     * @param label text shown to the user; `null` shows the value
     * @raise NullPointerException when `value` is `null`
     */
    Select<T> option(String value, String label);

    /**
     * @brief Removes every option and the selection.
     */
    Select<T> clearOptions();

    /**
     * @brief Returns the number of options.
     */
    int optionCount();

    /**
     * @brief Selects one value without calling the `onChange` handler.
     * @param value option value; `null` or an unknown value clears the selection
     */
    Select<T> value(String value);

    /**
     * @brief Returns the first selected value, or `null` when nothing is selected.
     */
    String selected();

    /**
     * @brief Selects values without calling the `onChange` handler.
     * Unknown values are ignored; in single mode only the first known value is kept.
     */
    Select<T> values(String... values);

    /**
     * @brief Returns the selected values in option order, as an immutable list.
     */
    List<String> selectedValues();

    /**
     * @brief Switches between single and multiple selection, default single.
     * Switching to single keeps only the first selected value.
     */
    Select<T> multiple(boolean multiple);

    /**
     * @brief Returns whether several values can be selected.
     */
    boolean isMultiple();

    /**
     * @brief Sets the field label; `null` becomes empty.
     */
    Select<T> label(String label);

    /**
     * @brief Returns the field label.
     */
    String label();

    /**
     * @brief Muted text shown while nothing is selected.
     */
    Select<T> placeholder(String placeholder);

    /**
     * @brief Returns the placeholder text.
     */
    String placeholder();

    /**
     * @brief Draws a red asterisk after the label.
     */
    Select<T> required(boolean required);

    /**
     * @brief Returns whether the required marker is drawn.
     */
    boolean isRequired();

    /**
     * @brief Sets the visual variant, default `OUTLINED`.
     * @raise NullPointerException when `variant` is `null`
     */
    Select<T> variant(SelectVariant variant);

    /**
     * @brief Returns the visual variant.
     */
    SelectVariant variant();

    /**
     * @brief Sets the control size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    Select<T> size(SelectSize size);

    /**
     * @brief Returns the control size.
     */
    SelectSize size();

    /**
     * @brief Sizes the control to the widest option/label text instead of the default width.
     */
    Select<T> autoWidth(boolean autoWidth);

    /**
     * @brief Returns whether the control sizes to its widest option.
     */
    boolean isAutoWidth();

    /**
     * @brief Shows a danger border/underline and a tooltip.
     * @param message tooltip text; `null` or blank clears the error
     */
    Select<T> setError(String message);

    /**
     * @brief Returns the error message, or `null` when there is none.
     */
    String error();

    /**
     * @brief Enables or disables the control; disabling closes the popup.
     */
    Select<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the user can open the control.
     */
    boolean isEnabled();

    /**
     * @brief Opens or closes the popup; opening a disabled control does nothing.
     * A change of state calls the `onOpen` or `onClose` handler, just like a user action.
     */
    Select<T> open(boolean open);

    /**
     * @brief Returns whether the popup is open.
     */
    boolean isOpen();

    /**
     * @brief Sets the handler run when the popup opens; `null` clears it.
     */
    Select<T> onOpen(Runnable handler);

    /**
     * @brief Sets the handler run when the popup closes; `null` clears it.
     */
    Select<T> onClose(Runnable handler);

    /**
     * @brief Sets the handler called after the user changes the selection; `null` clears it.
     * @param handler receives the immutable list of selected values
     */
    Select<T> onChange(Consumer<List<String>> handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
