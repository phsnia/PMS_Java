package com.example.pms_java.Presentation.Components.Switch;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.accessibility.AccessibleState;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.within;

class SwingSwitchTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(() -> ThemeManager.setTheme("ant"));
    }

    @Test
    void startsOffWithMuiDefaultsAndRejectsMissingOptions() throws Exception {
        invokeAndWait(() -> {
            SwingSwitch control = new SwingSwitch();
            assertThat(control.checked()).isFalse();
            assertThat(control.isEnabled()).isTrue();
            assertThat(control.isRequired()).isFalse();
            assertThat(control.label()).isEmpty();

            assertThatNullPointerException().isThrownBy(() -> control.color(null));
            assertThatNullPointerException().isThrownBy(() -> control.size(null));
            assertThatNullPointerException().isThrownBy(() -> control.labelPlacement(null));
            assertThat(control.color()).isEqualTo(SwitchColor.PRIMARY);
            assertThat(control.size()).isEqualTo(SwitchSize.MEDIUM);
            assertThat(control.labelPlacement()).isEqualTo(SwitchLabelPlacement.END);
        });
    }

    @Test
    void onlyTheUserFiresOnChange() throws Exception {
        invokeAndWait(() -> {
            List<Boolean> changes = new ArrayList<>();
            SwingSwitch control = new SwingSwitch("Wi-Fi").onChange(changes::add);

            control.checked(true).checked(false);
            assertThat(changes).isEmpty();

            control.peer().doClick(0);
            pressSpace(control.peer());
            assertThat(changes).containsExactly(true, false);

            control.setEnabled(false);
            control.peer().doClick(0);
            pressSpace(control.peer());
            assertThat(changes).hasSize(2);
            assertThat(control.checked()).isFalse();
        });
    }

    @Test
    void labelTakesTheChosenSideAndNamesTheControl() throws Exception {
        invokeAndWait(() -> {
            SwingSwitch control = new SwingSwitch("Label").checked(true);
            JToggleButton peer = control.peer();
            Dimension size = peer.getPreferredSize();
            assertThat(peer.getMaximumSize()).isEqualTo(size);
            assertThat(new SwingSwitch().peer().getPreferredSize().width).isLessThan(size.width);

            // The thumb is the only accent-colored part.
            assertThat(accentX(peer)).isLessThan(size.width / 2);
            control.labelPlacement(SwitchLabelPlacement.START);
            assertThat(accentX(peer)).isGreaterThan(size.width / 2);
            assertThat(control.required(true).peer().getPreferredSize().width).isGreaterThan(size.width);

            assertThat(peer.getAccessibleContext().getAccessibleName()).isEqualTo("Label");
            assertThat(peer.getAccessibleContext().getAccessibleStateSet().contains(AccessibleState.CHECKED)).isTrue();
            assertThat(control.accessibleName("Dark mode").peer().getAccessibleContext().getAccessibleName())
                    .isEqualTo("Dark mode");
        });
    }

    @Test
    void colorFollowsTheThemeAndTheOption() throws Exception {
        invokeAndWait(() -> {
            SwingSwitch control = new SwingSwitch().checked(true);
            assertThat(thumbColor(control)).isEqualTo(Theme.accent());
            ThemeManager.setTheme("tokyo-night");
            assertThat(thumbColor(control)).isEqualTo(Theme.accent());
            assertThat(thumbColor(control.color(SwitchColor.ERROR))).isEqualTo(Theme.danger());
            assertThat(thumbColor(control.setEnabled(false))).isNotEqualTo(Theme.danger());
        });
    }

    @Test
    void thumbSlidesAfterTheStateAndReversesWithoutJumping() throws Exception {
        invokeAndWait(() -> {
            SwingSwitch control = new SwingSwitch() {
                @Override
                boolean animated() {
                    return true;
                }
            };
            List<Boolean> changes = new ArrayList<>();
            control.onChange(changes::add).peer().doClick(0);
            assertThat(changes).containsExactly(true);
            assertThat(control.position()).isZero();

            control.advance(60);
            double halfway = control.position();
            assertThat(halfway).isBetween(0.05, 0.95);

            control.peer().doClick(0);
            control.advance(0);
            assertThat(control.position()).isCloseTo(halfway, within(1e-9));
            control.advance(500);
            assertThat(control.position()).isZero();
        });
    }

    @Test
    void stateSetBeforeShowingNeedsNoMotion() throws Exception {
        invokeAndWait(() -> assertThat(new SwingSwitch().checked(true).position()).isEqualTo(1));
    }

    private static void pressSpace(JToggleButton peer) {
        for (boolean released : new boolean[]{false, true}) {
            peer.getActionForKeyStroke(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, released))
                    .actionPerformed(new java.awt.event.ActionEvent(peer, 0, null));
        }
    }

    private static Color thumbColor(SwingSwitch control) {
        BufferedImage image = paint(control.peer());
        return new Color(image.getRGB(image.getWidth() * 7 / 10, image.getHeight() / 2));
    }

    private static int accentX(JToggleButton peer) {
        BufferedImage image = paint(peer);
        for (int x = 0; x < image.getWidth(); x++) {
            if (image.getRGB(x, image.getHeight() / 2) == Theme.accent().getRGB()) {
                return x;
            }
        }
        throw new AssertionError("no accent color");
    }

    private static BufferedImage paint(JToggleButton peer) {
        peer.setSize(peer.getPreferredSize());
        BufferedImage image = new BufferedImage(peer.getWidth(), peer.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        peer.paint(g);
        g.dispose();
        return image;
    }
}
