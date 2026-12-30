# Spec Delta

## Purpose

Surrounds a component with space and an optional card look that follows the active theme.

## ADDED Requirements

### Requirement: Box padding
The presentation layer SHALL provide a box around one component. Application code SHALL be able to set the padding in pixels for all sides, or separately for top and bottom and for left and right, `0` by default. Negative padding SHALL be rejected.

#### Scenario: Padding on all sides
- **WHEN** a component of 100 by 40 pixels is put in a box with a padding of 16
- **THEN** the box prefers a size of 132 by 72 pixels and the component starts 16 pixels from the top and left

#### Scenario: Content replaced
- **WHEN** application code sets another component as the content
- **THEN** only the new component is shown

### Requirement: Box background
A box SHALL be transparent by default. It SHALL support the background and surface colors of the active theme and follow a theme change at runtime.

#### Scenario: Theme change
- **WHEN** the theme changes while a box with the surface color is visible
- **THEN** the box shows the surface color of the new theme

### Requirement: Box border and corners
A box SHALL be able to show a thin border in the border color of the active theme, and corners with a given radius. The area outside rounded corners SHALL show what is behind the box.

#### Scenario: Rounded card
- **WHEN** a box has the surface color, a border and a radius of 8
- **THEN** its corners show the color of the page behind it

#### Scenario: Border and content
- **WHEN** a border is shown on a box without padding
- **THEN** the content does not cover the border

### Requirement: Box sizing
The content of a box SHALL fill the space inside the padding. A box SHALL pass on the size limits of its content, so that it behaves in a stack or grid like the content itself.

#### Scenario: Wrapped text in a box
- **WHEN** a box with a long alert becomes narrower
- **THEN** the box becomes higher and all text is visible
