# Proposal

## Why

The Swing presentation layer currently has a single hard-coded light theme in `Theme` (static color/font constants). Users cannot switch visual themes, and adding dark mode later would require scattering color changes across components.

## What Changes

- Introduce a theme strategy abstraction (`ThemePalette` + `Theme` facade) so each theme is an immutable set of design tokens.
- Add built-in themes: **Ant** (light, matching the current look), **Tokyo Night** (dark), and **Monokai** (dark).
- Add a `ThemeSelector` Swing component (exposed through `UI`) that lists available themes and applies the selected one at runtime.
- Replace direct static `Theme` field reads in presentation components with theme-token accessors so a theme change updates existing screens.
- Re-apply `UIManager` defaults and repaint the live Swing tree when the selected theme changes.

Out of scope: persisting the selected theme across restarts, custom user-defined themes, additional Look & Feel libraries, web/API changes.

## Capabilities

### New Capabilities

- `presentation/theming`: Theme tokens, built-in Ant, Tokyo Night, and Monokai palettes, theme selection UI, and runtime theme application in the Swing presentation layer.

### Modified Capabilities

None.

## Impact

- New classes under `com.example.pms_java.Presentation.Components.Core` (theme palette, registry, manager/facade, selector component).
- Existing presentation components that reference `Theme` constants updated to token accessors.
- `UI` gains a factory for the selector; `SwingApp` header/layout and `SwingLauncher` can host it.
- Tests for theme palettes, selector behavior, and component token usage.
