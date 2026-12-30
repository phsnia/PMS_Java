# Tasks

## 1. Fix Select alignment and text clipping

- [x] 1.1 Fix `SwingSelect.StyledSelect.paintOutlined` to pass the bottom coordinate (`height - 2`) instead of a height (`height - top - 6`) to `centeredBaseline`, and verify value text aligns with the box center and chevron across `SMALL` and `MEDIUM` sizes in unit tests.
- [x] 1.2 Update `paintArrow` to apply the 8 px top offset only for `OUTLINED` with a label, and verify `FILLED` and `STANDARD` chevrons center across the full control height.
- [x] 1.3 Standardize `paintValue` clipping width (`width - pad - (pad + 18)`) so long labels never overlap the chevron arrow at `SMALL` or `MEDIUM` size, and verify via headless render tests in `SwingSelectTest`.

## 2. Fix Select dropdown popup positioning and width

- [x] 2.1 In `SwingSelect`, reset `popup.setPreferredSize(null)` in `rebuildPopup()` and set popup preferred width to `Math.max(pref.width, toggle.getWidth())` in `showPopup()`; verify in `SwingSelectTest` that wide selects get a matching minimum popup width and long options expand without clipping.
- [x] 2.2 Attach geometry listeners (`ComponentListener` on `toggle` and its ancestor `Window`, `HierarchyBoundsListener`, and `HierarchyListener`) when opening the popup and detach them in `setOpenState(false)`, closing the popup on resize, move, or hide; verify in `SwingSelectTest` that resizing/moving/hiding closes an open popup and sets `isOpen()` to `false`.

## 3. End-to-end verification

- [x] 3.1 Run `.\grad.bat test` and verify all tests pass with zero regressions.
- [x] 3.2 Launch `.\grad.bat demo`, open the `Select` page, verify `OUTLINED`/`FILLED`/`STANDARD` alignment and resize/move popup dismissal visually with `flameshot-screenshot` + `windows-ui`.
