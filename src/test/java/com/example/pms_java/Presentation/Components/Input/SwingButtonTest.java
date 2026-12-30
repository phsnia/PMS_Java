package com.example.pms_java.Presentation.Components.Input;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import com.example.pms_java.Presentation.Components.Button.ButtonColor;
import com.example.pms_java.Presentation.Components.Button.ButtonSize;
import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.Icon;
import javax.swing.JButton;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicInteger;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class SwingButtonTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void defaultsMatchMaterialButtons() throws Exception {
        onEdt(() -> {
            SwingButton button = new SwingButton("Save");

            assertThat(button.text()).isEqualTo("Save");
            assertThat(button.variant()).isEqualTo(ButtonVariant.TEXT);
            assertThat(button.color()).isEqualTo(ButtonColor.PRIMARY);
            assertThat(button.size()).isEqualTo(ButtonSize.MEDIUM);
            assertThat(button.isEnabled()).isTrue();
            assertThat(button.isLoading()).isFalse();
            assertThat(button.isFullWidth()).isFalse();
            assertThat(button.peer().getText()).isEqualTo("Save");
        });
    }

    @Test
    void clickHandlerFiresOnlyWhenEnabledAndNotLoading() throws Exception {
        onEdt(() -> {
            AtomicInteger clicks = new AtomicInteger();
            SwingButton button = new SwingButton("Send").onClick(clicks::incrementAndGet);
            JButton peer = button.peer();

            peer.doClick();
            assertThat(clicks).hasValue(1);

            button.setEnabled(false);
            peer.doClick();
            assertThat(clicks).hasValue(1);

            button.setEnabled(true).loading(true);
            assertThat(button.isEnabled()).isFalse();
            peer.doClick();
            assertThat(clicks).hasValue(1);

            button.loading(false);
            assertThat(button.isEnabled()).isTrue();
            peer.doClick();
            assertThat(clicks).hasValue(2);

            button.onClick(null);
            peer.doClick();
            assertThat(clicks).hasValue(2);
        });
    }

    @Test
    void loadingPreservesConfiguredDisabledState() throws Exception {
        onEdt(() -> {
            SwingButton button = new SwingButton("Save").setEnabled(false).loading(true);
            assertThat(button.isLoading()).isTrue();
            assertThat(button.isEnabled()).isFalse();

            button.loading(false);
            assertThat(button.isLoading()).isFalse();
            assertThat(button.isEnabled()).isFalse();
        });
    }

    @Test
    void sizesAndIconsChangePreferredSizeAndFullWidthStretches() throws Exception {
        onEdt(() -> {
            SwingButton button = new SwingButton("Save");
            int mediumWidth = button.peer().getPreferredSize().width;
            int mediumHeight = button.peer().getPreferredSize().height;

            button.size(ButtonSize.SMALL);
            assertThat(button.peer().getPreferredSize().height).isEqualTo(30);
            button.size(ButtonSize.LARGE);
            assertThat(button.peer().getPreferredSize().height).isEqualTo(42);
            assertThat(button.peer().getPreferredSize().width).isGreaterThan(mediumWidth);
            button.size(ButtonSize.MEDIUM);
            assertThat(button.peer().getPreferredSize().height).isEqualTo(mediumHeight);

            Icon icon = new SquareIcon(8);
            int plain = button.peer().getPreferredSize().width;
            button.startIcon(icon);
            assertThat(button.peer().getPreferredSize().width).isGreaterThan(plain);
            button.endIcon(icon);
            assertThat(button.peer().getPreferredSize().width).isGreaterThan(plain + 8);
            assertThat(button.peer().getMaximumSize()).isEqualTo(button.peer().getPreferredSize());

            button.fullWidth(true);
            assertThat(button.isFullWidth()).isTrue();
            assertThat(button.peer().getMaximumSize().width).isGreaterThan(10_000);
        });
    }

    @Test
    void variantsPaintExpectedThemeColorsAndUpdateOnThemeSwitch() throws Exception {
        onEdt(() -> {
            SwingButton contained = new SwingButton("Contained")
                    .variant(ButtonVariant.CONTAINED).color(ButtonColor.PRIMARY);
            assertThat(paintCenter(contained.peer())).isEqualTo(Theme.accent());
            assertThat(contained.peer().getForeground()).isEqualTo(Theme.surface());

            SwingButton outlined = new SwingButton("Outlined")
                    .variant(ButtonVariant.OUTLINED).color(ButtonColor.ERROR);
            assertThat(paintCorner(outlined.peer())).isEqualTo(Color.WHITE);
            assertThat(outlined.peer().getForeground()).isEqualTo(Theme.danger());

            SwingButton text = new SwingButton("Text").variant(ButtonVariant.TEXT);
            assertThat(paintCorner(text.peer())).isEqualTo(Color.WHITE);

            SwingButton secondary = new SwingButton("Secondary")
                    .variant(ButtonVariant.CONTAINED).color(ButtonColor.SECONDARY);
            assertThat(paintCenter(secondary.peer())).isEqualTo(Theme.border());

            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(contained.peer());
            assertThat(contained.peer().getBackground())
                    .isEqualTo(TokyoNightTheme.PALETTE.accent());
            assertThat(paintCenter(contained.peer()))
                    .isEqualTo(TokyoNightTheme.PALETTE.accent());
            assertThat(contained.peer().getForeground())
                    .isEqualTo(TokyoNightTheme.PALETTE.surface());
        });
    }

    @Test
    void disabledButtonsUseMutedThemeColors() throws Exception {
        onEdt(() -> {
            SwingButton button = new SwingButton("Disabled")
                    .variant(ButtonVariant.CONTAINED).setEnabled(false);
            assertThat(button.peer().getBackground()).isEqualTo(Theme.border());
            assertThat(button.peer().getForeground()).isEqualTo(Theme.mutedText());
        });
    }

    private static Color paintCenter(Component component) {
        return paintPixel(component, 3, component.getPreferredSize().height / 2);
    }

    private static Color paintCorner(Component component) {
        return paintPixel(component, 2, 2);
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

    private static final class SquareIcon implements Icon {
        private final int size;

        private SquareIcon(int size) {
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            g.setColor(Color.DARK_GRAY);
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
