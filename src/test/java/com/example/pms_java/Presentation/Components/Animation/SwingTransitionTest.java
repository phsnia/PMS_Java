package com.example.pms_java.Presentation.Components.Animation;

import com.example.pms_java.Presentation.Components.Animation.SwingTransition.VisualState;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import com.example.pms_java.Presentation.Components.Core.UI;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.within;

/** Steps run inside one EDT task, so the real timer never ticks between assertions. */
class SwingTransitionTest {
    private final List<String> events = new ArrayList<>();

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void startsHiddenWithMuiDefaults() throws Exception {
        onEdt(() -> {
            SwingTransition transition = new UI().fade(box());

            assertThat(transition.duration()).isEqualTo(225);
            assertThat(transition.delay()).isZero();
            assertThat(transition.easing()).isEqualTo(AnimationEasing.EASE_IN_OUT);
            assertThat(transition.direction()).isEqualTo(TransitionDirection.DOWN);
            assertThat(transition.isShown()).isFalse();
            assertThat(transition.isAnimating()).isFalse();
            assertThat(transition.peer().isVisible()).isFalse();
            assertThat(transition.peer().isOpaque()).isFalse();
        });
    }

    @Test
    void factoriesSelectTheMatchingType() throws Exception {
        onEdt(() -> {
            UI ui = new UI();
            assertThat(ui.fade(box()).type()).isEqualTo(TransitionType.FADE);
            assertThat(ui.grow(box()).type()).isEqualTo(TransitionType.GROW);
            assertThat(ui.slide(box()).type()).isEqualTo(TransitionType.SLIDE);
            assertThat(ui.zoom(box()).type()).isEqualTo(TransitionType.ZOOM);
            assertThat(ui.collapse(box()).type()).isEqualTo(TransitionType.COLLAPSE);
        });
    }

    @Test
    void invalidOptionsAreRejectedAndLeaveValuesUnchanged() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.SLIDE).delay(5);

            assertThatIllegalArgumentException().isThrownBy(() -> transition.duration(-1));
            assertThatIllegalArgumentException().isThrownBy(() -> transition.delay(-1));
            assertThatNullPointerException().isThrownBy(() -> transition.easing(null));
            assertThatNullPointerException().isThrownBy(() -> transition.direction(null));
            assertThatNullPointerException().isThrownBy(() -> new SwingTransition(null, box()));
            assertThatNullPointerException()
                    .isThrownBy(() -> new SwingTransition(TransitionType.FADE, null));

            assertThat(transition.duration()).isEqualTo(100);
            assertThat(transition.delay()).isEqualTo(5);
            assertThat(transition.easing()).isEqualTo(AnimationEasing.LINEAR);
            assertThat(transition.direction()).isEqualTo(TransitionDirection.DOWN);
        });
    }

    @Test
    void showAndHideRunToTheirFinalStateAndFireCallbacksOnce() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE);
            transition.hide();
            assertThat(events).isEmpty();
            assertThat(transition.peer().isVisible()).isFalse();

            transition.show();
            assertThat(transition.isAnimating()).isTrue();
            assertThat(transition.peer().isVisible()).isTrue();
            transition.advance(50);
            assertThat(transition.progress()).isEqualTo(0.5);
            transition.show();
            assertThat(transition.progress()).isEqualTo(0.5);
            transition.advance(100);
            transition.advance(150);
            assertThat(events).containsExactly("start", "end");
            assertThat(transition.isShown()).isTrue();
            assertThat(transition.isAnimating()).isFalse();
            assertThat(transition.peer().isVisible()).isTrue();

            transition.show();
            assertThat(events).hasSize(2);

            transition.hide();
            assertThat(transition.peer().isVisible()).isTrue();
            transition.advance(100);
            assertThat(events).containsExactly("start", "end", "start", "end");
            assertThat(transition.isShown()).isFalse();
            assertThat(transition.peer().isVisible()).isFalse();
        });
    }

    @Test
    void zeroDurationFinishesImmediately() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE).duration(0).show();

            assertThat(events).containsExactly("start", "end");
            assertThat(transition.progress()).isEqualTo(1);
            assertThat(transition.isShown()).isTrue();
            assertThat(transition.isAnimating()).isFalse();
        });
    }

    @Test
    void delayPostponesStartButNotVisibility() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE).delay(40).show();
            transition.advance(39);

            assertThat(transition.peer().isVisible()).isTrue();
            assertThat(transition.isAnimating()).isTrue();
            assertThat(transition.progress()).isZero();
            assertThat(events).isEmpty();

            transition.advance(90);
            assertThat(events).containsExactly("start");
            assertThat(transition.progress()).isEqualTo(0.5);
            transition.advance(140);
            assertThat(events).containsExactly("start", "end");
        });
    }

    @Test
    void reversingContinuesFromTheCurrentFrame() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE).show();
            transition.advance(50);
            transition.hide();

            assertThat(transition.progress()).isEqualTo(0.5);
            assertThat(events).containsExactly("start", "start");
            transition.advance(25);
            assertThat(transition.progress()).isEqualTo(0.25);
            transition.advance(50);
            assertThat(transition.progress()).isZero();
            assertThat(transition.peer().isVisible()).isFalse();
            assertThat(events).containsExactly("start", "start", "end");
        });
    }

    @Test
    void cancelFreezesTheFrameAndCanBeResumed() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE).show();
            transition.advance(50);
            transition.cancel();
            transition.advance(100);

            assertThat(transition.isAnimating()).isFalse();
            assertThat(transition.progress()).isEqualTo(0.5);
            assertThat(transition.peer().isVisible()).isTrue();
            assertThat(events).containsExactly("start");

            transition.show();
            transition.advance(50);
            assertThat(transition.progress()).isEqualTo(1);
            assertThat(events).containsExactly("start", "start", "end");
        });
    }

    @Test
    void hidingAfterCancellingDuringTheDelayStillHidesTheWrapper() throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(TransitionType.FADE).delay(40).show();
            transition.hide();
            transition.cancel();
            assertThat(transition.peer().isVisible()).isTrue();

            transition.hide();
            transition.advance(40);
            assertThat(transition.peer().isVisible()).isFalse();
        });
    }

    @Test
    void startHandlerMayCancelOrReverse() throws Exception {
        onEdt(() -> {
            SwingTransition cancelled = linear(TransitionType.FADE);
            cancelled.duration(0).onStart(cancelled::cancel).show();
            assertThat(cancelled.isAnimating()).isFalse();
            assertThat(events).isEmpty();

            SwingTransition reversed = linear(TransitionType.FADE);
            reversed.onStart(reversed::hide).show();
            assertThat(reversed.isShown()).isFalse();
            assertThat(reversed.peer().isVisible()).isFalse();
            assertThat(events).containsExactly("end");
        });
    }

    @Test
    void animationThreadStopsWhenNothingIsPlaying() throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        onEdt(() -> new SwingTransition(TransitionType.FADE, new JPanel())
                .duration(40).onEnd(done::countDown).show());
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
        for (Thread thread : Thread.getAllStackTraces().keySet()) {
            if (thread.getName().equals("swing-animation")) {
                thread.join(5_000);
                assertThat(thread.isAlive()).isFalse();
            }
        }
    }

    @Test
    void overlappingChildrenFadeAsOneImage() throws Exception {
        onEdt(() -> {
            JPanel child = new JPanel();
            child.setBackground(Color.BLUE);
            child.setBounds(0, 0, 20, 20);
            JPanel card = new JPanel(null);
            card.setBackground(Color.RED);
            card.add(child);
            SwingTransition fade = new SwingTransition(TransitionType.FADE, card)
                    .duration(100).easing(AnimationEasing.LINEAR);
            fade.show();
            fade.advance(50);
            fade.peer().setSize(20, 20);
            fade.peer().doLayout();
            card.doLayout();

            BufferedImage image = new BufferedImage(20, 20, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, 20, 20);
            fade.peer().paint(g);
            g.dispose();
            fade.cancel();

            Color pixel = new Color(image.getRGB(10, 10));
            assertThat(pixel.getRed()).as("the red card must not show through").isCloseTo(pixel.getGreen(), within(2));
            assertThat(pixel.getBlue()).isGreaterThan(250);
        });
    }

    @Test
    void realTimerReachesTheEnd() throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        onEdt(() -> new UI().fade(box()).duration(30).delay(10).onEnd(done::countDown).show());
        assertThat(done.await(5, TimeUnit.SECONDS)).isTrue();
    }

    @ParameterizedTest
    @EnumSource(names = "COLLAPSE", mode = EnumSource.Mode.EXCLUDE)
    void sizesAreDelegatedThroughoutTheAnimation(TransitionType type) throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(type);
            assertDelegatedSizes(transition);
            transition.show();
            transition.advance(50);
            assertDelegatedSizes(transition);
            transition.advance(100);
            assertDelegatedSizes(transition);
        });
    }

    @Test
    void halfwayFramesMatchEachEffect() throws Exception {
        onEdt(() -> {
            assertThat(halfway(TransitionType.FADE, TransitionDirection.DOWN))
                    .isEqualTo(new VisualState(0.5, 1, 0, 0));
            assertThat(halfway(TransitionType.GROW, TransitionDirection.DOWN))
                    .isEqualTo(new VisualState(0.5, 0.875, 0, 0));
            assertThat(halfway(TransitionType.ZOOM, TransitionDirection.DOWN))
                    .isEqualTo(new VisualState(1, 0.5, 0, 0));
        });
    }

    @ParameterizedTest
    @CsvSource({"LEFT,-50,0", "RIGHT,50,0", "UP,0,-20", "DOWN,0,20"})
    void slideEntersFromTheNamedEdge(TransitionDirection direction, double x, double y)
            throws Exception {
        onEdt(() -> {
            VisualState state = halfway(TransitionType.SLIDE, direction);
            assertThat(state.offsetX()).isCloseTo(x, within(1e-9));
            assertThat(state.offsetY()).isCloseTo(y, within(1e-9));
        });
    }

    @ParameterizedTest
    @EnumSource(names = "COLLAPSE", mode = EnumSource.Mode.EXCLUDE)
    void effectsReachThePixels(TransitionType type) throws Exception {
        onEdt(() -> {
            SwingTransition transition = linear(type).direction(TransitionDirection.LEFT).show();
            assertThat(alphaAt(transition, 50, 20)).as("first frame").isZero();

            transition.advance(50);
            int center = alphaAt(transition, 40, 20);
            int corner = alphaAt(transition, 99, 39);
            switch (type) {
                case FADE -> {
                    assertThat(center).isBetween(120, 135);
                    assertThat(corner).isEqualTo(center);
                }
                case GROW -> {
                    assertThat(center).isBetween(120, 135);
                    assertThat(corner).isZero();
                }
                default -> {
                    assertThat(center).isEqualTo(255);
                    assertThat(corner).isZero();
                }
            }

            transition.advance(100);
            assertThat(alphaAt(transition, 0, 0)).isEqualTo(255);
            assertThat(alphaAt(transition, 99, 39)).isEqualTo(255);
        });
    }

    @Test
    void collapseMovesSiblingsAndRestoresTheNaturalHeight() throws Exception {
        onEdt(() -> {
            JPanel target = box();
            // Unbounded maximum: BoxLayout would stretch the row if only preferred height shrank.
            target.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
            SwingTransition transition = track(new SwingTransition(TransitionType.COLLAPSE, target));
            JPanel sibling = box();
            JPanel parent = new JPanel();
            parent.setLayout(new BoxLayout(parent, BoxLayout.Y_AXIS));
            parent.add(transition.peer());
            parent.add(sibling);
            parent.setSize(100, 300);
            new JPanel().add(parent); // JComponent.revalidate() is a no-op on a detached root

            transition.show();
            assertCollapsed(transition, parent, sibling, 0);
            transition.advance(50);
            assertCollapsed(transition, parent, sibling, 20);
            assertThat(target.getHeight()).as("clipped, not squeezed").isEqualTo(40);
            transition.advance(100);
            assertDelegatedSizes(transition);

            transition.hide();
            transition.advance(75);
            assertCollapsed(transition, parent, sibling, 10);
            transition.advance(100);
            parent.doLayout();
            assertThat(transition.peer().isVisible()).isFalse();
            assertThat(sibling.getY()).isZero();
        });
    }

    @Test
    void themeSwitchKeepsTheWrapperTransparent() throws Exception {
        onEdt(() -> {
            JPanel target = box();
            target.setBackground(Theme.surface());
            SwingTransition transition = track(new UI().fade(target)).duration(0).show();

            ThemeManager.setTheme(TokyoNightTheme.PALETTE.id());
            Theme.refresh(transition.peer());

            assertThat(transition.peer().isOpaque()).isFalse();
            assertThat(target.getBackground()).isEqualTo(Theme.surface());
            assertThat(new Color(paint(transition).getRGB(50, 20))).isEqualTo(Theme.surface());
        });
    }

    private SwingTransition linear(TransitionType type) {
        return track(new SwingTransition(type, box()));
    }

    private SwingTransition track(SwingTransition transition) {
        transition.peer().setSize(100, 40);
        transition.peer().doLayout();
        return transition.duration(100).easing(AnimationEasing.LINEAR)
                .onStart(() -> events.add("start")).onEnd(() -> events.add("end"));
    }

    private VisualState halfway(TransitionType type, TransitionDirection direction) {
        SwingTransition transition = linear(type).direction(direction).show();
        transition.advance(50);
        return transition.visualState();
    }

    private static JPanel box() {
        JPanel box = new JPanel();
        box.setBackground(Color.RED);
        box.setPreferredSize(new Dimension(100, 40));
        box.setMinimumSize(new Dimension(10, 5));
        box.setMaximumSize(new Dimension(200, 80));
        return box;
    }

    private static void assertDelegatedSizes(SwingTransition transition) {
        JComponent peer = transition.peer();
        JComponent target = (JComponent) peer.getComponent(0);
        assertThat(peer.getPreferredSize()).isEqualTo(target.getPreferredSize());
        assertThat(peer.getMinimumSize()).isEqualTo(target.getMinimumSize());
        assertThat(peer.getMaximumSize()).isEqualTo(target.getMaximumSize());
    }

    private static void assertCollapsed(SwingTransition transition, JPanel parent,
                                        JPanel sibling, int height) {
        assertThat(transition.peer().getPreferredSize().height).isEqualTo(height);
        parent.doLayout();
        transition.peer().doLayout();
        assertThat(transition.peer().getHeight()).isEqualTo(height);
        assertThat(sibling.getY()).isEqualTo(height);
    }

    private static int alphaAt(SwingTransition transition, int x, int y) {
        return paint(transition).getRGB(x, y) >>> 24;
    }

    private static BufferedImage paint(SwingTransition transition) {
        BufferedImage image = new BufferedImage(100, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        transition.peer().paint(g);
        g.dispose();
        return image;
    }

    private static void onEdt(Runnable action) throws Exception {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Error error) {
                throw error;
            }
            throw (Exception) ex.getCause();
        }
    }
}
