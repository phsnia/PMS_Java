# Design

## Context

See `proposal.md` for motivation. Each input in the kit is a contract plus a `Swing*` implementation (`Checkbox`/`SwingCheckbox`, `Select`/`SwingSelect`), with enums for color and size, colors read from `Theme` while painting, and setters that return the component. `SwingCheckbox` paints a `JToggleButton` itself and is the closest model for Switch.

Relevant constraints found in the code:

- `Checkbox` and `Select` do not call `onChange` when code sets the value. `TextField` does.
- `BoxLayout` uses the maximum size. A painted component that keeps the look and feel's maximum gets squashed, which happened to `SwingButton`.
- `FrameClock` in `Components/Animation` runs a callback once per display frame but is package-private. `SwingTransition` can only animate a whole component.
- Tests run without a display. Mouse presses on standard Swing widgets such as `JTable` can throw `HeadlessException`; a custom component that avoids the menu shortcut mask does not.

## Goals / Non-Goals

**Goals:**

- Same API style, theming and test approach as the existing inputs.
- Slider values that callers can use directly, without rounding them again.

**Non-Goals:**

- A shared base class for all inputs. Checkbox and Switch overlap little beyond label painting.
- A general property-animation API. Only the switch thumb needs one.

## Decisions

### Switch

**Backing component.** `SwingSwitch implements Switch<JToggleButton>` paints a `JToggleButton`, like `SwingCheckbox`. Mouse, Space, focus and accessible state come for free. Alternative: add a `switch` variant to `Checkbox` - rejected because `indeterminate` and the custom icons make no sense for a switch.

**API.** `checked(boolean)`, `checked()`, `label`, `labelPlacement(SwitchLabelPlacement.START|END)`, `required`, `color(SwitchColor)`, `size(SwitchSize)`, `accessibleName(String)`, `setEnabled`, `onChange(Consumer<Boolean>)`, `peer()`. Enums are per component, as with Button and Checkbox. The factory is `ui.switchInput()` because `switch` is a keyword.

**Thumb motion.** `FrameClock` becomes `public`, with its behavior unchanged. The switch stores the thumb position from 0 to 1, and on a change runs for 150 ms (the MUI "shortest" duration) with `EASE_IN_OUT` from the current position. When the component is not showing, the position is set directly; this also keeps headless tests deterministic. A package-private `advance(double elapsedMillis)` makes the motion testable, as in `SwingTransition`. Alternative: `javax.swing.Timer` - rejected because it only reaches 33 fps on Windows.

### Slider

**Backing component.** `SwingSlider implements Slider<JComponent>` is a custom-painted `JComponent`. Each thumb is a small focusable child component with its own accessible context (role slider, `AccessibleValue`). Tab order, focus and per-thumb names then work without special code. Alternative: `JSlider` with a custom UI - rejected because it supports only `int` values and one thumb.

**API.**

| Group | Methods |
| --- | --- |
| Value | `value(double)`, `value()`, `values(double, double)`, `values()`, `isRange()` |
| Limits | `bounds(double min, double max)`, `min()`, `max()`, `step(double)`, `shiftStep(double)` |
| Marks | `marks(boolean)`, `marks(SliderMark...)`, `marksOnly(boolean)` |
| Label | `valueLabel(SliderValueLabel.OFF/AUTO/ON)`, `valueLabelFormat(DoubleFunction<String>)` |
| Look | `orientation(SliderOrientation)`, `color(SliderColor)`, `size(SliderSize)`, `setEnabled`, `accessibleName` |
| Events | `onChange(Consumer<List<Double>>)`, `onChangeCommitted(Consumer<List<Double>>)` |

`values(a, b)` switches to a range, `value(a)` back to a single value. Handlers receive a list with one or two numbers, as `Select.onChange` does for single and multiple selection. The minimum and maximum are set together, because setting them one by one passes through invalid or clamped states. `marksOnly(true)` replaces MUI's `step={null}`; it has no effect until marks at chosen values are set, so the order of the two calls does not matter.

**Rounding.** User input snaps to `min + n * step`, computed with `BigDecimal.valueOf` on both numbers, so `0.1 * 3` gives `0.3`. The maximum can always be reached, even when it is not a whole number of steps away. A value set from code is clamped but not snapped, as in MUI.

**One place for changes.** Mouse and keyboard both call one method that clamps, snaps, swaps crossed thumbs and fires `onChange` only when the list changed. The value at the start of the interaction is kept to decide whether to fire `onChangeCommitted`.

**Geometry.** One pair of functions converts between value and position along the main axis; vertical orientation flips the axis there and nowhere else. The track is inset by half a thumb plus half of the widest end label, so labels are not clipped. Space for the value label is reserved whenever it is not `OFF`, so hovering never changes the layout.

**Sizes.** Preferred length is 200 px. The maximum is unlimited along the main axis and equal to the preferred size across it, so sliders fill a `BoxLayout` row without growing thick.

### Shared

**Demo and docs.** Separate "Switch" and "Slider" pages follow the existing page-per-component demo. Doc comments use the docgen style, and `Swing-API.md` is regenerated.

## Risks / Trade-offs

- [`FrameClock` becomes visible outside its package] -> It stays documented as internal to the component kit; no screen should need it.
- [Handlers receive a list even for a single slider] -> Consistent with `Select`; the guide shows `values.get(0)` and `slider.value()`.
- [Reserving space for the value label makes the slider taller] -> Accepted; painting outside the component would be clipped by Swing.
- [Dragging fires many changes] -> `onChange` fires only when the value differs, and the guide recommends `onChangeCommitted` for slow work.
- [Depends on the unarchived `add-animation-transitions` change] -> The code is already in place; archive that change first.
