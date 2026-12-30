package com.example.pms_java.Presentation.Components.TextField;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JPasswordField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SwingTextFieldTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void defaultsAndBasicProperties() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField();

            assertThat(field.text()).isEmpty();
            assertThat(field.label()).isEmpty();
            assertThat(field.placeholder()).isEmpty();
            assertThat(field.helperText()).isEmpty();
            assertThat(field.isRequired()).isFalse();
            assertThat(field.variant()).isEqualTo(TextFieldVariant.OUTLINED);
            assertThat(field.size()).isEqualTo(TextFieldSize.MEDIUM);
            assertThat(field.isFullWidth()).isFalse();
            assertThat(field.isError()).isFalse();
            assertThat(field.isReadOnly()).isFalse();
            assertThat(field.isEnabled()).isTrue();
            assertThat(field.isPassword()).isFalse();
            assertThat(field.isMultiline()).isFalse();
            assertThat(field.rows()).isEqualTo(3);
            assertThat(field.peer()).isNotNull();

            field.text("Hello").label("Name").placeholder("Your name").required(true)
                    .variant(TextFieldVariant.FILLED).size(TextFieldSize.SMALL)
                    .fullWidth(true).readOnly(true);
            assertThat(field.text()).isEqualTo("Hello");
            assertThat(field.label()).isEqualTo("Name");
            assertThat(field.placeholder()).isEqualTo("Your name");
            assertThat(field.isRequired()).isTrue();
            assertThat(field.variant()).isEqualTo(TextFieldVariant.FILLED);
            assertThat(field.size()).isEqualTo(TextFieldSize.SMALL);
            assertThat(field.isFullWidth()).isTrue();
            assertThat(field.isReadOnly()).isTrue();
            assertThat(field.inputField().isEditable()).isFalse();

            field.clear();
            assertThat(field.text()).isEmpty();
            field.text(null);
            assertThat(field.text()).isEmpty();
        });
    }

    @Test
    void placeholderNeverBecomesTheValue() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField().placeholder("Email");
            assertThat(field.text()).isEmpty();
            field.text("user@example.com");
            assertThat(field.text()).isEqualTo("user@example.com");
            field.clear();
            assertThat(field.text()).isEmpty();
        });
    }

    @Test
    void maxLengthFiltersProgrammaticAndTypedText() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField().maxLength(5);
            field.text("abcdefgh");
            assertThat(field.text()).isEqualTo("abcde");

            field.clear();
            try {
                field.inputField().getDocument().insertString(0, "1234567", null);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            assertThat(field.text()).isEqualTo("12345");

            assertThatThrownBy(() -> field.maxLength(-1))
                    .isInstanceOf(IllegalArgumentException.class);
        });
    }

    @Test
    void passwordFlagTogglesEchoCharacter() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField();
            JPasswordField input = field.inputField();

            field.password(true);
            assertThat(field.isPassword()).isTrue();
            assertThat(input.getEchoChar()).isEqualTo('\u2022');

            field.password(false);
            assertThat(field.isPassword()).isFalse();
            assertThat(input.getEchoChar()).isEqualTo((char) 0);
        });
    }

    @Test
    void labelStaysCenteredUntilTextOrMultiline() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField().label("Email");
            assertThat(field.isLabelFloating()).isFalse();

            field.text("user@example.com");
            assertThat(field.isLabelFloating()).isTrue();

            field.clear();
            assertThat(field.isLabelFloating()).isFalse();

            field.multiline(true);
            assertThat(field.isLabelFloating()).isTrue();

            field.multiline(false);
            assertThat(field.isLabelFloating()).isFalse();
        });
    }

    @Test
    void constructorKeepsNewlinesWhenSwitchedToMultiline() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField("One\nTwo");
            assertThat(field.text()).isEqualTo("One Two");

            field.multiline(true);
            assertThat(field.text()).isEqualTo("One\nTwo");
        });
    }

    @Test
    void multilineSwitchesInputKeepsTextAndFiresChange() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField("Hello");
            List<String> changes = new ArrayList<>();
            field.onChange(changes::add);

            field.multiline(true).text("One\nTwo");
            assertThat(field.isMultiline()).isTrue();
            assertThat(field.text()).isEqualTo("One\nTwo");
            assertThat(field.textArea().isVisible()).isTrue();
            assertThat(field.inputField().isVisible()).isFalse();
            assertThat(field.textArea().getLineWrap()).isTrue();
            assertThat(changes).containsExactly("One\nTwo");

            field.text("Three\nFour");
            assertThat(field.text()).isEqualTo("Three\nFour");
            assertThat(changes).containsExactly("One\nTwo", "Three\nFour");

            try {
                field.textArea().getDocument().insertString(
                        field.textArea().getDocument().getLength(), "\nFive", null);
            } catch (Exception ex) {
                throw new RuntimeException(ex);
            }
            assertThat(field.text()).isEqualTo("Three\nFour\nFive");
            assertThat(changes).containsExactly(
                    "One\nTwo", "Three\nFour", "Three\nFour\nFive");

            field.multiline(false);
            assertThat(field.isMultiline()).isFalse();
            assertThat(field.text()).isEqualTo("Three Four Five");
            assertThat(field.inputField().isVisible()).isTrue();
            assertThat(field.textArea().isVisible()).isFalse();
            assertThat(changes).hasSize(3);
        });
    }

    @Test
    void multilineRowsChangeHeightAndRespectMaxLength() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField().label("Notes").multiline(true);
            int defaultHeight = field.peer().getPreferredSize().height;
            assertThat(defaultHeight).isGreaterThan(56);

            field.rows(2);
            int twoRows = field.peer().getPreferredSize().height;
            field.rows(6);
            int sixRows = field.peer().getPreferredSize().height;
            assertThat(twoRows).isLessThan(defaultHeight);
            assertThat(sixRows).isGreaterThan(defaultHeight);

            assertThatThrownBy(() -> field.rows(0))
                    .isInstanceOf(IllegalArgumentException.class);

            field.rows(3).maxLength(5).text("123456789");
            assertThat(field.text()).isEqualTo("12345");
        });
    }

    @Test
    void multilineAutoRowsGrowWithContentBetweenMinAndMax() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField().label("Notes")
                    .multiline(true).minRows(2).maxRows(4);
            int twoRows = field.peer().getPreferredSize().height;

            field.text("a\nb\nc");
            int threeRows = field.peer().getPreferredSize().height;
            assertThat(threeRows).isGreaterThan(twoRows);

            field.text("a\nb\nc\nd\ne\nf\ng");
            int clamped = field.peer().getPreferredSize().height;
            assertThat(clamped).isGreaterThan(threeRows);

            field.text("x\ny\nz\nw\nv\nu\nt\ns");
            assertThat(field.peer().getPreferredSize().height).isEqualTo(clamped);

            field.text("only one line");
            assertThat(field.peer().getPreferredSize().height).isEqualTo(twoRows);

            SwingTextField fixedFour = new SwingTextField().label("Notes")
                    .multiline(true).minRows(4).maxRows(4);
            assertThat(clamped).isEqualTo(fixedFour.peer().getPreferredSize().height);

            assertThatThrownBy(() -> field.minRows(-1))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> field.maxRows(-1))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThatThrownBy(() -> field.minRows(5))
                    .isInstanceOf(IllegalArgumentException.class);
        });
    }

    @Test
    void changeAndSubmitCallbacksReceiveTheValue() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField();
            List<String> changes = new ArrayList<>();
            List<String> submits = new ArrayList<>();

            field.onChange(changes::add).onSubmit(submits::add);
            field.text("hello");
            field.inputField().postActionEvent();

            assertThat(changes).contains("hello");
            assertThat(submits).containsExactly("hello");

            field.onChange(null).onSubmit(null);
            field.text("ignored");
            field.inputField().postActionEvent();
            assertThat(changes).containsExactly("hello");
            assertThat(submits).containsExactly("hello");
        });
    }

    @Test
    void errorHelperTextAndTooltipStayInSync() throws Exception {
        onEdt(() -> {
            SwingTextField field = new SwingTextField();

            field.setError("Required");
            assertThat(field.isError()).isTrue();
            assertThat(field.helperText()).isEqualTo("Required");
            assertThat(field.peer().getToolTipText()).isEqualTo("Required");

            field.error(false);
            assertThat(field.isError()).isFalse();
            assertThat(field.helperText()).isEqualTo("Required");
            assertThat(field.peer().getToolTipText()).isNull();

            field.error(true).helperText("Still wrong");
            assertThat(field.peer().getToolTipText()).isEqualTo("Still wrong");

            field.setError(" ");
            assertThat(field.isError()).isFalse();
            assertThat(field.helperText()).isEmpty();
            assertThat(field.peer().getToolTipText()).isNull();
        });
    }

    @Test
    void sizesVariantsAndFullWidthAffectPreferredSize() throws Exception {
        onEdt(() -> {
            SwingTextField medium = new SwingTextField();
            assertThat(medium.peer().getPreferredSize().height).isEqualTo(56);
            assertThat(medium.peer().getPreferredSize().width).isEqualTo(320);

            medium.size(TextFieldSize.SMALL);
            assertThat(medium.peer().getPreferredSize().height).isEqualTo(40);

            medium.helperText("Helper line");
            assertThat(medium.peer().getPreferredSize().height).isEqualTo(60);

            assertThat(medium.peer().getMaximumSize().width).isEqualTo(320);
            medium.fullWidth(true);
            assertThat(medium.peer().getMaximumSize().width).isGreaterThan(10_000);

            SwingTextField longLabel = new SwingTextField()
                    .label("A very long field label that should certainly exceed the default width")
                    .required(true);
            assertThat(longLabel.peer().getPreferredSize().width).isGreaterThan(320);
        });
    }

    @Test
    void paintsThemeColorsAndUpdatesAfterThemeSwitch() throws Exception {
        onEdt(() -> {
            SwingTextField outlined = new SwingTextField("Value").label("Outlined");
            int height = outlined.peer().getPreferredSize().height;
            assertThat(paintPixel(outlined.peer(), 10, height - 6))
                    .isEqualTo(Theme.surface());

            SwingTextField filled = new SwingTextField("Value").label("Filled")
                    .variant(TextFieldVariant.FILLED);
            assertThat(paintPixel(filled.peer(), 5, 5)).isEqualTo(Theme.tableHeader());

            SwingTextField disabled = new SwingTextField("Value").setEnabled(false);
            assertThat(disabled.peer().isEnabled()).isFalse();
            assertThat(disabled.peer().getForeground()).isEqualTo(Theme.mutedText());
            assertThat(disabled.peer().getBackground()).isEqualTo(Theme.surface());

            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(outlined.peer());
            Theme.refresh(filled.peer());

            assertThat(outlined.peer().getBackground())
                    .isEqualTo(TokyoNightTheme.PALETTE.surface());
            assertThat(outlined.peer().getForeground())
                    .isEqualTo(TokyoNightTheme.PALETTE.text());
            assertThat(outlined.inputField().getForeground())
                    .isEqualTo(TokyoNightTheme.PALETTE.text());
            assertThat(paintPixel(outlined.peer(), 10, height - 6))
                    .isEqualTo(TokyoNightTheme.PALETTE.surface());
            assertThat(paintPixel(filled.peer(), 5, 5))
                    .isEqualTo(TokyoNightTheme.PALETTE.tableHeader());
        });
    }

    private static Color paintPixel(Component component, int x, int y) {
        component.setSize(component.getPreferredSize());
        BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        try {
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, image.getWidth(), image.getHeight());
            component.paint(g);
        } finally {
            g.dispose();
        }
        return new Color(image.getRGB(x, y));
    }

    private static void onEdt(Runnable action) {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }
}
