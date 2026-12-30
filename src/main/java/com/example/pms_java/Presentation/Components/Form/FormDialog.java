package com.example.pms_java.Presentation.Components.Form;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.DropMenu.DropMenu;
import com.example.pms_java.Presentation.Components.TextField.TextField;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * @brief Small modal form builder.
 * Field rows are added with a label and a component (usually a `TextField` or `DropMenu`); the
 * dialog handles layout, validation messages, and OK/Cancel.
 * @param <T> value produced when the user confirms
 */
public final class FormDialog<T> {
    private final Window owner;
    private final String title;
    private final JPanel rows = new JPanel(new GridBagLayout());
    private final JLabel errorLabel = new JLabel(" ");
    private final List<JComponent> inputs = new ArrayList<>();

    private Supplier<String> validator;
    private Supplier<Optional<T>> resultSupplier;

    private FormDialog(Window owner, String title) {
        this.owner = owner;
        this.title = title;
    }

    /**
     * @brief Creates an empty form dialog.
     * @param owner window the dialog blocks and centers on
     * @param title dialog title
     */
    public static <T> FormDialog<T> create(Window owner, String title) {
        return new FormDialog<>(owner, title);
    }

    /**
     * @brief Adds a full-width `TextField`, which already carries its own label.
     */
    public FormDialog<T> addText(TextField<? extends JComponent> input) {
        JComponent peer = input.peer();
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = inputs.size();
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        rows.add(peer, c);
        inputs.add(peer);
        return this;
    }

    /**
     * @brief Adds a labelled drop-down row.
     */
    public FormDialog<T> addDrop(String label, DropMenu<? extends JComponent> input) {
        return addField(label, input.peer());
    }

    /**
     * @brief Adds a labelled row with any component.
     */
    public FormDialog<T> addField(String label, JComponent input) {
        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.gridy = inputs.size();
        left.anchor = GridBagConstraints.LINE_END;
        left.insets = new Insets(4, 0, 4, 8);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.gridy = inputs.size();
        right.weightx = 1;
        right.fill = GridBagConstraints.HORIZONTAL;
        right.insets = new Insets(4, 0, 4, 0);

        rows.add(new JLabel(label), left);
        rows.add(input, right);
        inputs.add(input);
        return this;
    }

    /**
     * @brief Sets the check that runs when the user presses OK.
     * @param validator returns an error message, or `null`/blank when the form is valid
     */
    public FormDialog<T> validate(Supplier<String> validator) {
        this.validator = validator;
        return this;
    }

    /**
     * @brief Builds the result when the user confirms; empty keeps the dialog open.
     */
    public FormDialog<T> result(Supplier<Optional<T>> resultSupplier) {
        this.resultSupplier = resultSupplier;
        return this;
    }

    /**
     * @brief Shows the dialog and blocks until it closes.
     * @return the confirmed value, or empty when the user cancelled
     */
    public Optional<T> show() {
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(rows, BorderLayout.CENTER);

        errorLabel.setForeground(Theme.danger());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(errorLabel, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton cancel = new JButton("Cancel");
        JButton ok = new JButton("OK");
        buttons.add(cancel);
        buttons.add(ok);
        bottom.add(buttons, BorderLayout.EAST);
        content.add(bottom, BorderLayout.SOUTH);

        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(ok);

        AtomicReference<Optional<T>> result = new AtomicReference<>(Optional.empty());

        ok.addActionListener(e -> {
            errorLabel.setText(" ");
            String error = validator == null ? null : validator.get();
            if (error != null && !error.isBlank()) {
                errorLabel.setText(error);
                return;
            }
            Optional<T> produced = resultSupplier == null
                    ? Optional.empty()
                    : resultSupplier.get();
            if (produced != null && produced.isPresent()) {
                result.set(produced);
                dialog.dispose();
            } else if (resultSupplier != null) {
                errorLabel.setText("Please check the form values.");
            }
        });
        cancel.addActionListener(e -> dialog.dispose());

        dialog.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "cancel");
        dialog.getRootPane().getActionMap().put("cancel", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dialog.dispose();
            }
        });

        dialog.pack();
        dialog.setMinimumSize(new Dimension(320, dialog.getHeight()));
        dialog.setLocationRelativeTo(owner);
        if (!inputs.isEmpty()) {
            SwingUtilities.invokeLater(inputs.get(0)::requestFocusInWindow);
        }
        dialog.setVisible(true);
        return result.get();
    }
}
