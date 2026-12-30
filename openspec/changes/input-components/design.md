# Design

## Context

See `proposal.md` for motivation and live-UI verification findings (`HMS Component Demo` → `Select`).

Key facts observed in `SwingSelect.java`:
- `StyledSelect.centeredBaseline(g2, top, bottom)` treats its third parameter as a `bottom` y-coordinate (`top + (bottom - top - metrics.getHeight()) / 2 + metrics.getAscent()`).
- In `paintOutlined` (line 683), `centeredBaseline(g2, top + 6, height - top - 6)` passes a **height** (`height - 14`) instead of a bottom coordinate (`height`), pushing the value text upward by ~7 px compared to `FILLED`/`STANDARD` and the chevron arrow.
- In `paintArrow` (line 739), `int top = hasLabel ? 8 : 0` is applied unconditionally to all variants even though only `OUTLINED` has an 8 px floating-label top inset.
- In `paintValue`, `maxWidth` is `width - pad - 30`, which is slightly tight when `pad = 14` and arrow center is `width - pad - 7`.
- `showPopup()` calls `popup.show(toggle, 0, toggle.getHeight())` with no `ComponentListener`, `HierarchyBoundsListener`, or `HierarchyListener` attached to close or re-anchor `popup` when `toggle` or its ancestor window resizes/moves/hides. `popup` also does not enforce a minimum width equal to `toggle.getWidth()`.

## Goals / Non-Goals

**Goals:**
- Fix all text/chevron alignment math in `SwingSelect.StyledSelect` across `OUTLINED`, `FILLED`, and `STANDARD` variants at `SMALL` and `MEDIUM` sizes.
- Prevent stale floating dropdown popups when control or window geometry changes.
- Align popup minimum width with `toggle.getWidth()` while allowing wider option labels to expand naturally.
- Keep zero breaking changes to `Select` or `SwingSelect` public APIs.

**Non-Goals:**
- Changing `Select` / `SwingSelect` public method signatures or adding new props.
- Modifying `SwingDemo.componentRow` alignment for mixed-height rows (`Small` 40px vs `Medium` 56px), unless explicitly requested later.
- Refactoring other input components (`TextField`, `Checkbox`, `Switch`, `Slider`).

## Decisions

### Decision 1: Pass true `bottom` coordinate to `centeredBaseline`
- **Choice**: In `paintOutlined`, change `centeredBaseline(g2, top + 6, height - top - 6)` to `centeredBaseline(g2, top + 4, height - 2)` (Wait: symmetric content box from `top + 2` to `height - 2`, matching the border inset cleanly so value text and arrow sit at the exact same midpoint).
- **Rationale**: Fixes the root-cause bug in one line without changing the helper's contract.
- **Alternative considered**: Rewriting `centeredBaseline` to take `(top, boxHeight)` — rejected because `paintTextBlock` already passes `(top, bottom)` coordinates (`height - 4`).

### Decision 2: Variant-aware arrow vertical center
- **Choice**: Compute `int top = (variant == SelectVariant.OUTLINED && hasLabel) ? 8 : 0;` inside `paintArrow`.
- **Rationale**: Only `OUTLINED` reserves the top 8 px for the floating label notch; `FILLED` and `STANDARD` fill the full height.
- **Alternative considered**: Keep shared offset — rejected because it visibly shifts the arrow down on `FILLED`/`STANDARD`.

### Decision 3: Close popup on resize/move/hide instead of dragging/repositioning mid-animation
- **Choice**: While the popup is open (or via listeners attached lazily when showing and removed on close), listen to:
  - `toggle`'s `ComponentListener` (`componentResized`, `componentMoved`, `componentHidden`)
  - Ancestor `Window`'s `ComponentListener` (`componentResized`, `componentMoved`, `componentHidden`)
  - `toggle`'s `HierarchyBoundsListener` (`ancestorMoved`, `ancestorResized`)
  - `toggle`'s `HierarchyListener` (if `!toggle.isShowing()`)
  Any of these events calls `close()`.
- **Rationale**: Matches standard Swing/native combo-box and Material Menu UX (and avoids popup flicker/fighting with OS window drag/resize loops). Detaching listeners in `close()`/`popupMenuWillBecomeInvisible` prevents memory leaks when `Select` instances are discarded.
- **Alternative considered**: Calling `popup.setLocation(...)` / re-calling `popup.show(...)` on every resize event — rejected because Swing `JPopupMenu` recalculates heavyweight/lightweight popup type on `show`, causing flicker during continuous window drag/resize, and `MenuSelectionManager` can still desync.

### Decision 4: Match popup minimum width to `toggle.getWidth()`
- **Choice**: In `showPopup()`, after `rebuildPopup()`, compute `Dimension pref = popup.getPreferredSize(); popup.setPreferredSize(new Dimension(Math.max(pref.width, toggle.getWidth()), pref.height));` (resetting `popup.setPreferredSize(null)` first inside `rebuildPopup()` so shrinking a control or replacing long options doesn't leave a stale preferred size).
- **Rationale**: Guarantees the popup never looks narrower than the field and never gets stuck at an old larger width after options change or the control shrinks.

### Decision 5: Safe value text clipping width
- **Choice**: Compute the arrow left boundary from `pad` (`int arrowReserve = pad + 18;`) and clip `paintValue` to `width - pad - arrowReserve`, guaranteeing a clear gap before the chevron at both `SMALL` and `MEDIUM` sizes.

## Risks / Trade-offs

- **Risk**: Programmatic `toggle.setBounds(...)` or layout pass inside `showPopup()` could immediately trigger `componentResized` and close the popup right after opening. → **Mitigation**: Attach the geometry listeners *after* `popup.show(...)` (or via a simple `open` guard after initial `show`).
- **Risk**: Listener leak if a `Select` is hidden/removed while open without firing `popupMenuWillBecomeInvisible`. → **Mitigation**: Always detach window/component/hierarchy listeners inside `setOpenState(false)` (which runs on `close()`, cancel, and invisible events).
- **Trade-off**: Closing the popup on resize rather than live-repositioning means a user resizing the window while inspecting a dropdown has to click it again; this matches standard desktop UI behavior and completely eliminates stale floating popups.
