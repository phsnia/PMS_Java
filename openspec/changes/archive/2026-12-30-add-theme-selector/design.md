# Design

## Context

See `proposal.md` for motivation. Today `Presentation/Components/Core/Theme.java` exposes static `Color` constants (`BACKGROUND`, `SURFACE`, `BORDER`, `TEXT`, `MUTED_TEXT`, `ACCENT`, `DANGER`), fonts/spacing, and `install()`, which sets UIManager defaults. Components read these constants both when constructing peers and when painting. `SwingApp` calls `Theme.install()` in its constructor; `SwingLauncher` and `SwingDemo` call it at startup. There is no theme abstraction, no dark palette, and no selector.

## Goals / Non-Goals

**Goals:**
- Strategy-based palettes with a stable facade for existing code.
- Runtime switching on the Swing EDT with live repaint/restyle.
- Consistent component pattern: token access through `Theme` accessors, selector exposed via `UI`.

**Non-Goals:**
- Persisting selection, OS dark-mode detection, third-party Look & Feel libraries, or web-side theming.
- Per-window theme overrides or user-authored themes.

## Decisions

**Strategy pattern for palettes.** Introduce an immutable `ThemePalette` record (id, display name, background, surface, border, text, mutedText, accent, danger, tableHeader, tableAlternate). `AntTheme` and `TokyoNightTheme` are concrete palette definitions. `ThemeRegistry` holds the ordered built-in list and lookup by id/name. Alternative considered: subclassing `Theme` per theme; rejected because components reference a single global `Theme` and static constants cannot be swapped cleanly.

**Facade + manager for active theme.** Keep `Theme` as the single facade used by components, but replace static color fields with accessors (`Theme.background()`, `Theme.surface()`, etc.) that delegate to the current `ThemePalette` held by a `ThemeManager`. `ThemeManager` exposes `current()`, `setTheme(id)` (validates id, updates state, invokes `Theme.install()` to reapply UIManager defaults, then refreshes windows), and `list()`. Default is Ant. Alternative: pass palette through UI/components; rejected as invasive across every constructor and test.

**Selector component.** `ThemeSelector` is a Swing component built from the existing `DropMenu` component (no extra Look & Feel). It reads `ThemeRegistry` entries, selects the active theme, and calls `ThemeManager.setTheme(...)` on selection. Exposed as `UI.themeSelector()` following the existing factory convention. `SwingLauncher`/`SwingDemo` can add it to the header via `SwingApp.addHeaderAction(...)`.

**Runtime restyle.** Components must read palette colors dynamically: constructor-time assignments use accessors, and `paintComponent` overrides call accessors inside paint. `ThemeManager.setTheme` runs on the EDT, calls `Theme.install()` to update UIManager entries, then walks all `Window`s and invokes a `Theme.refresh(Component)` helper that re-applies token colors to known containers/peers and calls `revalidate`/`repaint`. Alternative: rebuild all windows on theme change; rejected as disruptive and state-losing.

**Fonts and spacing remain global constants** (`Theme.FONT`, `Theme.GAP`, etc.) because both themes share typography and layout metrics.

## Risks / Trade-offs

- [Hard-coded colors missed in existing components] → audit all `Theme.` references and `new Color(...)` literals in `Presentation`; replace palette colors with accessors; add tests that a theme change updates representative components.
- [Global mutable theme leaks between unit tests] → provide `ThemeManager.reset()` (restores Ant) and call in test setup/teardown.
- [UIManager updates do not restyle already-created native Swing peers] → `Theme.refresh(Component)` recursively reapplies background/foreground/font to standard containers and tables; custom components read tokens in paint.
- [Swing thread safety] → enforce theme changes on EDT (`SwingUtilities.invokeLater` when needed) and document selector behavior.
- [Not every color token maps to every Look & Feel] → best-effort UIManager keys plus explicit component colors; visual acceptance via `runUi` / `runUiDemo`.

## Migration Plan

1. Add palette, registry, manager, and `Theme` accessor facade with Ant matching current values.
2. Refactor components/screens to use accessors and runtime refresh.
3. Add ThemeSelector and wire into launcher/header.
4. Add tests; rollback is removing new classes and restoring static `Theme` constants.
