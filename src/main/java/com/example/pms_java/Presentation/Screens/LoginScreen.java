package com.example.pms_java.Presentation.Screens;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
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

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.surface());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.border()),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));

        JLabel title = new JLabel("Welcome back");
        title.setFont(Theme.TITLE_FONT);
        JLabel subtitle = new JLabel("Sign in to manage your hotel");
        subtitle.setForeground(Theme.mutedText());

        email = ui.textfield().label("Email").placeholder("you@example.com");
        password = ui.textfield().label("Password").placeholder("Password").password(true);
        email.onSubmit(value -> password.focus());
        password.onSubmit(value -> submit());

        error = new JLabel(" ");
        error.setForeground(Theme.danger());

        JButton login = new JButton("Sign in");
        login.setBackground(Theme.accent());
        login.setForeground(Color.WHITE);
        login.setFont(Theme.FONT_BOLD);
        login.addActionListener(e -> submit());

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.LINE_START;
        c.insets = new Insets(0, 0, 4, 0);
        card.add(title, c);

        c.gridy = 1;
        c.insets = new Insets(0, 0, 20, 0);
        card.add(subtitle, c);

        addField(card, email.peer(), 2);
        addField(card, password.peer(), 3);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(8, 0, 0, 0);
        card.add(login, c);

        c.gridy = 5;
        c.insets = new Insets(8, 0, 0, 0);
        card.add(error, c);

        JLabel hint = new JLabel("Demo: any valid email and a 4+ character password",
                SwingConstants.CENTER);
        hint.setForeground(Theme.mutedText());
        hint.setFont(hint.getFont().deriveFont(Font.PLAIN, 11f));
        c.gridy = 6;
        c.insets = new Insets(12, 0, 0, 0);
        card.add(hint, c);

        add(card);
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

    private static void addField(JPanel card, java.awt.Component input, int row) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = row;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        card.add(input, c);
    }
}
