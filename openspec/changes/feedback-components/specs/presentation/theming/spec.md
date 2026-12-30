# Spec Delta

## MODIFIED Requirements

### Requirement: Built-in theme catalog
The presentation layer SHALL provide at least three named themes: `Ant` (light, default), `Tokyo Night` (dark), and `Monokai` (dark). Each theme SHALL define a complete palette of background, surface, border, text, muted text, accent, danger, success, info, warning, table header, and alternating table row colors. The accent, danger, success, info, and warning colors of a theme SHALL differ from each other.

#### Scenario: Catalog exposes built-in themes
- **WHEN** the theme catalog is queried
- **THEN** it contains Ant, Tokyo Night, and Monokai themes with distinct non-null palettes

#### Scenario: Ant is the default
- **WHEN** the presentation layer starts without an explicit theme selection
- **THEN** the active palette is Ant

#### Scenario: Status colors can be told apart
- **WHEN** the accent, danger, success, info, and warning colors of a built-in theme are compared
- **THEN** no two of them are equal
