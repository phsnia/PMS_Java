# Spec Delta

## Purpose

Shows a short message about the result or state of something inside a page, without interrupting the user or taking the keyboard focus.

## ADDED Requirements

### Requirement: Alert content
The presentation layer SHALL provide an alert that shows a message and an optional title above it. The alert SHALL fill the available width, wrap long text, and grow in height so that no text is cut off.

#### Scenario: Long message in a narrow page
- **WHEN** an alert with a long message is placed in a narrow container
- **THEN** the message wraps and every line is visible

#### Scenario: Message changes
- **WHEN** application code replaces a one-line message with a longer one
- **THEN** the alert grows to fit the new text

### Requirement: Alert severity
An alert SHALL have the severity success, info, warning or error, with success as the default. Each severity SHALL have its own icon and theme color. Application code SHALL be able to use the color of another severity without changing the icon.

#### Scenario: Default severity
- **WHEN** an alert is created with only a message
- **THEN** it shows the success icon in the success color

#### Scenario: Color of another severity
- **WHEN** a success alert is given the warning color
- **THEN** it keeps the success icon and uses the warning color

### Requirement: Alert variants
An alert SHALL support the standard variant with a tinted background, which is the default, the outlined variant with a border, and the filled variant with a solid background. Text SHALL have a contrast ratio of at least 4.5 to 1 in every variant, severity and built-in theme.

#### Scenario: Readable in every theme
- **WHEN** any severity is shown in any variant and any built-in theme
- **THEN** the contrast between the text and its background is at least 4.5 to 1

#### Scenario: Theme change
- **WHEN** the active theme changes while an alert is visible
- **THEN** its background, border, icon and text use the colors of the new theme

### Requirement: Alert icon
Application code SHALL be able to replace the icon of an alert or hide it. When the icon is hidden, the text SHALL use its space.

#### Scenario: Hidden icon
- **WHEN** the icon is hidden
- **THEN** no icon is shown and the message starts at the left padding of the alert

### Requirement: Alert action and close button
An alert SHALL support one action component at its right side. When a close handler is set and there is no action, it SHALL show a close button instead. Pressing the close button SHALL call the handler, and the application SHALL decide whether and how to remove the alert.

#### Scenario: Close button
- **WHEN** a close handler is set and the user presses the close button
- **THEN** the handler is called once and the alert stays until the application hides it

#### Scenario: Action replaces the close button
- **WHEN** both an action and a close handler are set
- **THEN** only the action is shown

### Requirement: Alert accessibility
An alert SHALL never take the keyboard focus when it appears. Its action and close button SHALL be reachable with Tab. It SHALL expose the alert role and a name that contains the severity, the title and the message, so that the meaning does not depend on color.

#### Scenario: Alert appears while typing
- **WHEN** an alert is shown while a text field has the focus
- **THEN** the text field keeps the focus

#### Scenario: Name for assistive technology
- **WHEN** an error alert has the message "Could not save"
- **THEN** its accessible name contains both "Error" and "Could not save"
