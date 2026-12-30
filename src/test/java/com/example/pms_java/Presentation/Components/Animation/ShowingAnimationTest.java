package com.example.pms_java.Presentation.Components.Animation;

import java.awt.event.HierarchyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;

class ShowingAnimationTest {

    @Test
    void runsOnlyWhileTheComponentIsShowing() throws Exception {
        invokeAndWait(() -> {
            Runnable frame = () -> { };
            SwitchablePanel panel = new SwitchablePanel();
            ShowingAnimation animation = new ShowingAnimation(panel, frame);
            animation.enabled(true);
            assertThat(FrameClock.isRunning(frame)).isFalse();

            panel.pretend(true);
            assertThat(FrameClock.isRunning(frame)).isTrue();
            panel.pretend(false);
            assertThat(FrameClock.isRunning(frame)).isFalse();
            panel.pretend(true);
            assertThat(FrameClock.isRunning(frame)).isTrue();

            animation.enabled(false);
            assertThat(FrameClock.isRunning(frame)).isFalse();
            panel.pretend(true);
            assertThat(FrameClock.isRunning(frame)).isFalse();
        });
    }

    /**
     * Pretends to be on screen, which is impossible without a display.
     */
    private static final class SwitchablePanel extends JPanel {
        private boolean showing;

        private void pretend(boolean showing) {
            this.showing = showing;
            HierarchyEvent event = new HierarchyEvent(this, HierarchyEvent.HIERARCHY_CHANGED, this, null,
                    HierarchyEvent.SHOWING_CHANGED);
            for (var listener : getHierarchyListeners()) {
                listener.hierarchyChanged(event);
            }
        }

        @Override
        public boolean isShowing() {
            return showing;
        }
    }
}
