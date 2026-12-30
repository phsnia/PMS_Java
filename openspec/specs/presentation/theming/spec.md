# presentation/theming Specification

## Purpose

Defines selectable visual themes for the Swing presentation layer, including the built-in Ant, Tokyo Night, and Monokai palettes and runtime switching through a theme selector.

## Requirements

### Requirement: Built-in theme catalog
The presentation layer SHALL provide at least three named themes: `Ant` (light, default), `Tokyo Night` (dark), and `Monokai` (dark). Each theme SHALL define a complete palette of background, surface, border, text, muted text, accent, danger, table header, and alternating table row colors.

#### Scenario: Catalog exposes built-in themes
- **WHEN** the theme catalog is queried
- **THEN** it contains Ant, Tokyo Night, and Monokai themes with distinct non-null palettes

#### Scenario: Ant is the default
- **WHEN** the presentation layer starts without an explicit theme selection
- **THEN** the active palette is Ant

### Requirement: Theme selector control
The `Presentation` layer SHALL provide a `ThemeSelector` control that lists every available theme, shows the active theme as selected, and notifies the theme manager when the user selects a different theme. The selector SHALL be obtainable through the presentation component factory (`UI`).

#### Scenario: Selecting a theme
- **WHEN** the user selects Tokyo Night in the ThemeSelector
- **THEN** the active theme changes to Tokyo Night and the selector reflects Tokyo Night as selected

### Requirement: Runtime theme application
Changing the active theme SHALL update the Swing UI defaults and restyle already-visible presentation windows without restarting the application. Custom-painted components SHALL read colors from the active palette when painting.

#### Scenario: Switch to dark theme at runtime
- **WHEN** the active theme changes from Ant to Tokyo Night while a window is visible
- **THEN** the window's backgrounds, text, borders, controls, and custom components use the Tokyo Night palette and are repainted

### Requirement: Theme token access
Presentation components SHALL obtain colors and visual tokens from the active theme rather than hard-coded `Theme` constants, so newly created and existing components stay consistent after a theme change.

#### Scenario: Newly created component uses active theme
- **WHEN** a component is constructed after Tokyo Night is selected
- **THEN** its colors come from the Tokyo Night palette
