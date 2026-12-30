package com.example.pms_java.Presentation.Components.Animation;

/**
 * @brief MUI-style transition kind supported by `Transition`.
 * - `FADE`: opacity from 0 to 1.
 * - `GROW`: scale from 75% to 100% together with opacity.
 * - `SLIDE`: moves in from the edge set by `Transition.direction`.
 * - `ZOOM`: scale from 0% to 100%.
 * - `COLLAPSE`: preferred height from 0 to the natural height, so siblings move along.
 */
public enum TransitionType {
    FADE,
    GROW,
    SLIDE,
    ZOOM,
    COLLAPSE
}
