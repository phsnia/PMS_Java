# Tasks

## 1. Switch

- [x] 1.1 Add the `Switch` contract with `SwitchColor`, `SwitchSize` and `SwitchLabelPlacement`, and `SwingSwitch` with state, label, required, appearance, accessible name and disabled behavior. Verify with `SwingSwitchTest`: defaults, click and Space toggle, handler called once for the user and never for code, disabled ignores input, invalid options rejected, label placement and theme colors in painted pixels, and maximum size equal to preferred size.
- [x] 1.2 Make `FrameClock` public and animate the thumb over 150 ms from its current position, jumping directly when the switch is not showing. Verify with tests that step `advance(...)`: the state is reported before the motion ends, and reversing halfway does not jump. Existing `SwingTransitionTest` still passes.
- [x] 1.3 Add `UI.switchInput()` and `UI.switchInput(String)`, a "Switch" demo page, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippet, and by toggling switches in the running demo in a light and a dark theme.

## 2. Slider values

- [x] 2.1 Add the `Slider` contract with `SliderMark`, `SliderValueLabel`, `SliderOrientation`, `SliderColor` and `SliderSize`, and the value logic of `SwingSlider`: bounds, clamping, step, decimal rounding, range order and marked values only. Verify with `SwingSliderTest`: every scenario of the "value and bounds", "step", "range" and "marks" requirements that does not need painting, including `0.3` for three steps of `0.1` and a maximum that is not on a step.
- [x] 2.2 Add change and commit notification through one shared update method. Verify with tests that code never fires, equal values never fire, and a drag fires `onChange` per value and `onChangeCommitted` once.

## 3. Slider interaction and painting

- [x] 3.1 Paint track, thumbs, marks with labels and the value label for both orientations, sizes and colors, and hide marks that would be too dense. Verify with painted-pixel tests at the minimum, middle and maximum, for horizontal and vertical, that end labels are not clipped, and that the size does not change when the value label appears.
- [x] 3.2 Add mouse input: press on the track moves the nearest thumb, drag continues outside the component, thumbs swap when crossing, and the wheel is ignored. Verify with dispatched mouse events for a single value, a range and a vertical slider.
- [x] 3.3 Add focusable thumbs with keyboard input and accessible name, value and bounds. Verify with tests for arrow, Shift+arrow, Page, Home and End keys, marked values only, and the accessible values of both thumbs.
- [x] 3.4 Add `UI.slider()` and `UI.slider(double, double)`, a "Slider" demo page covering continuous, stepped, marked, range and vertical sliders, and a guide section that recommends `onChangeCommitted` for slow work. Verify with `UiSmokeTest`, by compiling the guide snippets, and by dragging in the running demo in a light and a dark theme.

## 4. Integration

- [x] 4.1 Regenerate `Swing-API.md` with docgen and run `./gradlew.bat test --console=plain`. Verify that all tests pass, the generated file matches a fresh run, and a Switch and a Slider added with `FormDialog.addField` are laid out and usable in the demo window.
