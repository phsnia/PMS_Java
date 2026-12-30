# Design

## Context

See `proposal.md` for motivation. Components of the kit are a contract plus a `Swing*` implementation with a `peer()`, setters that return the component, enums for options, and `UI` factories. Colors are read from `Theme` while painting.

Relevant facts found in the code:

- `SwingButton`, `SwingTextField` and `SwingSelect` return their natural size as maximum size. Button and text field have `fullWidth(true)` to lift the limit; `SwingSelect` has no such option.
- `Alert` and multi-line text fields get higher when they get narrower. Their height is only known once they have a width.
- `LoginScreen` builds its card with `GridBagConstraints` and uneven gaps. `SwingDemo` has three private helpers that cap heights or insert struts.

## Goals / Non-Goals

**Goals:**

- Short code for the common cases: form at the top, buttons at the right, table that fills the rest, cards side by side.
- Correct heights for wrapped text, also inside scroll areas.

**Non-Goals:**

- A CSS engine. Only options that a screen of this application can use are included.
- Replacing `BorderLayout` or `CardLayout`, which already do their job.

## Decisions

### Package

All four are in one package, `Components/Layout`, because they share a base panel and `Align`. The types `Box` and `Container` have the same names as `javax.swing.Box` and `java.awt.Container`. The MUI names are kept, as with `Dialog`; code that needs both writes one of them in full. Alternative: `Surface` and `PageContainer` - rejected because it hides the relation to MUI.

### API

| Component | Methods |
| --- | --- |
| Stack | `gap(int)`, `align(Align)`, `justify(Justify)`, `dividers(boolean)`, `add(JComponent...)`, `grow(JComponent)` |
| Grid | `columns(int)`, `gap(int)`, `gap(int rows, int columns)`, `align(Align)`, `add(JComponent)`, `add(JComponent, int span)`, `add(JComponent, GridSize)` |
| Box | `content(JComponent)`, `padding(int)`, `padding(int vertical, int horizontal)`, `color(BoxColor)`, `border(boolean)`, `rounded(int)` |
| Container | `content(JComponent)`, `maxWidth(ContainerWidth)`, `gutters(boolean)` |

- `Align` is `START`, `CENTER`, `END`, `STRETCH`. `Justify` is `START`, `CENTER`, `END`, `SPACE_BETWEEN`. `BoxColor` is `TRANSPARENT`, `BACKGROUND`, `SURFACE`.
- `GridSize.of(12).from(Breakpoint.MD, 6)`, `GridSize.grow()` and `GridSize.auto()` describe item sizes.
- `ui.stack()` is a column and `ui.row()` the same component as a row, so the direction needs no option of its own.
- Children are removed through `peer()`, as with any Swing panel.

### Pixels instead of spacing units

MUI multiplies spacing by 8. The kit uses pixels everywhere (`Theme.GAP` is 8), so `gap(16)` means 16 pixels. The method is called `gap` and not `spacing` so that MUI values are not copied by mistake.

### One layout manager for Stack and one for Grid

`SwingStack` and `SwingGrid` each implement `LayoutManager2`; Box and Container are simple enough to lay out one child themselves. Alternatives:

- `BoxLayout` and struts: has no gap, stretches in ways that need maximum sizes, and keeps a gap for hidden children.
- `GridBagLayout`: cannot start a new row by itself or change with the width.
- A layout library such as MigLayout: does most of this, but adds a dependency and a second style of API.

### Maximum sizes

- **Stack, across its direction:** stretching respects the maximum size, so a button in a column stays a button. Fields that should fill the column use `fullWidth(true)`.
- **Stack, `grow`:** ignores the maximum size, because the caller asked for it.
- **Grid, width:** an item is always as wide as its columns, even beyond its maximum size. This makes a `Select` line up with the fields around it. A button that should stay small uses `GridSize.auto()`.
- **Grid, height:** respects the maximum size, so a field beside a high panel does not become high.

### Minimum sizes

A stack needs minimum sizes to know what can shrink. Without a layout or a look and feel, Swing answers with the current size, so a text field that was 900 pixels wide kept that as its minimum. Buttons and checkboxes now need their natural size; text fields and selects can shrink to 80 pixels but keep their height. This is fixed in the components and not in the stack, because every other layout manager has the same problem.

### Height that depends on the width

Both layout managers first decide the width of each child, set it, and only then ask for the preferred height. A shared base panel, `LayoutPanel`, requests one more layout pass when its own width changes, because a parent asks for the height before the width is known. The final width must be the one used for measuring; otherwise components that react to a new width would request a layout again and again. A test counts the passes.

`LayoutPanel` also implements `Scrollable` and follows the width of a scroll area. Without this, a grid in a scroll area would keep its widest size and scroll sideways.

### Grid widths

Positions are calculated from the left edge of the grid and rounded once, instead of adding rounded column widths. Columns then line up across rows and the last one ends exactly at the right edge. The breakpoints use the width of the grid, because a page is often much narrower than the window (side bar, dialog). MUI uses the width of the window.

### LoginScreen as the first use

The nested stacks reproduce today's gaps exactly: 24 between header and form, 12 between the parts, 8 inside them, and 4 below the title. An image comparison before and after shows whether anything moved.

## Risks / Trade-offs

- [Most screens need only Stack; Grid, Box and Container have few uses today] -> They are kept small, and options without a use are left out.
- [`Box` and `Container` are easily imported from the wrong package] -> The compiler reports missing methods at once. The guide shows only the factories.
- [Measuring sets the size of children while a preferred size is requested] -> Needed for wrapped text. Only the width that the child will really get is used.
- [A `Select` cannot fill a column in a Stack] -> Use a Grid or `grow`. An option for `Select` belongs to a separate change.
- [Another change, `input-components`, recently edited `SwingSelect`] -> Only `getMinimumSize` is added there.
