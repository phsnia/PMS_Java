# Proposal

## Why

The component kit cannot show a message inside a page, a placeholder or progress while data loads, or a dialog that follows the active theme. Screens use a plain status label, a "Loading..." text and the operating system's gray message boxes instead.

## What Changes

- Add an **Alert** modelled on the [MUI Alert](https://mui.com/material-ui/react-alert/): four severities, three variants, title, custom or hidden icon, an action, and a close button.
- Add a **Skeleton** modelled on the [MUI Skeleton](https://mui.com/material-ui/react-skeleton/): text, circular, rectangular and rounded shapes, pulse or wave animation, and a size that is set directly or taken from another component.
- Add **CircularProgress** and **LinearProgress** modelled on [MUI Progress](https://mui.com/material-ui/react-progress/): indeterminate and determinate, custom bounds, value label, colors; buffer and query for the linear one, size, thickness and visible track for the circular one.
- Add a **Dialog** modelled on the [MUI Dialog](https://mui.com/material-ui/react-dialog/): title, scrolling content, actions, dimmed backdrop, maximum widths, full width, full screen, non-modal and alert dialogs, with a fade when opening and closing.
- Add `success`, `info` and `warning` colors to every theme. Alert and Progress need them, and the palettes only have an accent and an error color today.
- Add `UI` factories, one demo page per component, a guide section for each, and regenerate `Swing-API.md`.

Out of scope:

- Replacing the existing `JOptionPane` calls, `FormDialog`, the "Loading..." text of `DataGrid` and the spinner of `Button`. These are follow-up changes once the components exist.
- `Avatar`. It is not part of this request, although an empty `Feedback/Avatar` folder exists.
- Alert: Snackbar and automatic hiding.
- Dialog: dragging, scrolling the whole page instead of the content, and custom transitions.
- Info, success and warning options for the existing `Button`, `Checkbox`, `Switch` and `Slider`.

## Capabilities

### New Capabilities

- `presentation/alert`: Message shown inside a page, with severity, appearance, action and close button.
- `presentation/skeleton`: Animated placeholder for content that is still loading.
- `presentation/progress`: Circular and linear indicators for work of known or unknown length.
- `presentation/dialog`: Themed dialog above the application window, with its focus, keyboard and closing behavior.

### Modified Capabilities

- `presentation/theming`: Every built-in palette also defines success, info and warning colors.

## Impact

- New packages `Alert`, `Skeleton`, `Progress` and `Dialog` under `Presentation/Components/Feedback`, using the `Feedback` folder that already exists.
- **BREAKING** for custom palettes: the `ThemePalette` constructor gains three required colors. The only callers are the three built-in themes, which are updated here.
- `Theme` gains three color methods and `UI` gains the factories. `SwingDemo` gains four pages.
- Uses `FrameClock` and `Transition` from `add-animation-transitions`, which is implemented but not archived.
- New headless tests. No backend, database or dependency changes.
