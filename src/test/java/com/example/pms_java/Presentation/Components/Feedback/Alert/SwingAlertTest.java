package com.example.pms_java.Presentation.Components.Feedback.Alert;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.ThemePalette;
import com.example.pms_java.Presentation.Components.Core.ThemeRegistry;
import com.example.pms_java.Presentation.Components.Feedback.WrappedText;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JButton;
import javax.swing.JComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class SwingAlertTest {
    private static final String LONG = "The order could not be saved because the connection was lost. ".repeat(6).trim();

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void startsAsSuccessAndRejectsMissingOptions() throws Exception {
        invokeAndWait(() -> {
            SwingAlert alert = new SwingAlert("Saved");
            assertThat(alert.severity()).isEqualTo(AlertSeverity.SUCCESS);
            assertThat(alert.variant()).isEqualTo(AlertVariant.STANDARD);
            assertThat(alert.message()).isEqualTo("Saved");
            assertThat(alert.title()).isEmpty();
            assertThatNullPointerException().isThrownBy(() -> alert.severity(null));
            assertThatNullPointerException().isThrownBy(() -> alert.variant(null));
        });
    }

    @Test
    void longMessagesWrapAndTheAlertGrows() throws Exception {
        invokeAndWait(() -> {
            SwingAlert alert = new SwingAlert("Short");
            layOut(alert, 300);
            int oneLine = alert.peer().getHeight();

            alert.message(LONG);
            layOut(alert, 300);
            assertThat(alert.peer().getHeight()).isGreaterThan(oneLine * 3);
            WrappedText text = text(alert, 1);
            assertThat(text.getHeight()).isGreaterThanOrEqualTo(text.heightFor(text.getWidth()));
            assertThat(text.getY() + text.getHeight()).isLessThanOrEqualTo(alert.peer().getHeight());

            layOut(alert, 600);
            int wide = alert.peer().getHeight();
            layOut(alert, 300);
            assertThat(wide).isLessThan(alert.peer().getHeight());
            assertThat(alert.peer().getMaximumSize().width).isGreaterThan(5000);
        });
    }

    @Test
    void textIsReadableInEverySeverityVariantAndTheme() throws Exception {
        invokeAndWait(() -> {
            for (ThemePalette theme : ThemeRegistry.all()) {
                ThemeManager.setTheme(theme.id());
                for (AlertSeverity severity : AlertSeverity.values()) {
                    for (AlertVariant variant : AlertVariant.values()) {
                        SwingAlert alert = new SwingAlert("x").severity(severity).variant(variant);
                        assertThat(contrast(alert.textColor(), alert.backgroundColor()))
                                .as("%s %s %s", theme.id(), severity, variant).isGreaterThanOrEqualTo(4.5);
                    }
                }
            }
        });
    }

    @Test
    void colorChangesWithoutTheIconAndFollowsTheTheme() throws Exception {
        invokeAndWait(() -> {
            SwingAlert alert = new SwingAlert("x").variant(AlertVariant.FILLED).color(AlertSeverity.WARNING);
            assertThat(alert.severity()).isEqualTo(AlertSeverity.SUCCESS);
            assertThat(paint(alert).getRGB(150, 3)).isEqualTo(Theme.warning().getRGB());
            ThemeManager.setTheme("tokyo-night");
            assertThat(paint(alert).getRGB(150, 3)).isEqualTo(Theme.warning().getRGB());
            assertThat(paint(alert.color(null)).getRGB(150, 3)).isEqualTo(Theme.success().getRGB());
        });
    }

    @Test
    void hiddenIconGivesItsSpaceToTheText() throws Exception {
        invokeAndWait(() -> {
            SwingAlert alert = new SwingAlert("x");
            layOut(alert, 300);
            int withIcon = text(alert, 1).getX();
            alert.showIcon(false);
            layOut(alert, 300);
            assertThat(text(alert, 1).getX()).isEqualTo(16).isLessThan(withIcon);
        });
    }

    @Test
    void closeButtonOnlyCallsTheHandlerAndGivesWayToAnAction() throws Exception {
        invokeAndWait(() -> {
            AtomicInteger closed = new AtomicInteger();
            SwingAlert alert = new SwingAlert("x");
            JButton close = Arrays.stream(alert.peer().getComponents())
                    .filter(JButton.class::isInstance).map(JButton.class::cast).findFirst().orElseThrow();
            assertThat(close.isVisible()).isFalse();

            alert.onClose(closed::incrementAndGet).closeText("Dismiss");
            assertThat(close.isVisible()).isTrue();
            assertThat(close.getAccessibleContext().getAccessibleName()).isEqualTo("Dismiss");
            close.doClick(0);
            assertThat(closed).hasValue(1);
            assertThat(alert.peer().isVisible()).isTrue();

            JButton undo = new JButton("Undo");
            alert.action(undo);
            assertThat(close.isVisible()).isFalse();
            layOut(alert, 300);
            assertThat(undo.getX() + undo.getWidth()).isEqualTo(300 - 16);
            assertThat(alert.action(null).peer().getComponents()).doesNotContain(undo);
            assertThat(close.isVisible()).isTrue();
        });
    }

    @Test
    void accessibleNameSaysTheSeverity() throws Exception {
        invokeAndWait(() -> {
            SwingAlert alert = new SwingAlert("Could not save").severity(AlertSeverity.ERROR).title("Order 12");
            AccessibleContext context = alert.peer().getAccessibleContext();
            assertThat(context.getAccessibleRole()).isEqualTo(AccessibleRole.ALERT);
            assertThat(context.getAccessibleName()).isEqualTo("Error: Order 12. Could not save");
        });
    }

    @Test
    void wrappingKeepsEveryCharacterOfLongWords() throws Exception {
        invokeAndWait(() -> {
            WrappedText text = new WrappedText(Theme.FONT, Theme::text);
            String word = "abcdefghij".repeat(20);
            text.text(word + "\n\nlast");
            int line = text.getFontMetrics(Theme.FONT).getHeight();
            assertThat(text.heightFor(100)).isGreaterThan(line * 8);
            assertThat(text.heightFor(5000)).isEqualTo(line * 3);
            assertThat(text.heightFor(0)).as("does not hang").isPositive();
        });
    }

    private static WrappedText text(SwingAlert alert, int index) {
        return (WrappedText) alert.peer().getComponent(index);
    }

    private static void layOut(SwingAlert alert, int width) {
        JComponent peer = alert.peer();
        peer.setSize(width, peer.getHeight());
        peer.setSize(width, peer.getPreferredSize().height);
        peer.doLayout();
        for (Component child : peer.getComponents()) {
            child.doLayout();
        }
    }

    private static double contrast(Color a, Color b) {
        double x = SwingAlert.luminance(a);
        double y = SwingAlert.luminance(b);
        return (Math.max(x, y) + 0.05) / (Math.min(x, y) + 0.05);
    }

    private static BufferedImage paint(SwingAlert alert) {
        layOut(alert, 300);
        BufferedImage image = new BufferedImage(300, alert.peer().getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        alert.peer().paint(g);
        g.dispose();
        return image;
    }
}
