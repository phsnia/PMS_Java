# Proposal

## Why

Swing has no simple way to place components with even gaps, padding and alignment. Screens repeat `GridBagConstraints`, struts and maximum sizes by hand, and forms that stretch over the whole page are the most common surprise named in the usage guide.

## What Changes

- Add a **Stack** modelled on the [MUI Stack](https://mui.com/material-ui/react-stack/): a column or row with a gap, optional dividers, alignment, and children that take the remaining space.
- Add a **Grid** modelled on the [MUI Grid](https://mui.com/material-ui/react-grid/): 12 columns by default, items that span a number of columns, grow or keep their own width, automatic new rows, and spans that change with the available width.
- Add a **Box** modelled on the [MUI Box](https://mui.com/material-ui/react-box/): padding, background from the theme, border and rounded corners around one component.
- Add a **Container** modelled on the [MUI Container](https://mui.com/material-ui/react-container/): keeps its content centered and no wider than a chosen maximum, with side padding.
- Add the `UI` factories `stack()`, `row()`, `grid()`, `box(content)` and `container(content)`.
- Rewrite the form of `LoginScreen` with the new components as the first real use. Its look and behavior stay the same.
- Add one demo page per component, rewrite the "Layout" section of the guide, and regenerate `Swing-API.md`.

Out of scope:

- Stack: reversed directions, wrapping, and options that change with the width.
- Grid: offsets, row spans, custom breakpoints, and options other than the item size that change with the width.
- Box: margins, shadows, fixed sizes and free styling as with the MUI `sx` property.
- Container: the `fixed` option.
- Image List and Masonry.
- Moving the other screens, `FormDialog` and the internals of existing components to the new layouts.

## Capabilities

### New Capabilities

- `presentation/stack`: Places components in one row or column with gaps, alignment and shared remaining space.
- `presentation/grid`: Places components in columns and rows that adapt to the available width.
- `presentation/box`: Surrounds a component with padding, a theme background and a border.
- `presentation/container`: Centers page content and limits its width.

### Modified Capabilities

None.

## Impact

- New package `Presentation/Components/Layout` for all four components.
- `UI` gains five factory methods, and `SwingDemo` gains four pages.
- `SwingButton`, `SwingCheckbox`, `SwingSelect` and `SwingTextField` report a real minimum size. Before, a text field could never shrink again after it had grown, and the others could be squashed.
- The page frame of `SwingDemo` uses the new layouts, because it did not follow the window width.
- `LoginScreen` changes internally. Its public API does not.
- The names `Box` and `Container` also exist in `javax.swing` and `java.awt`. Screens normally only use the factories, so they rarely need either import.
- New headless tests. No backend, database or dependency changes, and no breaking changes.
