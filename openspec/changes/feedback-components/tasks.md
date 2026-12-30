# Tasks

## 1. Theme colors

- [x] 1.1 Add `success`, `info` and `warning` to `ThemePalette`, `Theme` and the three built-in themes. Verify with `ThemeTest`: the five status colors of each theme differ, missing colors are rejected, and switching themes maps every color to the matching one.

## 2. Alert

- [x] 2.1 Add the `Alert` contract with `AlertSeverity` and `AlertVariant`, and `SwingAlert` with title, wrapping message, icon, action and close button. Verify with `SwingAlertTest`: every scenario of the alert spec, including height after a width change, contrast for all severities, variants and themes, and an accessible name with the severity.
- [x] 2.2 Add the `UI.alert` factories, an "Alert" demo page that also closes an alert with the collapse transition, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and in the running demo in a light and a dark theme.

## 3. Skeleton

- [x] 3.1 Add the `ShowingAnimation` helper that runs a frame callback only while a component is visible. Verify with a test that hiding and removing the component stops the callback and showing it again restarts it.
- [x] 3.2 Add the `Skeleton` contract with `SkeletonVariant` and `SkeletonAnimation`, and `SwingSkeleton`. Verify with `SwingSkeletonTest`: shapes in painted pixels, default and explicit sizes, `sizeOf` without moving the component, equal phase for several skeletons, no focus, and visibility against the surface in every theme.
- [x] 3.3 Add the `UI.skeleton` factories, a "Skeleton" demo page that swaps placeholders for loaded content, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and in the running demo, including the processor use of a page with 50 animated skeletons and that it drops to idle when the page is hidden.

## 4. Progress

- [x] 4.1 Add `CircularProgress`, `LinearProgress`, their variants and `ProgressColor`, with the Swing implementations. Verify with `SwingProgressTest`: bounds and clamping, painted share at 0, 25 and 100 percent, buffer below and above the value, label text, invalid arguments, a value change during the movement, and accessible name, value and busy state.
- [x] 4.2 Add the `UI` factories, a "Progress" demo page with all variants and a simulated upload, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and in the running demo in a light and a dark theme.

## 5. Dialog

- [x] 5.1 Add the `Dialog` contract with `DialogWidth` and `DialogCloseReason`, and `SwingDialog` with layout, sizes, scrolling content, open, close and theming. Verify with `SwingDialogTest` on a `JRootPane` without a display: all sizes, small windows, resizing, long content, repeated open and close, and the error without a window.
- [x] 5.2 Add modality, dismissal, focus handling, Enter, stacked dialogs and accessibility. Verify with tests for dismissal reasons, a drag that ends outside, dismissal turned off, clicks behind modal and non-modal dialogs, blocked shortcuts, stacking, and roles.
- [x] 5.3 Fade the panel and backdrop, accept input at once when opening and ignore it when closing. Verify with a test that an action pressed twice runs once, and that a dialog reopened while closing ends up open.
- [x] 5.4 Add `UI.dialog(owner)`, a "Dialog" demo page with an alert dialog, a form, long content, full screen, non-modal and stacked dialogs, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and with real key and mouse events in the running demo: Escape, Tab in both directions, Enter, page shortcuts, an open drop-down inside a dialog, and focus after closing, in a light and a dark theme.

## 6. Integration

- [x] 6.1 Regenerate `Swing-API.md` with docgen and run `./gradlew.bat test --console=plain`. Verify that all tests pass, the generated file matches a fresh run, and an Alert, a Progress and a Skeleton inside an open Dialog are shown correctly and follow a theme change.
