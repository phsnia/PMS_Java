# Proposal

## Why

The component kit has text, choice and checkbox inputs, but nothing for a setting that takes effect immediately or for picking a number from a range. Screens would have to fall back to a checkbox or a text field with number validation. Switch and Slider fill that gap with the same MUI vocabulary as the existing inputs.

## What Changes

- Add a **Switch** modelled on the [MUI Switch](https://mui.com/material-ui/react-switch/): on/off state, label before or after it, required, disabled, color, size, change handler, and a sliding thumb.
- Add a **Slider** modelled on the [MUI Slider](https://mui.com/material-ui/react-slider/):
  - one value, or a range with two thumbs;
  - minimum, maximum, step, and a larger step for Shift and Page keys;
  - marks for every step or at chosen values with labels, and an option to allow only those values;
  - a value label that is hidden, shown on interaction, or always shown, with custom formatting;
  - horizontal and vertical orientation, color, size, disabled;
  - one handler for every change and one for the final value.
- Add `UI` factories: `switchInput()`, `switchInput(label)`, `slider()` and `slider(min, max)`. `ui.switch(...)` is not possible because `switch` is a Java keyword.
- Add one demo page each for Switch and Slider, a guide section, and regenerate `Swing-API.md`.

Out of scope:

- Switch: custom thumb icons, label above or below, and a group component.
- Slider: inverted or hidden track, non-linear scale, minimum distance between thumbs, and a combined slider with a text field.
- New `CrudField` types. Both inputs can already be used in `FormDialog` through `addField`.

## Capabilities

### New Capabilities

- `presentation/switch`: On/off input that applies immediately, with labelling, appearance, keyboard use and change notification.
- `presentation/slider`: Numeric input for one value or a range, with steps, marks, value label, orientation, keyboard use and change notification.

### Modified Capabilities

None. Both inputs follow the existing `presentation/theming` requirements without changing them.

## Impact

- New packages `Components/Switch` and `Components/Slider` under `com.example.pms_java.Presentation`.
- `UI` gains four factory methods. `SwingDemo` gains two pages and sidebar entries.
- `FrameClock` from the `add-animation-transitions` change becomes public so that the switch thumb can use it. That change is implemented but not archived, and must stay in place.
- New headless tests. No backend, database or dependency changes, and no breaking changes.
