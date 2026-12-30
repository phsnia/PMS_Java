# Spec Delta

## Purpose

Shows the outline of content that is still loading, so that a page keeps its layout and feels responsive before the data arrives.

## ADDED Requirements

### Requirement: Skeleton shapes
The presentation layer SHALL provide a skeleton in the shape of a line of text, which is the default, a circle, a rectangle, or a rounded rectangle.

#### Scenario: Default shape
- **WHEN** a skeleton is created without further configuration
- **THEN** it has the shape of a line of text and pulses

#### Scenario: Circle
- **WHEN** a circular skeleton is 40 by 40 pixels
- **THEN** a circle with a diameter of 40 pixels is shown and its corners are transparent

### Requirement: Skeleton size
Application code SHALL be able to set the width and height of a skeleton. A dimension that is not set SHALL fill the available width, and SHALL match the height of a line of text in the skeleton's font. Negative sizes SHALL be rejected.

#### Scenario: Text height
- **WHEN** a text skeleton without a height uses the title font
- **THEN** it takes the same height as a line of text in that font

#### Scenario: Invalid size
- **WHEN** application code sets a negative width
- **THEN** the call fails with an illegal-argument error and the size is unchanged

### Requirement: Size taken from a component
Application code SHALL be able to give a skeleton the size of an existing component, without displaying or changing that component. A size that is set directly SHALL take precedence.

#### Scenario: Placeholder for a button
- **WHEN** a skeleton takes its size from a button
- **THEN** it has the preferred size of that button, and the button stays where it was

### Requirement: Skeleton animation
A skeleton SHALL support a pulse, which is the default, a wave that moves across it, or no animation. Skeletons that are visible together SHALL animate in step. A skeleton that is not visible SHALL NOT use processing time for its animation.

#### Scenario: Several skeletons
- **WHEN** three pulsing skeletons are added to a page at different moments
- **THEN** they become lighter and darker at the same time

#### Scenario: Page hidden
- **WHEN** the page that contains an animated skeleton is hidden or removed
- **THEN** its animation stops, and it continues when the page is shown again

### Requirement: Skeleton theming and accessibility
A skeleton SHALL be visible against the background and surface colors of every built-in theme and follow a theme change. It SHALL NOT be focusable and SHALL NOT react to the mouse.

#### Scenario: Dark theme
- **WHEN** the active theme changes from Ant to Tokyo Night
- **THEN** the skeleton changes its color and can still be distinguished from the surface

#### Scenario: Keyboard
- **WHEN** the user moves through a page with Tab
- **THEN** skeletons are skipped
