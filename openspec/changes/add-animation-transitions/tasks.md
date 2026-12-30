# Tasks

## 1. Contracts and easing

- [x] 1.1 Add `TransitionType`, `TransitionDirection`, and `AnimationEasing` in `Presentation/Components/Animation`; implement cubic-bezier easing curves (`LINEAR`, `EASE_IN`, `EASE_OUT`, `EASE_IN_OUT`) with `apply(double)` clamping/validating input. Verify with `AnimationEasingTest`: endpoints map 0→0 and 1→1, curves are monotonic across samples, and out-of-range input is handled.
- [x] 1.2 Add the `Transition` interface (`peer()`, `duration`, `delay`, `easing`, `direction`, `show`, `hide`, `cancel`, `isAnimating`, `isShown`, `onStart`, `onEnd`) matching the builder style of existing component interfaces. Verify by compiling `SwingTransition` against it in task 2.1.

## 2. Core transition engine

- [x] 2.1 Implement `SwingTransition` with a non-opaque `TransitionPanel` wrapper hosting the target component, delegated preferred/minimum/maximum sizes, initial hidden state, and option validation (negative duration/delay rejected, null target/type/easing/direction rejected). Verify with `SwingTransitionTest`: defaults (225 ms, 0 delay, `EASE_IN_OUT`, `DOWN`, hidden), wrapper sizing delegation, transparency, and validation failures leave values unchanged.
- [x] 2.2 Implement show/hide state machine with `javax.swing.Timer` and package-private `advance(long elapsedMillis)` stepping; handle delay, zero duration, `onStart`/`onEnd` ordering, and final visibility. Verify with tests that step elapsed time deterministically: callbacks fire once, duration 0 reaches the final state immediately, delay postpones `onStart` while making the wrapper visible, and repeated show/hide at rest are no-ops.
- [x] 2.3 Implement interruption and `cancel()`: reverse from current progress without firing the cancelled tween's `onEnd`, and cancel without `onEnd` or adding a stale timer. Verify with tests starting a show, advancing halfway, calling `hide()`, and asserting reverse progress and callback counts, plus `cancel()` leaving `isAnimating()` false.

## 3. Transition effects

- [x] 3.1 Implement Fade, Grow, Zoom, and Slide painting using `AlphaComposite` and centered `AffineTransform` on the wrapper's child painting; apply slide direction offsets by the relevant wrapper dimension. Verify with tests advancing to known progress values and asserting the package-private visual state/alpha/scale/offset and that wrapper preferred size is unchanged throughout.
- [x] 3.2 Implement Collapse: animate wrapper preferred height from 0 to the target's natural preferred height using eased progress, clip the target to the wrapper, revalidate wrapper and parent each frame, restore natural sizing when shown, and hide at completion of hide. Verify with a test placing the wrapper in a vertical `BoxLayout` parent: preferred height and sibling Y positions change during show/hide, and natural height is restored after show.

## 4. Factory, demo, and integration

- [x] 4.1 Add `UI.transition(TransitionType, JComponent)` and convenience factories `fade/grow/slide/zoom/collapse(JComponent)` returning `SwingTransition`. Verify with `UiSmokeTest` assertions for each factory and an invalid argument check.
- [x] 4.2 Add an "Animation" page and sidebar entry in `SwingDemo` demonstrating one transition per type with show/hide controls on sample components. Verify by running the demo in a headless paint check and inspecting with Flameshot that show/hide animations run and layout collapses correctly.
- [x] 4.3 Run `./gradlew.bat clean test --console=plain` and verify all tests pass, including new animation tests and existing presentation tests (no regressions in `UiSmokeTest`, `SwingTextFieldTest`, `SvgIconTest`).

## 5. Smooth playback

- [x] 5.1 Replace `javax.swing.Timer` with a shared package-private `FrameClock` paced by the display refresh rate, start time at the first frame, and end its thread when idle. Verify with a test that a real transition completes and the thread stops, and by measuring frames per second in a real window.
- [x] 5.2 Paint Fade, Grow, Zoom, and Slide through one off-screen layer. Verify with a test that overlapping children fade as one, and by zooming a `DataGrid` in a real window without exceptions.
- [x] 5.3 Run `./gradlew.bat test --console=plain` and verify all tests pass.
