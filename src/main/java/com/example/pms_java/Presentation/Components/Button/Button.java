package com.example.pms_java.Presentation.Components.Button;

import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * @brief Material-style push button with variants, palette colors, sizes, icons and a loading state.
 * Setters return this button for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Button<T extends JComponent> {

    /**
     * @brief Sets the button text; `null` becomes empty.
     */
    Button<T> text(String text);

    /**
     * @brief Returns the button text.
     */
    String text();

    /**
     * @brief Sets the visual emphasis, default `TEXT`.
     * @raise NullPointerException when `variant` is `null`
     */
    Button<T> variant(ButtonVariant variant);

    /**
     * @brief Returns the visual emphasis.
     */
    ButtonVariant variant();

    /**
     * @brief Sets the palette role, default `PRIMARY`.
     * @raise NullPointerException when `color` is `null`
     */
    Button<T> color(ButtonColor color);

    /**
     * @brief Returns the palette role.
     */
    ButtonColor color();

    /**
     * @brief Sets the button size, default `MEDIUM`.
     * @raise NullPointerException when `size` is `null`
     */
    Button<T> size(ButtonSize size);

    /**
     * @brief Returns the button size.
     */
    ButtonSize size();

    /**
     * @brief Sets the icon before the text; `null` removes it.
     */
    Button<T> startIcon(Icon icon);

    /**
     * @brief Sets the icon after the text; `null` removes it.
     */
    Button<T> endIcon(Icon icon);

    /**
     * @brief Stretches the button across the available width in BoxLayout/BorderLayout.
     */
    Button<T> fullWidth(boolean fullWidth);

    /**
     * @brief Returns whether the button stretches across the available width.
     */
    boolean isFullWidth();

    /**
     * @brief Enables or disables the button.
     */
    Button<T> setEnabled(boolean enabled);

    /**
     * @brief Returns whether the button currently accepts clicks.
     */
    boolean isEnabled();

    /**
     * @brief Disables clicks and shows a progress indicator while the action runs.
     */
    Button<T> loading(boolean loading);

    /**
     * @brief Returns whether the progress indicator is shown.
     */
    boolean isLoading();

    /**
     * @brief Runs on click; `null` clears the handler.
     */
    Button<T> onClick(Runnable handler);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
