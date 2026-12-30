# Proposal

## Why

The presentation component kit mirrors MUI controls, but every show/hide switch is instantaneous. Screens, dialogs, menus, and demo pages that want MUI-style enter/exit motion have to hand-roll Swing timers and repaint tricks. A shared Animation component gives consistent transitions (Fade, Grow, Slide, Zoom, Collapse) with the same configuration vocabulary as MUI.

## What Changes

- Add an `Animation` package under `Presentation/Components/Animation` with a `Transition` contract and a Swing implementation wrapping any `JComponent`.
- Support MUI-style transition types: `FADE`, `GROW`, `SLIDE`, `ZOOM`, and `COLLAPSE`.
- Provide builder-style configuration: `duration` (default 225 ms), `delay`, `easing`, `direction` (Slide), `onStart`, `onEnd`, plus `show()`, `hide()`, `cancel()`, `isAnimating()`, and `isShown()`.
- Expose the animated wrapper via `peer()`; the wrapper delegates preferred/minimum/maximum size to the wrapped component and stays transparent so existing theme painting is unchanged.
- Add `UI` factories (`fade`, `grow`, `slide`, `zoom`, `collapse`, `transition`) and an "Animation" demo page in `SwingDemo`.
- Play at the refresh rate of the display instead of the ~33 fps that `javax.swing.Timer` reaches on Windows, and composite the target as one off-screen layer so that large components stay smooth.
- Cover timing, easing, visibility, collapse sizing, and interruption with headless Swing tests.

Out of scope: a keyframe/timeline engine, sequenced or parallel animation groups, arbitrary property animation, spring physics, loading spinners/skeletons, and OS reduced-motion detection.

## Capabilities

### New Capabilities

- `presentation/animation`: Reusable Swing transition wrappers (Fade, Grow, Slide, Zoom, Collapse) with MUI-style duration/delay/easing/direction configuration, show/hide lifecycle callbacks, collapse layout sizing, and interruption behavior.

### Modified Capabilities

None. Existing theming and component requirements are unchanged; the wrapper only hosts the target component and does not paint theme colors itself.

## Impact

- New classes under `com.example.pms_java.Presentation.Components.Animation` (`Transition`, `SwingTransition`, `TransitionType`, `AnimationEasing`, `TransitionDirection`, and the package-private `FrameClock`).
- `UI` gains transition factory methods.
- `SwingDemo` gains an Animation page and sidebar entry.
- New unit tests under `Presentation/Components/Animation`; no backend, database, or dependency changes.
