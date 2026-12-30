package com.example.pms_java.Presentation.Components.Feedback.Dialog;

import com.example.pms_java.Presentation.Components.Button.Button;

import java.util.function.Consumer;
import javax.swing.JComponent;

/**
 * @brief Panel above the application window that asks for a decision or a short task, modelled on the MUI `Dialog`.
 * `open()` does not wait for the answer; handle it in the actions. Setters return this component for chaining.
 */
public interface Dialog {

    /**
     * @brief Sets the title; `null` or empty removes it.
     */
    Dialog title(String title);

    /**
     * @brief Returns the title, never `null`.
     */
    String title();

    /**
     * @brief Sets the text above the content; `null` or empty removes it.
     */
    Dialog text(String text);

    /**
     * @brief Returns the text, never `null`.
     */
    String text();

    /**
     * @brief Sets the component below the text; `null` removes it.
     */
    Dialog content(JComponent content);

    /**
     * @brief Sets the buttons at the bottom right, replacing earlier ones.
     * @note They do not close the dialog by themselves; call `close()` in their handler.
     */
    Dialog actions(Button<?>... actions);

    /**
     * @brief Draws lines above and below the content, default hidden.
     */
    Dialog dividers(boolean dividers);

    /**
     * @brief Sets the largest width, default `SM`. The dialog is narrower when its content is.
     * @raise NullPointerException when `width` is `null`
     */
    Dialog maxWidth(DialogWidth width);

    /**
     * @brief Always uses the largest width, default `false`.
     */
    Dialog fullWidth(boolean fullWidth);

    /**
     * @brief Fills the whole window, default `false`.
     */
    Dialog fullScreen(boolean fullScreen);

    /**
     * @brief Blocks and dims the window behind the dialog, default `true`.
     */
    Dialog modal(boolean modal);

    /**
     * @brief Marks the dialog as an urgent message for assistive technology, default `false`.
     */
    Dialog alert(boolean alert);

    /**
     * @brief Lets the user close the dialog with Escape or a click outside it, default `true`.
     */
    Dialog dismissible(boolean dismissible);

    /**
     * @brief Sets the component that gets the focus when the dialog opens; `null` uses the first focusable one.
     */
    Dialog initialFocus(JComponent component);

    /**
     * @brief Sets the handler called after the user dismissed the dialog; `null` clears it.
     * It is not called by `close()`.
     */
    Dialog onClose(Consumer<DialogCloseReason> handler);

    /**
     * @brief Shows the dialog and returns at once; does nothing when it is already open.
     * @raise IllegalStateException when the owner is not in a window
     */
    Dialog open();

    /**
     * @brief Closes the dialog; does nothing when it is already closed.
     */
    void close();

    /**
     * @brief Returns whether the dialog is open.
     */
    boolean isOpen();
}
