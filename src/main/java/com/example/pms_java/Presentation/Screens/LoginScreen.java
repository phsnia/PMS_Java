package com.example.pms_java.Presentation.Screens;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.Layout.BoxColor;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.function.Consumer;
import java.util.regex.Pattern;

/**
 * @brief Minimal login form.
 * Authentication is delegated through `onSubmit`; this screen only owns the fields and
 * validation.
 */
public final class LoginScreen extends JPanel {
    /**
     * @brief Values submitted by the form.
     * @param email trimmed email address
     * @param password password as typed
     */
    public record Credentials(String email, String password) {
    }

    private static final Pattern EMAIL =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final SwingTextField email;
    private final SwingTextField password;
    private final JLabel error;
    private Consumer<Credentials> submitHandler;

    /**
     * @brief Creates the form.
     */
    public LoginScreen(UI ui) {
        setLayout(new GridBagLayout());
        setOpaque(false);

        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.TITLE_FONT);
        JLabel subtitle = new JLabel("Sign in to manage your hotel");
        subtitle.setForeground(Theme.mutedText());

        email = ui.textfield().label("Email").placeholder("you@example.com").fullWidth(true);
        password = ui.textfield().label("Password").placeholder("Password").password(true)
                .fullWidth(true);
        email.onSubmit(value -> password.focus());
        password.onSubmit(value -> submit());

        error = new JLabel(" ");
        error.setForeground(Theme.danger());

        JButton login = new JButton("Sign in");
        login.setBackground(Theme.accent());
        login.setForeground(Color.WHITE);
        login.setFont(Theme.FONT_BOLD);
        login.addActionListener(e -> submit());

        JLabel hint = new JLabel("Demo: any valid email and a 4+ character password",
                SwingConstants.CENTER);
        hint.setForeground(Theme.mutedText());
        hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 11f));

        JPanel header = ui.stack().gap(4).add(title, subtitle).peer();
        JPanel fields = ui.stack().gap(Theme.GAP).add(email.peer(), password.peer()).peer();
        JPanel actions = ui.grid().gap(Theme.GAP).add(login, 12).add(error, 12).peer();
        JPanel form = ui.stack().gap(12).add(fields, actions, ui.row().grow(hint).peer()).peer();
        add(ui.box(ui.stack().gap(24).add(header, form).peer())
                .padding(28, 32).color(BoxColor.SURFACE).border(true).peer());
    }

    /**
     * @brief Sets the handler called with the credentials once they pass validation.
     * The form only checks the email format and a password length of at least 4 characters.
     */
    public LoginScreen onSubmit(Consumer<Credentials> handler) {
        this.submitHandler = handler;
        return this;
    }

    private void submit() {
        email.setError(null);
        password.setError(null);
        error.setText(" ");

        String mail = email.text().trim();
        String pass = password.text();

        if (mail.isEmpty() || !EMAIL.matcher(mail).matches()) {
            email.setError("Enter a valid email address");
            error.setText("Enter a valid email address.");
            email.focus();
            return;
        }
        if (pass.length() < 4) {
            password.setError("At least 4 characters");
            error.setText("Password must be at least 4 characters.");
            password.focus();
            return;
        }
        if (submitHandler != null) {
            submitHandler.accept(new Credentials(mail, pass));
        }
    }
}
