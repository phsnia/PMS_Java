package com.example.pms_java.Presentation.Components.TextField;

import javax.swing.JComponent;
import java.util.function.Consumer;

/**
 * @brief Material-style text field: label, input, helper text and validation state in one control.
 * The label, placeholder and helper text are purely visual and never become part of
 * `text()`. Setters return this field for chaining; `null` texts become empty.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface TextField<T extends JComponent> {

    /**
     * @brief Replaces the input text and calls the `onChange` handler.
     */
    TextField<T> text(String text);

    /**
     * @brief Returns the input text, never `null`.
     */
    String text();

    /**
     * @brief Empties the input; same as `text("")`.
     */
    TextField<T> clear();

    /**
     * @brief Sets the field label.
     */
    TextField<T> label(String label);

    /**
     * @brief Returns the field label.
     */
    String label();

    /**
     * @brief Sets the hint shown while the input is empty.
     */
    TextField<T> placeholder(String placeholder);

    /**
     * @brief Returns the placeholder text.
     */
    String placeholder();

    /**
     * @brief Sets the small text below the field.
     */
    TextField<T> helperText(String helperText);

    /**
     * @brief Returns the helper text, which is the message after `setError`.
     */
    String helperText();

    /**
     * @brief Draws a red asterisk after the label.
     */
    TextField<T> required(boolean required);

    /**
     * @brief Returns whether the required marker is drawn.
     */
    boolean isRequired();

    /**
     * @brief Sets the visual variant, default `OUTLINED`.
     * @raise NullPointerException when `variant` is `null`
     */
    TextField<T> variant(TextFieldVariant variant);

    /**
     * @brief Returns the visual variant.
     */
    TextFieldVariant variant();

    /**
     * @brief Sets the control size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    TextField<T> size(TextFieldSize size);

    /**
     * @brief Returns the control size.
     */
    TextFieldSize size();

    /**
     * @brief Sets whether the field stretches across the available width.
     */
    TextField<T> fullWidth(boolean fullWidth);

    /**
     * @brief Returns whether the field stretches across the available width.
     */
    boolean isFullWidth();

    /**
     * @brief Turns the error color on or off without changing the helper text.
     */
    TextField<T> error(boolean error);

    /**
     * @brief Returns whether the field shows an error.
     */
    boolean isError();

    /**
     * @brief Sets error state and helper/tooltip text; blank clears error and helper text.
     */
    TextField<T> setError(String message);

    /**
     * @brief Sets whether the text can be selected but not edited.
     */
    TextField<T> readOnly(boolean readOnly);

    /**
     * @brief Returns whether the field is read-only.
     */
    boolean isReadOnly();

    /**
     * @brief Switches between single-line input and a wrapping multiline text area.
     */
    TextField<T> multiline(boolean multiline);

    /**
     * @brief Returns whether the field is a multiline text area.
     */
    boolean isMultiline();

    /**
     * @brief Sets the fixed visible row count for multiline mode, default `3`.
     * @raise IllegalArgumentException when below 1
     */
    TextField<T> rows(int rows);

    /**
     * @brief Returns the fixed visible row count.
     */
    int rows();

    /**
     * @brief Sets the minimum visible rows when a multiline field sizes to its content.
     * @param minRows row count; `0` disables the bound
     * @raise IllegalArgumentException when negative or above `maxRows()`
     */
    TextField<T> minRows(int minRows);

    /**
     * @brief Returns the minimum visible rows; `0` when unbounded.
     */
    int minRows();

    /**
     * @brief Sets the maximum visible rows when a multiline field sizes to its content.
     * @param maxRows row count; `0` removes the cap
     * @raise IllegalArgumentException when negative or below `minRows()`
     */
    TextField<T> maxRows(int maxRows);

    /**
     * @brief Returns the maximum visible rows; `0` when uncapped.
     */
    int maxRows();

    /**
     * @brief Enables or disables the field.
     */
    TextField<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the field is enabled.
     */
    boolean isEnabled();

    /**
     * @brief Sets whether input is masked with bullets; multiline fields are never masked.
     */
    TextField<T> password(boolean password);

    /**
     * @brief Returns whether masking is turned on.
     */
    boolean isPassword();

    /**
     * @brief Caps the text length for later edits.
     * @param maxLength character count; `0` removes the cap
     * @raise IllegalArgumentException when negative
     */
    TextField<T> maxLength(int maxLength);

    /**
     * @brief Sets the handler called with the text after every change; `null` clears it.
     * It also runs for changes made with `text(String)` and `clear()`.
     */
    TextField<T> onChange(Consumer<String> handler);

    /**
     * @brief Sets the handler called with the text when Enter is pressed; `null` clears it.
     * It does not run in multiline mode, where Enter inserts a new line.
     */
    TextField<T> onSubmit(Consumer<String> handler);

    /**
     * @brief Requests keyboard focus.
     */
    void focus();

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
