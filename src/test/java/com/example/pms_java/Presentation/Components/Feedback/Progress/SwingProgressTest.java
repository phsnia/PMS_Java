package com.example.pms_java.Presentation.Components.Feedback.Progress;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.swing.JComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

class SwingProgressTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void valuesStayInsideTheBounds() throws Exception {
        invokeAndWait(() -> {
            for (Progress<?> progress : new Progress<?>[]{new SwingCircularProgress(), new SwingLinearProgress()}) {
                assertThat(progress.value()).isZero();
                assertThat(progress.value(120).value()).isEqualTo(100);
                assertThat(progress.bounds(0, 8).value()).isEqualTo(8);
                assertThatIllegalArgumentException().isThrownBy(() -> progress.bounds(10, 10));
                assertThatIllegalArgumentException().isThrownBy(() -> progress.value(Double.NaN));
                assertThat(progress.max()).isEqualTo(8);
                assertThat(progress.value()).isEqualTo(8);
            }
            SwingCircularProgress circle = new SwingCircularProgress();
            assertThatIllegalArgumentException().isThrownBy(() -> circle.size(0));
            assertThatIllegalArgumentException().isThrownBy(() -> circle.thickness(0));
            assertThat(circle.peer().getPreferredSize().width).isEqualTo(40);
        });
    }

    @Test
    void linearFillsTheShareOfTheValue() throws Exception {
        invokeAndWait(() -> {
            SwingLinearProgress bar = new SwingLinearProgress().variant(LinearProgressVariant.DETERMINATE);
            bar.bounds(0, 8);
            assertThat(filled(paint(bar.peer()))).isZero();
            bar.value(2);
            assertThat(filled(paint(bar.peer()))).isEqualTo(50);
            bar.value(8);
            assertThat(filled(paint(bar.peer()))).isEqualTo(200);

            ThemeManager.setTheme("tokyo-night");
            bar.color(ProgressColor.SUCCESS);
            assertThat(new Color(paint(bar.peer()).getRGB(100, 1))).isEqualTo(Theme.success());
        });
    }

    @Test
    void bufferIsLighterAndNeverBehindTheValue() throws Exception {
        invokeAndWait(() -> {
            SwingLinearProgress bar = new SwingLinearProgress().variant(LinearProgressVariant.BUFFER).valueBuffer(60);
            bar.value(30);
            BufferedImage image = paint(bar.peer());
            assertThat(filled(image)).isEqualTo(60);
            Color light = new Color(image.getRGB(90, 1));
            assertThat(light).isNotEqualTo(Theme.accent()).isNotEqualTo(Color.WHITE);
            assertThat(new Color(image.getRGB(119, 1))).isEqualTo(light);
            assertThat(new Color(image.getRGB(124, 1))).as("between two dots").isEqualTo(Color.WHITE);

            bar.valueBuffer(10);
            assertThat(new Color(paint(bar.peer()).getRGB(64, 1))).isEqualTo(Color.WHITE);
        });
    }

    @Test
    void circleStartsAtTheTopAndCanShowItsTrack() throws Exception {
        invokeAndWait(() -> {
            SwingCircularProgress circle = new SwingCircularProgress().variant(CircularProgressVariant.DETERMINATE);
            circle.value(25);
            BufferedImage image = paint(circle.peer());
            // Points on the ring at 1:30 and 7:30.
            assertThat(new Color(image.getRGB(32, 7))).isEqualTo(Theme.accent());
            assertThat(new Color(image.getRGB(7, 32))).isEqualTo(Color.WHITE);

            image = paint(circle.showTrack(true).peer());
            assertThat(new Color(image.getRGB(7, 32))).isNotEqualTo(Color.WHITE).isNotEqualTo(Theme.accent());
        });
    }

    @Test
    void labelIsAPercentageUnlessFormatted() throws Exception {
        invokeAndWait(() -> {
            SwingLinearProgress bar = new SwingLinearProgress();
            bar.bounds(0, 8).value(2).showLabel(true);
            assertThat(bar.labelled()).as("unknown duration").isFalse();
            assertThat(bar.peer().getPreferredSize().height).isEqualTo(4);

            bar.variant(LinearProgressVariant.DETERMINATE);
            assertThat(bar.labelled()).isTrue();
            assertThat(bar.peer().getPreferredSize().height).isGreaterThan(10);
            assertThat(bar.label(2)).isEqualTo("25%");
            bar.labelFormat(value -> Math.round(value) + " of 8 files");
            assertThat(bar.label(2)).isEqualTo("2 of 8 files");
            assertThat(bar.peer().getAccessibleContext().getAccessibleDescription()).isEqualTo("2 of 8 files");
        });
    }

    @Test
    void movesToANewValueWithoutGoingBack() throws Exception {
        invokeAndWait(() -> {
            boolean[] animated = {false};
            SwingLinearProgress bar = new SwingLinearProgress() {
                @Override
                boolean animated() {
                    return animated[0];
                }
            };
            bar.variant(LinearProgressVariant.DETERMINATE).value(20);
            animated[0] = true;
            bar.value(40);
            assertThat(bar.value()).isEqualTo(40);
            assertThat(bar.shown()).isEqualTo(0.2);
            bar.advance(80);
            double halfway = bar.shown();
            assertThat(halfway).isStrictlyBetween(0.2, 0.4);

            bar.value(60);
            bar.advance(0);
            assertThat(bar.shown()).isCloseTo(halfway, within(1e-9));
            bar.advance(500);
            assertThat(bar.shown()).isEqualTo(0.6);
        });
    }

    @Test
    void assistiveTechnologyReadsTheValueOrTheBusyState() throws Exception {
        invokeAndWait(() -> {
            SwingLinearProgress bar = new SwingLinearProgress();
            bar.accessibleName("Import").value(40);
            AccessibleContext context = bar.peer().getAccessibleContext();
            assertThat(context.getAccessibleRole()).isEqualTo(AccessibleRole.PROGRESS_BAR);
            assertThat(context.getAccessibleName()).isEqualTo("Import");
            assertThat(context.getAccessibleValue()).isNull();
            assertThat(context.getAccessibleStateSet().contains(AccessibleState.BUSY)).isTrue();

            bar.variant(LinearProgressVariant.DETERMINATE);
            assertThat(context.getAccessibleValue().getCurrentAccessibleValue()).isEqualTo(40.0);
            assertThat(context.getAccessibleValue().getMinimumAccessibleValue()).isEqualTo(0.0);
            assertThat(context.getAccessibleValue().getMaximumAccessibleValue()).isEqualTo(100.0);
            assertThat(context.getAccessibleStateSet().contains(AccessibleState.BUSY)).isFalse();
        });
    }

    private static int filled(BufferedImage image) {
        int count = 0;
        for (int x = 0; x < image.getWidth(); x++) {
            if (image.getRGB(x, image.getHeight() / 2) == Theme.accent().getRGB()) {
                count++;
            }
        }
        return count;
    }

    private static BufferedImage paint(JComponent peer) {
        peer.setSize(peer.getPreferredSize());
        BufferedImage image = new BufferedImage(peer.getWidth(), peer.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        peer.paint(g);
        g.dispose();
        return image;
    }
}
