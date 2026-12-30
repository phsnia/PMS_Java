# Tasks

## 1. Theme model and palettes

- [x] 1.1 Add immutable `ThemePalette` record in `Presentation/Components/Core` with all palette tokens from design; verify it compiles and has no mutable fields.
- [x] 1.2 Add `AntTheme` (current light values) and `TokyoNightTheme` (dark values) palette definitions; verify unit test asserts both have non-null tokens and distinct background/accent colors.
- [x] 1.3 Add `ThemeRegistry` holding Ant and Tokyo Night in order with lookup by id/display name; verify unit test covers listing and lookup, including unknown id rejection.
- [x] 1.4 Add `ThemeManager` defaulting to Ant with `current()`, `setTheme(id)`, `list()`, and test-friendly `reset()`; verify unit tests cover default selection and switching.

## 2. Theme facade and runtime refresh

- [x] 2.1 Refactor `Theme` into a facade with palette accessors (`background()`, `surface()`, `border()`, `text()`, `mutedText()`, `accent()`, `danger()`, `tableHeader()`, `tableAlternate()`), delegating to `ThemeManager.current()`; verify existing code compiles after migrating references.
- [x] 2.2 Update `Theme.install()` to apply UIManager defaults from the active palette; verify unit test (headless) asserts UIManager colors match the selected theme after switching.
- [x] 2.3 Add `Theme.refresh(Component)` and window-wide refresh invoked by `ThemeManager.setTheme`, handling EDT dispatch and repainting; verify a test constructs a styled component, switches theme, and observes updated colors.
- [x] 2.4 Replace static `Theme.*` color references in all `Presentation` components/screens (`SwingApp`, `LoginScreen`, `MainScreen`, `OrderListScreen`, `SwingDemo`, chart/dashboard/file-drop/import-export components) with accessors and paint-time reads; verify grep finds no palette color constants usage and existing presentation tests pass.

## 3. ThemeSelector UI

- [x] 3.1 Add `ThemeSelector` Swing component backed by existing `DropMenu` listing registry themes and selecting the active one; verify unit test on EDT checks items, initial selection, and that selecting Tokyo Night updates `ThemeManager`.
- [x] 3.2 Expose `themeSelector()` from `UI`; verify factory test in `UiSmokeTest` creates a non-null selector.
- [x] 3.3 Wire `ThemeSelector` into `SwingLauncher` (and `SwingDemo` header) via `SwingApp.addHeaderAction`; verify compilation and that `./gradlew runUiDemo` starts without runtime errors manually.

## 4. Integration verification

- [x] 4.1 Add a runtime-switch test covering a component tree with labels, table, buttons, and custom-painted component before/after switching Ant ↔ Tokyo Night; verify `./gradlew test` passes.
- [x] 4.2 Run full `./gradlew test` and review grep audit for hard-coded palette colors in `Presentation`; verify all tests pass and remaining hard-coded colors are intentional theme-independent values.
