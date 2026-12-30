# Tasks

## 1. Stack

- [x] 1.1 Add `LayoutPanel` with the extra layout pass after a width change and the scroll area behavior. Verify with tests that a width change causes exactly one more pass, an unchanged width none, and that the panel follows the width of a scroll area but keeps its height.
- [x] 1.2 Add `Stack`, `SwingStack`, `Align` and `Justify`. Verify with `SwingStackTest`: every scenario of the stack spec, for columns and rows, including hidden and removed children, a button that is not stretched, shrinking to the minimum sizes, a long alert after a width change, and dividers in two themes.
- [x] 1.3 Add `UI.stack()` and `UI.row()`, a "Stack" demo page, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and by resizing the running demo.

## 2. Box and Container

- [x] 2.1 Add `Box`, `SwingBox` and `BoxColor`. Verify with `SwingBoxTest`: every scenario of the box spec, including colors after a theme change and transparent corners in painted pixels.
- [x] 2.2 Add `Container`, `SwingContainer` and `ContainerWidth`. Verify with `SwingContainerTest`: every scenario of the container spec, including the padding just below and at 600 pixels.
- [x] 2.3 Add `UI.box(content)` and `UI.container(content)`, a demo page for each, and guide sections. Verify with `UiSmokeTest`, by compiling the guide snippets, and in the running demo in a light and a dark theme.

## 3. Grid

- [x] 3.1 Add `Grid`, `SwingGrid`, `GridSize` and `Breakpoint` with spans, new rows, gaps, growing and natural items, and hidden items. Verify with `SwingGridTest`: every scenario of the columns, gaps, growing and hidden item requirements, and that columns line up at widths that 12 does not divide evenly.
- [x] 3.2 Add sizes for different widths and row heights. Verify with tests at 599, 600, 899 and 900 pixels, for rows with different heights, and for a grid in a scroll area whose items move to a new row.
- [x] 3.3 Add `UI.grid()`, a "Grid" demo page with a form and cards that change with the width, and a guide section. Verify with `UiSmokeTest`, by compiling the guide snippets, and by resizing the running demo.

## 4. First use and integration

- [x] 4.1 Rewrite the form of `LoginScreen` with the new components. Verify by comparing images of the screen before and after in every theme and at two window sizes, that Enter still moves from the email to the password and submits, and that the class has fewer lines than before.
- [x] 4.2 Rewrite the table in the "Layout" section of the guide so that it recommends the new components where they are simpler, and keeps `BorderLayout` and `CardLayout` where they are not. Regenerate `Swing-API.md` with docgen. Verify that a fresh run gives the same file.
- [x] 4.3 Run `./gradlew.bat test --console=plain`. Verify that all tests pass, and that a Stack with an Alert, a Grid and a table inside a Container is laid out correctly in the demo window and in an open Dialog.
