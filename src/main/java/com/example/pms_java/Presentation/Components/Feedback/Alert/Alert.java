package com.example.pms_java.Presentation.Components.Feedback.Alert;

import javax.swing.Icon;
import javax.swing.JComponent;

/**
 * @brief Shows a message inside a page without interrupting the user, modelled on the MUI `Alert`.
 * It fills the available width and wraps long text. Setters return this component for chaining.
 * @param <T> Swing peer type exposed by `peer()`
 */
public interface Alert<T extends JComponent> {

    /**
     * @brief Sets the message; `null` becomes empty.
     */
    Alert<T> message(String message);

    /**
     * @brief Returns the message, never `null`.
     */
    String message();

    /**
     * @brief Sets the bold line above the message; `null` or empty removes it.
     */
    Alert<T> title(String title);

    /**
     * @brief Returns the title, never `null`.
     */
    String title();

    /**
     * @brief Sets the meaning, which sets the icon and color, default `SUCCESS`.
     * @raise NullPointerException when `severity` is `null`
     */
    Alert<T> severity(AlertSeverity severity);

    /**
     * @brief Returns the meaning.
     */
    AlertSeverity severity();

    /**
     * @brief Uses the color of another severity without changing the icon; `null` follows the severity.
     */
    Alert<T> color(AlertSeverity color);

    /**
     * @brief Sets the style, default `STANDARD`.
     * @raise NullPointerException when `variant` is `null`
     */
    Alert<T> variant(AlertVariant variant);

    /**
     * @brief Returns the style.
     */
    AlertVariant variant();

    /**
     * @brief Replaces the icon; `null` uses the icon of the severity.
     */
    Alert<T> icon(Icon icon);

    /**
     * @brief Shows or hides the icon, default shown.
     */
    Alert<T> showIcon(boolean show);

    /**
     * @brief Shows a component, usually a button, at the right side instead of the close button; `null` removes it.
     */
    Alert<T> action(JComponent action);

    /**
     * @brief Shows a close button that calls `handler`; `null` removes it.
     * @note The alert stays until the handler hides it.
     */
    Alert<T> onClose(Runnable handler);

    /**
     * @brief Sets the tooltip and accessible name of the close button, default "Close".
     */
    Alert<T> closeText(String text);

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    T peer();
}
