package com.example.pms_java.Presentation.Components.Animation;

import java.awt.event.HierarchyEvent;
import javax.swing.JComponent;

/**
 * @brief Runs an endless animation only while its component is visible, so hidden pages cost nothing.
 * Used by the components of this library.
 */
public final class ShowingAnimation {
    private final JComponent component;
    private final Runnable frame;
    private boolean enabled;

    /**
     * @brief Creates a disabled animation.
     * @param component component whose visibility is followed
     * @param frame called once per display frame on the EDT
     */
    public ShowingAnimation(JComponent component, Runnable frame) {
        this.component = component;
        this.frame = frame;
        component.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                update();
            }
        });
    }

    /**
     * @brief Turns the animation on or off; it still waits until the component is visible.
     */
    public void enabled(boolean enabled) {
        this.enabled = enabled;
        update();
    }

    private void update() {
        if (enabled && component.isShowing()) {
            FrameClock.start(frame, component.getGraphicsConfiguration());
        } else {
            FrameClock.stop(frame);
        }
    }
}
