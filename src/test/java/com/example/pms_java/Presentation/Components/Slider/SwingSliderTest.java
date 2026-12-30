package com.example.pms_java.Presentation.Components.Slider;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class SwingSliderTest {

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(() -> ThemeManager.setTheme("ant"));
    }

    @Test
    void valuesStayInsideTheBounds() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider();
            assertThat(slider.value()).isZero();
            assertThat(slider.value(150).value()).isEqualTo(100);
            assertThat(slider.value(80).bounds(0, 50).value()).isEqualTo(50);
            assertThat(slider.value(33.3).value()).as("code is not rounded").isEqualTo(33.3);
            assertThat(slider.values(70, 20).values()).containsExactly(20.0, 50.0);
            assertThat(slider.isRange()).isTrue();
            assertThat(slider.value(5).isRange()).isFalse();

            assertThatIllegalArgumentException().isThrownBy(() -> slider.bounds(5, 5));
            assertThatIllegalArgumentException().isThrownBy(() -> slider.value(Double.NaN));
            assertThatIllegalArgumentException().isThrownBy(() -> slider.step(0));
            assertThat(slider.max()).isEqualTo(50);
            assertThat(slider.value()).isEqualTo(5);
        });
    }

    @Test
    void keysMoveByStepWithoutFloatingPointNoise() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().bounds(0, 1).step(0.1);
            key(slider, 0, "RIGHT", "UP", "RIGHT");
            assertThat(slider.value()).isEqualTo(0.3);
            key(slider, 0, "LEFT");
            assertThat(slider.value()).isEqualTo(0.2);

            slider.bounds(0, 100).step(1).value(30);
            key(slider, 0, "PAGE_UP");
            assertThat(slider.value()).isEqualTo(40);
            key(slider, 0, "shift LEFT", "PAGE_DOWN", "DOWN");
            assertThat(slider.value()).isEqualTo(19);
            key(slider, 0, "END");
            assertThat(slider.value()).isEqualTo(100);
            key(slider, 0, "RIGHT", "HOME");
            assertThat(slider.value()).isZero();
        });
    }

    @Test
    void theMaximumIsReachableWhenItIsNotOnAStep() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().bounds(0, 95).step(10).value(90);
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).isEqualTo(95);
            key(slider, 0, "LEFT");
            assertThat(slider.value()).isEqualTo(90);

            layOut(slider);
            drag(slider, 90, 200);
            assertThat(slider.value()).isEqualTo(95);
        });
    }

    @Test
    void onlyMarkedValuesCanBeSelected() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().marksOnly(true);
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).as("no marks yet").isEqualTo(1);

            slider.marks(new SliderMark(0, "0°C"), new SliderMark(20), new SliderMark(37), new SliderMark(100),
                    new SliderMark(500)).value(0);
            layOut(slider);
            drag(slider, 30, 30);
            assertThat(slider.value()).isEqualTo(37);
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).isEqualTo(100);
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).isEqualTo(100);
            key(slider, 0, "LEFT", "LEFT");
            assertThat(slider.value()).isEqualTo(20);
        });
    }

    @Test
    void draggingReportsEveryValueAndCommitsOnce() throws Exception {
        invokeAndWait(() -> {
            List<List<Double>> changes = new ArrayList<>();
            List<List<Double>> commits = new ArrayList<>();
            SwingSlider slider = new SwingSlider().step(10)
                    .onChange(changes::add).onChangeCommitted(commits::add).value(10);
            layOut(slider);
            assertThat(changes).isEmpty();

            drag(slider, 10, 12, 21, 22, 34);
            assertThat(changes).containsExactly(List.of(20.0), List.of(30.0));
            assertThat(commits).containsExactly(List.of(30.0));

            drag(slider, 31, 31);
            assertThat(changes).as("a press on the thumb changes nothing").hasSize(2);
            assertThat(commits).hasSize(1);

            drag(slider, 30, 400, 60, 50);
            assertThat(changes).endsWith(List.of(100.0), List.of(60.0), List.of(50.0));

            slider.setEnabled(false);
            drag(slider, 80, 90);
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).isEqualTo(50);
            assertThat(commits).hasSize(2);
        });
    }

    @Test
    void rangeThumbsSwapWhenTheyCross() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().values(20, 40);
            layOut(slider);
            drag(slider, 20, 60);
            assertThat(slider.values()).containsExactly(40.0, 60.0);
            drag(slider, 40, 80, 70);
            assertThat(slider.values()).as("the drag continues with the end thumb").containsExactly(60.0, 70.0);
            drag(slider, 95, 95);
            assertThat(slider.values()).as("the track moves the nearest thumb").containsExactly(60.0, 95.0);

            slider.values(100, 100);
            drag(slider, 100, 30);
            assertThat(slider.values()).containsExactly(30.0, 100.0);
        });
    }

    @Test
    void verticalSliderGrowsUpwards() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().orientation(SliderOrientation.VERTICAL).value(30);
            layOut(slider);
            assertThat(slider.positionOf(80)).isLessThan(slider.positionOf(30));
            drag(slider, 30, 80);
            assertThat(slider.value()).isEqualTo(80);
        });
    }

    @Test
    void thumbsDescribeThemselves() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().bounds(10, 50).values(20, 40).accessibleName("Price");
            AccessibleContext end = slider.peer().getComponent(1).getAccessibleContext();
            assertThat(end.getAccessibleName()).isEqualTo("Price, end");
            assertThat(end.getAccessibleRole()).isEqualTo(AccessibleRole.SLIDER);
            assertThat(end.getAccessibleValue().getCurrentAccessibleValue()).isEqualTo(40.0);
            assertThat(end.getAccessibleValue().getMinimumAccessibleValue()).isEqualTo(10.0);
            assertThat(end.getAccessibleValue().getMaximumAccessibleValue()).isEqualTo(50.0);
            assertThat(slider.peer().getComponent(1).isFocusable()).isTrue();
        });
    }

    @ParameterizedTest
    @EnumSource(SliderOrientation.class)
    void paintsTheSelectedPartAndKeepsEndLabelsVisible(SliderOrientation orientation) throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().orientation(orientation).value(50)
                    .marks(new SliderMark(0, "freezing"), new SliderMark(100, "boiling"));
            for (String theme : List.of("ant", "tokyo-night")) {
                ThemeManager.setTheme(theme);
                BufferedImage image = paint(slider);
                assertThat(colorAt(slider, image, 25)).isEqualTo(Theme.accent());
                assertThat(colorAt(slider, image, 50)).isEqualTo(Theme.accent());
                assertThat(colorAt(slider, image, 75)).isNotEqualTo(Theme.accent());
                for (int y = 0; y < image.getHeight(); y++) {
                    assertThat(image.getRGB(0, y)).as("clipped at the left").isEqualTo(Theme.surface().getRGB());
                    assertThat(image.getRGB(image.getWidth() - 1, y)).as("clipped at the right")
                            .isEqualTo(Theme.surface().getRGB());
                }
            }
        });
    }

    @Test
    void crowdedMarksAreNotDrawnAndTheWheelIsLeftToThePage() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().bounds(0, 1000).step(100);
            BufferedImage plain = paint(slider);
            assertThat(differs(plain, paint(slider.marks(true)))).isTrue();
            assertThat(differs(plain, paint(slider.step(1)))).isFalse();
            key(slider, 0, "RIGHT");
            assertThat(slider.value()).isEqualTo(1);
            assertThat(slider.peer().getMouseWheelListeners()).isEmpty();
        });
    }

    private static boolean differs(BufferedImage a, BufferedImage b) {
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void valueLabelReservesItsSpaceAndUsesTheFormat() throws Exception {
        invokeAndWait(() -> {
            SwingSlider slider = new SwingSlider().value(50);
            int plain = slider.peer().getPreferredSize().height;
            Dimension auto = slider.valueLabel(SliderValueLabel.AUTO).peer().getPreferredSize();
            assertThat(auto.height).isGreaterThan(plain);
            BufferedImage hidden = paint(slider);
            BufferedImage shown = paint(slider.valueLabel(SliderValueLabel.ON).valueLabelFormat(v -> v + "°C"));
            assertThat(slider.peer().getPreferredSize()).isEqualTo(auto);
            int x = (int) slider.positionOf(50);
            assertThat(hidden.getRGB(x, 5)).isEqualTo(Theme.surface().getRGB());
            assertThat(shown.getRGB(x, 5)).isEqualTo(Theme.text().getRGB());
        });
    }

    private static void key(SwingSlider slider, int thumb, String... keys) {
        JComponent component = (JComponent) slider.peer().getComponent(thumb);
        for (String key : keys) {
            component.getActionForKeyStroke(KeyStroke.getKeyStroke(key))
                    .actionPerformed(new ActionEvent(component, 0, null));
        }
    }

    /**
     * Presses at the first value, drags through the others and releases at the last one.
     */
    private static void drag(SwingSlider slider, double... path) {
        mouse(slider, MouseEvent.MOUSE_PRESSED, path[0]);
        for (int i = 1; i < path.length; i++) {
            mouse(slider, MouseEvent.MOUSE_DRAGGED, path[i]);
        }
        mouse(slider, MouseEvent.MOUSE_RELEASED, path[path.length - 1]);
    }

    private static void mouse(SwingSlider slider, int id, double value) {
        JComponent peer = slider.peer();
        int along = (int) Math.round(slider.positionOf(value));
        boolean vertical = peer.getHeight() > peer.getWidth();
        int across = (vertical ? peer.getWidth() : peer.getHeight()) / 2;
        peer.dispatchEvent(new MouseEvent(peer, id, 0, MouseEvent.BUTTON1_DOWN_MASK,
                vertical ? across : along, vertical ? along : across, 1, false, MouseEvent.BUTTON1));
    }

    /**
     * Gives the track at least four pixels per unit, so that every whole number can be hit.
     */
    private static void layOut(SwingSlider slider) {
        Dimension size = slider.peer().getPreferredSize();
        boolean vertical = size.height > size.width;
        slider.peer().setSize(vertical ? size.width : 500, vertical ? 500 : size.height);
        slider.peer().doLayout();
    }

    private static Color colorAt(SwingSlider slider, BufferedImage image, double value) {
        int along = (int) Math.round(slider.positionOf(value));
        JComponent thumb = (JComponent) slider.peer().getComponent(0);
        boolean vertical = image.getHeight() > image.getWidth();
        return new Color(vertical ? image.getRGB(thumb.getX() + thumb.getWidth() / 2, along)
                : image.getRGB(along, thumb.getY() + thumb.getHeight() / 2));
    }

    private static BufferedImage paint(SwingSlider slider) {
        layOut(slider);
        BufferedImage image = new BufferedImage(slider.peer().getWidth(), slider.peer().getHeight(),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Theme.surface());
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        slider.peer().paint(g);
        g.dispose();
        return image;
    }
}
