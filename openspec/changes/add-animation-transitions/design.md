# Design

## Context

See `proposal.md` for motivation. The presentation kit is a set of Swing component wrappers exposed through `UI` factories (for example `SwingButton`, `SwingTextField`, `SvgIcon`), each painting from the active `Theme` and tested headlessly with Swing/AWT image buffers. There is no animation infrastructure today; only ad-hoc `javax.swing.Timer` usage exists in `SwingButton` loading and `SwingDemo`.

## Goals / Non-Goals

**Goals:**
- One `Transition` contract and `SwingTransition` implementation covering Fade, Grow, Slide, Zoom, Collapse.
- MUI-like builder API: `duration`, `delay`, `easing`, `direction`, `onStart`, `onEnd`, `show`, `hide`, `cancel`, `isAnimating`, `isShown`.
- Wrapper component (`peer()`) usable anywhere a normal `JComponent` is used.
- Deterministic, headless-testable animation steps and layout behavior.

**Non-Goals:**
- Arbitrary property/keyframe animation or chained timelines.
- Animating layout position with layout-manager-specific tricks (Slide/Grow/Zoom transform inside the wrapper only).
- Reduced-motion OS preference handling or spring physics.
- Animating heavy-weight/AWT-native components that cannot be transformed by Swing painting.

## Decisions

**Package and contracts.** Add `Presentation/Components/Animation` containing `Transition` interface, `SwingTransition` implementation, `TransitionType` (`FADE`, `GROW`, `SLIDE`, `ZOOM`, `COLLAPSE`), `AnimationEasing` (`LINEAR`, `EASE_IN`, `EASE_OUT`, `EASE_IN_OUT`), and `TransitionDirection` (`UP`, `DOWN`, `LEFT`, `RIGHT`). `Transition` exposes `JComponent peer()` plus builder-style options mirroring the existing component interfaces (`SwingTextField`, `SwingCrud`). `UI` gains `transition(TransitionType, JComponent)` and convenience factories `fade/grow/slide/zoom/collapse(JComponent)` returning `SwingTransition`. Alternative: static utility methods animating components in place — rejected because alpha/transform requires intercepting painting of arbitrary components.

**Wrapper painting.** `SwingTransition` owns a non-opaque `TransitionPanel extends JPanel` that hosts the target component. The wrapper delegates preferred/minimum/maximum size to the target (except Collapse while animating height) and uses the target's natural size for Fade/Grow/Zoom/Slide so layout does not reflow during those transitions. For Fade/Grow/Zoom/Slide, the target is laid out at full wrapper bounds and painted through a `Graphics2D` with `AlphaComposite` and/or an `AffineTransform` around the center; the wrapper computes a cached `visualProgress` from eased linear progress. Collapse overrides preferred height to `round(naturalHeight * visualProgress)` while animating, lays the target out at its natural height, clips to the wrapper, and calls `revalidate()` on wrapper and parent each frame; when idle it delegates natural size. Alternative: a `JLayer`/`LayerUI` wrapper — rejected as more ceremony with no gain for the same capability.

**Initial state and visibility semantics.** A transition starts hidden: `isShown()` false and wrapper `setVisible(false)`. `show()` makes the wrapper visible synchronously, then animates progress toward 1 and sets `shown = true`; `hide()` animates toward 0 and at completion sets the wrapper invisible and `shown = false`. This mirrors Swing's visibility model rather than React mount/unmount; hidden wrappers are ignored by layouts. For Collapse, the same visibility rule means the row disappears from layout at the end of hide; during show/hide it occupies the animated height.

**Timing, easing, callbacks.** Animation frames come from the shared `FrameClock` (see "Smooth playback") and run on the EDT; each tick computes linear progress from elapsed time (after `delay`). Duration 0 jumps to the final frame and still fires `onStart` then `onEnd` in order. `AnimationEasing` maps linear `t` to eased `t` using cubic-bezier curves matching MUI defaults (`EASE_IN_OUT` = 0.4, 0, 0.2, 1; `EASE_IN` = 0.4, 0, 1, 1; `EASE_OUT` = 0, 0, 0.2, 1; `LINEAR` = t). Defaults: duration 225 ms, delay 0, `EASE_IN_OUT`, Slide direction `DOWN`. Negative duration/delay throw `IllegalArgumentException`; null target/type/easing/direction throw `NullPointerException`. Alternative: `Timer` per duration as single tick — rejected because it cannot be paused/reversed smoothly and is harder to test.

**Testable stepping.** Separate ticker from math: `SwingTransition` has package-private `advance(long elapsedMillis)` that computes eased progress, updates state/repaints/revalidates, and completes callbacks; the Swing timer calls it with elapsed nanos. Headless tests drive `advance` directly on the EDT (no timing flakiness) and also test `duration(0)` immediate completion. `AnimationEasing` is pure and tested for endpoints/monotonicity. A package-private seam also lets tests inject a `Runnable frameScheduler` or keep the production timer disabled; simplest is to drive `advance` directly without starting the real timer via a package-private `startTicker` hook. Design chooses the `advance` seam and short-duration `onEnd` latch as a fallback integration check.

**Smooth playback.** The first version felt choppy. Measured on Windows 10 with a 144 Hz display:

| Cause | Measured | Decision |
| --- | --- | --- |
| `javax.swing.Timer(16)` follows the 15.6 ms Windows clock and misses every other step | 31 ms per frame, 33 fps, about 7 frames in 225 ms | `FrameClock`: one daemon thread sleeps until the next frame at the display's refresh rate (60 when unknown) and posts one EDT event that advances all running transitions |
| Every glyph and border is redrawn through the alpha/scale transform | 8-14 ms per frame for a data grid; the budget at 144 Hz is 6.9 ms | Paint the target unscaled into a `VolatileImage`, then draw that image with the effect |
| Time started at `show()`, before the first layout and paint | The first frames were skipped | Time starts at the first frame |

The clock waits for the repaint of each frame before it posts the next one, so a busy EDT drops frames instead of building a queue. The layer is repainted every frame, so carets, hover and spinners inside the target stay live. It also fixes two defects: overlapping children no longer show through each other while fading, and Windows scroll bars no longer throw when painted at a tiny scale. Alternatives: a shorter `Timer` delay - rejected because it tops out at 64 fps; one snapshot per tween - rejected because the content would freeze.

**Interruption.** `show()`/`hide()` while animating set the new target (1 or 0), start a fresh tween from the current eased progress so total remaining time scales by remaining distance, and cancel the previous timer/run without firing `onEnd`. `cancel()` stops the timer, leaves `shown` at its last target intent (or current target), leaves the wrapper visible at the current progress, and does not fire `onEnd`. `onStart` fires once per started tween (after delay elapses; zero-duration fires immediately).

**Effects per type.**
- Fade: alpha = eased progress.
- Grow: scale = 0.75 + 0.25 * eased, alpha = eased.
- Zoom: scale = eased, alpha = 1 (scale transform only).
- Slide: offset = (1 - eased) * wrapper size along the direction sign (UP/DOWN vertical, LEFT/RIGHT horizontal); alpha = 1.
- Collapse: vertical only; preferred height = round(naturalHeight * eased).

**Theme compatibility.** Wrapper paints no background; `setOpaque(false)`. Target components keep their own `Theme` painting and `Theme.refresh` behavior; no theme changes needed. Target is laid out normally so theme switches repaint it.

**Demo and tests.** Add an Animation page to `SwingDemo` (sidebar `Animation`) wrapping a sample card/label with one transition per type and buttons to show/hide; demo page mirrors existing `DemoPage`. Tests: `AnimationEasingTest` for curves and validation, `SwingTransitionTest` for defaults, immediate show/hide callbacks, mid-flight frames by advancing elapsed time, each transition's geometry/alpha via painted pixels or package-private visual state, Collapse preferred-height growth/revalidation with a parent layout, interruption/cancel semantics, wrapper size delegation, and transparency after `ThemeManager.setTheme`.

## Risks / Trade-offs

- [Painting transformed arbitrary Swing components can blur text and breaks embedded heavy-weight components] -> Document as limitation; transforms only apply during short animations and return to identity paint at the end.
- [Collapse with custom layout managers may not react to preferred-size changes] -> Call `revalidate()` on wrapper and parent each frame; limit to standard managers and document.
- [Timer-driven tests flaky under load] -> Drive `advance(elapsed)` deterministically on the EDT; keep a short-duration latch as optional smoke check.
- [Interrupting mid-flight may cause jump if current eased progress is ignored] -> Recompute new tween from current eased progress and test reversal.
- [Hidden wrapper changes layout compared with MUI keeping DOM space] -> Accepted Swing visibility behavior; callers wanting reserved space can wrap in a fixed-size container.
- [Swing has no vsync signal and no compositor thread, unlike a browser] -> Frames are paced by the refresh rate, so an occasional frame can repeat; work that blocks the EDT still stops the animation, so callers load data in the background.
- [Collapse lays out the parent every frame and moves by whole pixels] -> Same cost model as animating `height` in CSS; prefer the other types for very large parents.
- [No reduced-motion support] -> Out of scope; can be added later as a global `AnimationSettings` if needed without changing the public contract.
