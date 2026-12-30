# Proposal

## Why

The custom-painted `SwingSelect` control has visible alignment defects and stale dropdown popup positioning when the control or its hosting window is resized or moved. Visual inspection of the live Swing demo (`HMS Component Demo` → `Select`) and review of `SwingSelect.java` confirmed that `OUTLINED` value text is shifted upward relative to the box center and chevron arrow, `FILLED`/`STANDARD` chevrons use an `OUTLINED`-specific top offset, and the `JPopupMenu` stays anchored at its original screen coordinates (and ignores control width) if layout geometry changes while open.

## What Changes

- Fix vertical alignment of the selected value/placeholder text inside `SwingSelect` for `OUTLINED` (fixing the `centeredBaseline` bottom-coordinate bug), ensuring value text and chevron arrow share the same visual center across all variants (`OUTLINED`, `FILLED`, `STANDARD`) and sizes (`SMALL`, `MEDIUM`).
- Fix `paintArrow` vertical centering so `FILLED` and `STANDARD` do not inherit the `OUTLINED` floating-label top notch offset.
- Fix `paintValue` clipping width so text cleanly stops before the chevron area with consistent padding.
- Keep the open dropdown popup synchronized with its anchor control: dismiss or reposition it when the control or its ancestor window moves, resizes, or hides, and size the popup width to at least match the control width.
- Add targeted unit tests in `SwingSelectTest` verifying alignment/geometry contracts and popup lifecycle on resize/move/hide.

## Capabilities

### New Capabilities
- `presentation/select-input`: Visual alignment, sizing, and dropdown popup positioning/dismissal behavior for the Swing `Select` input control.

### Modified Capabilities

## Impact

- **Code**: `src/main/java/com/example/pms_java/Presentation/Components/Select/SwingSelect.java`
- **Tests**: `src/test/java/com/example/pms_java/Presentation/Components/Select/SwingSelectTest.java` (create or extend)
- **Downstream consumers**: All `Select` usages benefit automatically with no public API changes (`ThemeSelector`, `CrudField`, `OrderListScreen`, `SwingDemo`, `SwingDataGrid`).
- **Breaking changes**: None.
