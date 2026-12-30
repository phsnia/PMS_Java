package com.example.pms_java.Presentation.Components.Animation;

import javax.swing.JComponent;

/**
 * @brief A wrapper that shows and hides a Swing component with an MUI-style transition.
 * Starts hidden. Option setters return this transition for chaining and apply from the next
 * `show()` or `hide()`; a running animation keeps the options it started with.
 * @note Use on the EDT only. A hidden wrapper takes no layout space.
 */
public interface Transition {

    /**
     * @brief The wrapper component to add to layouts and containers.
     */
    JComponent peer();

    /**
     * @brief Sets the total animation time.
     * @param duration milliseconds, default `225`; `0` jumps straight to the final state
     * @raise IllegalArgumentException when negative
     */
    Transition duration(int duration);

    /**
     * @brief Returns the animation time in milliseconds.
     */
    int duration();

    /**
     * @brief Sets how long to wait before the animation starts.
     * @param delay milliseconds, default `0`
     * @raise IllegalArgumentException when negative
     */
    Transition delay(int delay);

    /**
     * @brief Returns the start delay in milliseconds.
     */
    int delay();

    /**
     * @brief Sets the easing curve, default `EASE_IN_OUT`.
     * @raise NullPointerException when `easing` is `null`
     */
    Transition easing(AnimationEasing easing);

    /**
     * @brief Returns the easing curve.
     */
    AnimationEasing easing();

    /**
     * @brief Sets the entry/exit edge for `SLIDE`, default `DOWN`; other types ignore it.
     * @raise NullPointerException when `direction` is `null`
     */
    Transition direction(TransitionDirection direction);

    /**
     * @brief Returns the entry/exit edge used by `SLIDE`.
     */
    TransitionDirection direction();

    /**
     * @brief Sets the handler run once when an animation starts, after the delay; `null` clears it.
     */
    Transition onStart(Runnable handler);

    /**
     * @brief Sets the handler run once when an animation finishes; `null` clears it.
     * It does not run for an animation that was reversed or cancelled.
     */
    Transition onEnd(Runnable handler);

    /**
     * @brief Animates the wrapped component in; does nothing when it is already shown or showing.
     * Called while hiding, it reverses from the current frame.
     */
    Transition show();

    /**
     * @brief Animates the wrapped component out; does nothing when it is already hidden or hiding.
     * Called while showing, it reverses from the current frame.
     */
    Transition hide();

    /**
     * @brief Stops a running animation without firing `onEnd` and keeps the current frame.
     */
    void cancel();

    /**
     * @brief Returns whether an animation is running, including its delay.
     */
    boolean isAnimating();

    /**
     * @brief Returns whether the component is shown or on its way in or out.
     * Stays `true` while hiding and becomes `false` when the hide completes.
     */
    boolean isShown();
}
