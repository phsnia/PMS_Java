package com.example.pms_java.Presentation.Components.Input;

import com.example.pms_java.Presentation.Components.Checkbox.CheckboxColor;
import com.example.pms_java.Presentation.Components.Checkbox.CheckboxSize;
import com.example.pms_java.Presentation.Components.Checkbox.SwingCheckbox;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.JToggleButton;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class SwingCheckboxTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void defaultsAndProgrammaticStateDoNotFireChange() throws Exception {
        onEdt(() -> {
            List<Boolean> changes = new ArrayList<>();
            SwingCheckbox checkbox = new SwingCheckbox("Accept").onChange(changes::add);

            assertThat(checkbox.checked()).isFalse();
            assertThat(checkbox.isIndeterminate()).isFalse();
            assertThat(checkbox.label()).isEqualTo("Accept");
            assertThat(checkbox.isRequired()).isFalse();
            assertThat(checkbox.color()).isEqualTo(CheckboxColor.PRIMARY);
            assertThat(checkbox.size()).isEqualTo(CheckboxSize.MEDIUM);
            assertThat(checkbox.isEnabled()).isTrue();

            checkbox.checked(true).indeterminate(true).required(true);
            assertThat(checkbox.checked()).isTrue();
            assertThat(checkbox.isIndeterminate()).isTrue();
            assertThat(checkbox.isRequired()).isTrue();
            assertThat(changes).isEmpty();
        });
    }

    @Test
    void clickingTogglesFiresOnChangeAndClearsIndeterminate() throws Exception {
        onEdt(() -> {
            List<Boolean> changes = new ArrayList<>();
            SwingCheckbox checkbox = new SwingCheckbox("Accept").onChange(changes::add);
            JToggleButton peer = checkbox.peer();

            peer.doClick();
            assertThat(checkbox.checked()).isTrue();
            assertThat(changes).containsExactly(true);

            peer.doClick();
            assertThat(checkbox.checked()).isFalse();
            assertThat(changes).containsExactly(true, false);

            checkbox.indeterminate(true).checked(false).onChange(changes::add);
            peer.doClick();
            assertThat(checkbox.isIndeterminate()).isFalse();
            assertThat(checkbox.checked()).isTrue();
            assertThat(changes).containsExactly(true, false, true);

            checkbox.onChange(null).setEnabled(false);
            peer.doClick();
            assertThat(checkbox.checked()).isTrue();
            assertThat(changes).hasSize(3);
        });
    }

    @Test
    void labelRequiredAndSizeAffectPreferredSize() throws Exception {
        onEdt(() -> {
            SwingCheckbox plain = new SwingCheckbox();
            assertThat(plain.peer().getPreferredSize().width).isEqualTo(24);
            assertThat(plain.peer().getPreferredSize().height).isEqualTo(24);

            SwingCheckbox small = new SwingCheckbox("Small").size(CheckboxSize.SMALL);
            assertThat(small.peer().getPreferredSize().height).isEqualTo(20);

            SwingCheckbox labeled = new SwingCheckbox("Accept");
            SwingCheckbox required = new SwingCheckbox("Accept").required(true);
            assertThat(labeled.peer().getPreferredSize().width).isGreaterThan(24);
            assertThat(required.peer().getPreferredSize().width)
                    .isGreaterThan(labeled.peer().getPreferredSize().width);
        });
    }

    @Test
    void customIconsArePaintedForTheirStates() throws Exception {
        onEdt(() -> {
            CountingIcon unchecked = new CountingIcon(12);
            CountingIcon checked = new CountingIcon(12);
            CountingIcon indeterminate = new CountingIcon(12);
            SwingCheckbox checkbox = new SwingCheckbox().icon(unchecked)
                    .checkedIcon(checked).indeterminateIcon(indeterminate);

            render(checkbox.peer());
            assertThat(unchecked.paints).hasValue(1);
            assertThat(checked.paints).hasValue(0);

            checkbox.checked(true);
            render(checkbox.peer());
            assertThat(unchecked.paints).hasValue(1);
            assertThat(checked.paints).hasValue(1);

            checkbox.indeterminate(true);
            render(checkbox.peer());
            assertThat(indeterminate.paints).hasValue(1);
        });
    }

    @Test
    void paintsThemeColorsAndUpdatesAfterThemeSwitch() throws Exception {
        onEdt(() -> {
            SwingCheckbox checked = new SwingCheckbox().checked(true);
            assertThat(paintFill(checked.peer())).isEqualTo(Theme.accent());

            SwingCheckbox error = new SwingCheckbox().checked(true).color(CheckboxColor.ERROR);
            assertThat(paintFill(error.peer())).isEqualTo(Theme.danger());

            SwingCheckbox secondary = new SwingCheckbox().checked(true)
                    .color(CheckboxColor.SECONDARY);
            assertThat(paintFill(secondary.peer())).isEqualTo(Theme.mutedText());

            SwingCheckbox disabled = new SwingCheckbox().checked(true).setEnabled(false);
            assertThat(disabled.peer().getForeground()).isEqualTo(Theme.mutedText());
            assertThat(paintFill(disabled.peer())).isEqualTo(Theme.border());

            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(checked.peer());
            assertThat(checked.peer().getBackground()).isEqualTo(TokyoNightTheme.PALETTE.background());
            assertThat(checked.peer().getForeground()).isEqualTo(TokyoNightTheme.PALETTE.text());
            assertThat(paintFill(checked.peer())).isEqualTo(TokyoNightTheme.PALETTE.accent());
        });
    }

    private static Color paintFill(Component component) {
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
        return new Color(image.getRGB(5, 8));
    }

    private static void render(Component component) {
        component.setSize(component.getPreferredSize());
        BufferedImage image = new BufferedImage(component.getWidth(), component.getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics g = image.getGraphics();
        try {
            component.paint(g);
        } finally {
            g.dispose();
        }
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

    private static final class CountingIcon implements Icon {
        private final int size;
        private final AtomicInteger paints = new AtomicInteger();

        private CountingIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            paints.incrementAndGet();
            g.setColor(Color.MAGENTA);
            g.fillRect(x, y, size, size);
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
