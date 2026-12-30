# Design

## Context

See `proposal.md` for motivation. Components of the kit are a contract plus a `Swing*` implementation, with enums for options, setters that return the component, colors read from `Theme` while painting, and `UI` factories.

Relevant facts found in the code:

- `ThemePalette` has no success, info or warning color. `Theme.refresh` replaces a color by looking it up in all palettes and taking the first match, so two equal colors in one palette can be mixed up after a theme change.
- `FrameClock` calls a callback once per display frame and stops its thread when nothing is animating. `SwingTransition` can fade a component, but not a whole window.
- `FormDialog` and the import preview use `JDialog`, which cannot be created in the headless tests.
- `MaterialIcon` already has `CHECK_CIRCLE`, `INFO`, `WARNING`, `ERROR` and `CLOSE`.

## Goals / Non-Goals

**Goals:**

- The MUI vocabulary, adapted to the API style of the kit.
- Dialog behavior that can be tested without a display.

**Non-Goals:**

- Moving existing screens to the new components. `Crud` asks for confirmation with a `Predicate` that must return at once, so replacing `JOptionPane` there needs its own API decision.
- A blocking `confirm(...)` helper.

## Decisions

### Packages and factories

Packages are `Components/Feedback/{Alert,Skeleton,Progress,Dialog}`, following the folders that already exist. Factories: `alert(message)`, `alert(severity, message)`, `skeleton()`, `skeleton(variant)`, `circularProgress()`, `linearProgress()`, `dialog(owner)`.

### Theme colors

`ThemePalette`, `ThemePalette.colors()` and `Theme` gain `success`, `info` and `warning` after `danger`:

| Theme | success | info | warning |
| --- | --- | --- | --- |
| Ant | `#15803D` | `#0277BD` | `#B45309` |
| Monokai | `#7FBF3F` | `#66D9EF` | `#FD971F` |
| Tokyo Night | `#9ECE6A` | `#7DCFFF` | `#E0AF68` |

Monokai's accent is the usual Monokai green, so its success color is a different green. Alternative: fixed colors inside Alert - rejected because the theming spec requires theme tokens and Progress needs the same colors.

### Alert

- API: `severity(AlertSeverity)`, `variant(AlertVariant)`, `color(AlertSeverity)` where `null` follows the severity, `title(String)`, `message(String)`, `icon(Icon)`, `showIcon(boolean)`, `action(JComponent)`, `onClose(Runnable)`, `closeText(String)`, `peer()`.
- Standard uses 12% of the severity color on the surface color, with the normal text color. Filled uses black or white text, whichever has more contrast; one of the two always reaches 4.5 to 1. The planned colors were calculated: the lowest value is 4.8 for filled and 6.9 for standard.
- Title and message are painted by a small wrapping text component, `WrappedText`, which Dialog also uses. Its height is calculated from the current width, and a width change triggers a new layout. Alternatives: HTML in a `JLabel` - rejected because messages would need escaping; `JTextArea` - rejected because measuring it at another width starts a new layout, which can repeat forever.
- The close button only calls the handler, as in MUI. This lets a screen hide the alert directly or with the existing collapse transition.

### Skeleton

- API: `variant(SkeletonVariant)`, `animation(SkeletonAnimation)`, `width(int)`, `height(int)`, `sizeOf(JComponent)`, `font(Font)`, `peer()`. `sizeOf` only reads the preferred size and never adds the component, because a Swing component can have only one parent.
- The color is 11% of the text color on the surface color, so it works in light and dark themes.
- The animation phase comes from the system clock and not from a start time, so all skeletons are in step without sharing state.

### Progress

- `CircularProgress` and `LinearProgress` are separate contracts as in MUI, with their own variant enums, because buffer and query have no meaning for a circle. They share `ProgressColor`.
- Common API: `variant`, `value(double)`, `bounds(min, max)`, `color`, `showLabel(boolean)`, `labelFormat(DoubleFunction<String>)`, `accessibleName`. Linear adds `valueBuffer`. Circular adds `size`, `thickness`, `showTrack`.
- Bounds are set together, as in `Slider`. `value(...)` does not change the variant, as in MUI.
- Value changes move over 200 ms from the position that is shown. Without a display the position is set directly.
- Alternative: `JProgressBar` with a custom UI - rejected because it has only `int` values, no circle and no buffer.

### Animation while visible

Skeleton and Progress start `FrameClock` when they become visible and stop when they are hidden or removed, using a hierarchy listener on `SHOWING_CHANGED`. The shared code is one small helper, `ShowingAnimation`, in `Components/Animation`, instead of three copies. Each frame repaints only the component itself.

### Dialog

**An overlay inside the window instead of `JDialog`.** The dialog is a component on the layered pane of the owner's window, covering all of it and painting the backdrop. This gives the MUI look, clicks on the backdrop, a fade with the existing transition, live theme changes, and tests without a display. Alternatives:

- Decorated `JDialog` as in `FormDialog`: simplest, but with the title bar of the operating system, no backdrop and no backdrop clicks.
- Transparent `JDialog` over the window: real modality, but it must follow the owner's size and position, and it repaints the whole window as a transparent surface on every frame.

**Modality.** Swing does not provide it for an overlay, so it is built from three parts, which were tried in a prototype:

- The overlay handles all mouse events, so nothing reaches the page.
- It is a focus cycle root, so Tab stays inside.
- It consumes key strokes at the end of the ancestor phase, before Swing looks for window shortcuts, menu accelerators and the default button. It must do so only when the key code of the stroke equals that of the event. Swing first tries an "extended" key code, and consuming that attempt would block Escape on some keyboard layouts.

A non-modal dialog leaves out all three, and its overlay accepts the mouse only inside the panel.

**API.** `title(String)`, `text(String)`, `content(JComponent)`, `actions(SwingButton...)`, `dividers(boolean)`, `maxWidth(DialogWidth)` with `XS, SM, MD, LG, XL, NONE`, `fullWidth(boolean)`, `fullScreen(boolean)`, `modal(boolean)`, `alert(boolean)`, `dismissible(boolean)`, `initialFocus(JComponent)`, `onClose(Consumer<DialogCloseReason>)`, `open()`, `close()`, `isOpen()`.

**Difference from MUI.** In MUI, Escape and backdrop clicks only call `onClose`, and the page must close the dialog. Here the dialog closes itself and then reports the reason, because components of this kit own their state. `dismissible(false)` replaces ignoring the event.

**Opening does not block.** Code that needs the answer goes into the action handlers.

**Enter.** Swing buttons only react to Space, and the window's default button is blocked, so the overlay binds Enter to press the focused button.

## Risks / Trade-offs

- [The dialog cannot be larger than its window] -> The content scrolls and a margin is kept, as in MUI.
- [Only the owner's window is blocked, not other windows of the application] -> The application has one main window. `FormDialog` still blocks all of them.
- [Code behind the dialog can still request the focus] -> The topmost modal dialog takes the focus back when it leaves the overlay to a component in the same window. Popups, such as an open drop-down, are exempt.
- [Screen readers do not get a new window event] -> Role, name and modal state are set and the focus moves into the dialog. This needs a check with a real screen reader, which is not part of the automated tests.
- [Many animated skeletons repaint on every frame] -> Only their own area is repainted. The tasks include measuring a page with 50 of them.
- [Longer `ThemePalette` constructor with positional colors] -> The three colors follow `danger`, and a test compares the values of each theme.
- [Depends on the unarchived `add-animation-transitions` change] -> Archive that change first.
