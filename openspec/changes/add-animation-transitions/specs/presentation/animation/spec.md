# Spec Delta

## Purpose

Defines reusable Swing transition wrappers that mirror MUI transitions (Fade, Grow, Slide, Zoom, Collapse) so any component can be shown and hidden with consistent timing, easing, lifecycle callbacks, and layout-aware collapse behavior.

## ADDED Requirements

### Requirement: Transition creation and defaults
The presentation layer SHALL provide transition wrappers for any Swing component, selectable by type (`FADE`, `GROW`, `SLIDE`, `ZOOM`, `COLLAPSE`) through the component factory. A new transition SHALL start hidden (`isShown()` false, wrapper not visible) with default duration 225 ms, delay 0 ms, `EASE_IN_OUT` easing, and `DOWN` direction for Slide.

#### Scenario: Create a fade transition from the factory
- **WHEN** a caller wraps a panel with the fade factory
- **THEN** the returned transition exposes the wrapper peer, defaults to hidden, and reports the default timing values

#### Scenario: Reject invalid timing options
- **WHEN** a caller sets a negative duration or negative delay
- **THEN** the call fails with an illegal-argument error and previous values are unchanged

### Requirement: Show and hide lifecycle
A transition SHALL expose `show()` and `hide()` to animate the wrapped component in and out. Calling `show()` when already shown and idle, or `hide()` when already hidden and idle, SHALL do nothing. The wrapper peer SHALL be visible while its animation runs and after a completed show, and SHALL be hidden after a completed hide.

#### Scenario: Hide an initially hidden transition
- **WHEN** `hide()` is called on a newly created transition
- **THEN** nothing animates, no callbacks fire, and the wrapper stays hidden

#### Scenario: Complete show
- **WHEN** `show()` is called and the animation finishes
- **THEN** the wrapper is visible, the wrapped component is painted at full size and opacity, and `isShown()` is true

#### Scenario: Complete hide
- **WHEN** `hide()` is called on a shown transition and the animation finishes
- **THEN** the wrapper becomes hidden and `isShown()` is false

### Requirement: Lifecycle callbacks, delay, and duration
A transition SHALL invoke `onStart` once when its tween begins and `onEnd` once when it reaches its final state. A configured delay SHALL postpone the tween start and `onStart`; duration 0 SHALL jump straight to the final state and still fire callbacks in order. Easing SHALL map linear progress to the visual progress used for painting.

#### Scenario: Callbacks with zero duration
- **WHEN** `show()` is called with duration 0
- **THEN** `onStart` then `onEnd` fire once each and the transition is immediately at its final state

#### Scenario: Delay postpones the start
- **WHEN** `show()` is called with a non-zero delay
- **THEN** the wrapper becomes visible immediately, but `onStart` and visual progress do not begin until the delay elapses

### Requirement: Fade transition
The `FADE` transition SHALL animate the wrapped component from fully transparent to fully opaque on show and from opaque to transparent on hide, without changing the wrapper's preferred size.

#### Scenario: Fade progress affects opacity only
- **WHEN** a fade transition is rendered halfway through its show animation
- **THEN** the wrapped component is painted with partial alpha and retains its normal bounds

### Requirement: Grow and Zoom transitions
The `GROW` transition SHALL animate from 75% scale with zero opacity to 100% scale with full opacity on show. The `ZOOM` transition SHALL animate from 0% scale to 100% scale on show. Hide SHALL reverse the same effects. Neither SHALL change the wrapper's preferred size during the animation.

#### Scenario: Grow halfway
- **WHEN** a grow transition is halfway through show with linear easing
- **THEN** the wrapped component is painted near 87.5% scale with partial opacity

#### Scenario: Zoom at the start
- **WHEN** a zoom transition starts its show animation
- **THEN** the wrapped component begins collapsed to zero scale and reaches full scale on completion

### Requirement: Slide transition
The `SLIDE` transition SHALL translate the wrapped component from outside the wrapper edge named by its direction (`UP`, `DOWN`, `LEFT`, `RIGHT`) into its normal position on show, and translate it out toward that edge on hide, without changing the wrapper's preferred size.

#### Scenario: Slide from the left
- **WHEN** a slide transition with direction `LEFT` is halfway through show with linear easing
- **THEN** the wrapped component is offset half its width toward the left edge and lands at its normal position on completion

#### Scenario: Changing direction
- **WHEN** a caller sets direction to `RIGHT`
- **THEN** subsequent show animations enter from the right edge

### Requirement: Collapse transition and layout
The `COLLAPSE` transition SHALL animate the wrapper's preferred height from 0 to the wrapped component's preferred height on show, and back to 0 on hide, clipping the component while the height changes. Each frame SHALL revalidate the wrapper and its parent so sibling components follow the size change. On completion of show the natural preferred height SHALL be restored; on completion of hide the wrapper SHALL be hidden.

#### Scenario: Show expands the layout
- **WHEN** a collapse transition is shown inside a vertical layout
- **THEN** the wrapper's preferred height grows from 0 to the component's natural height and siblings move down as it expands

#### Scenario: Hide collapses the layout
- **WHEN** a shown collapse transition finishes hiding
- **THEN** the wrapper's height is 0 while animating, siblings move up, and the wrapper is hidden at the end

### Requirement: Interruption and cancellation
A transition SHALL report `isAnimating()` while its tween is running. Calling `show()` or `hide()` while animating SHALL cancel the running tween and start the opposite animation from the current visual progress, without firing `onEnd` for the cancelled tween. `cancel()` SHALL stop the running timer, leave the wrapper visible at its current progress, and SHALL NOT fire `onEnd`.

#### Scenario: Reverse mid-flight
- **WHEN** `hide()` is called while a show animation is halfway through
- **THEN** the transition animates from halfway back to hidden and no `onEnd` fires for the interrupted show

#### Scenario: Cancel
- **WHEN** `cancel()` is called during an animation
- **THEN** `isAnimating()` becomes false, the timer stops, and `onEnd` does not fire

### Requirement: Wrapper sizing and theming compatibility
The wrapper peer SHALL delegate preferred, minimum, and maximum sizes to the wrapped component, except while Collapse is animating its height. The wrapper SHALL be non-opaque so existing theme backgrounds and custom-painted components remain visible and continue to respond to runtime theme switches.

#### Scenario: Delegated sizing
- **WHEN** a wrapper is created around a component with a fixed preferred size
- **THEN** the wrapper reports the same preferred, minimum, and maximum sizes before and after a completed fade animation

#### Scenario: Theme switch keeps wrapper transparent
- **WHEN** the active theme changes after wrapping a component
- **THEN** the wrapper introduces no background of its own and the wrapped component still paints with the new theme colors

### Requirement: Smooth playback
Running transitions SHALL be advanced once per frame at the refresh rate of the display that shows them, or 60 times per second when the rate is unknown. A new frame SHALL NOT be scheduled before the previous one has been painted. Elapsed time SHALL start at the first frame, not at the `show()` or `hide()` call. No animation thread SHALL remain after the last transition ends.

#### Scenario: Fast display
- **WHEN** a transition plays on a 144 Hz display and each frame paints within the frame time
- **THEN** it is painted clearly more often than 60 times per second

#### Scenario: Busy event thread
- **WHEN** the event dispatch thread is blocked during an animation
- **THEN** frames are dropped, the animation continues from the elapsed time, and no backlog of frames is played

#### Scenario: Idle
- **WHEN** every transition has ended or been cancelled
- **THEN** the animation thread stops

### Requirement: Layered painting
`FADE`, `GROW`, `ZOOM`, and `SLIDE` SHALL apply their effect to the wrapped component as a single image. Changes inside the wrapped component during the animation SHALL stay visible.

#### Scenario: Overlapping children fade as one
- **WHEN** a component with an opaque child on an opaque background is painted halfway through a fade
- **THEN** the background color behind the child does not show through the child

#### Scenario: Native widgets at a small scale
- **WHEN** a component with a scroll bar is zoomed from zero
- **THEN** every frame paints without an error
