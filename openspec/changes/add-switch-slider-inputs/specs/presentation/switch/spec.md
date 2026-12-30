# Spec Delta

## Purpose

Lets users turn a single setting on or off with immediate effect, using a control that looks and behaves like the other inputs of the component kit.

## ADDED Requirements

### Requirement: Switch state
The presentation layer SHALL provide a switch that is either on or off and starts off. Application code SHALL be able to read and set the state at any time.

#### Scenario: Default state
- **WHEN** a switch is created without further configuration
- **THEN** it is off, enabled, not required, medium sized, and uses the primary color

#### Scenario: Set the state from code
- **WHEN** application code turns the switch on
- **THEN** the switch is shown as on and reports that it is on

### Requirement: Switch change notification
A switch SHALL call its change handler once with the new state each time the user toggles it. It SHALL NOT call the handler when application code sets the state.

#### Scenario: User toggles
- **WHEN** the user clicks a switch that is off
- **THEN** the switch turns on and the handler is called once with the on state

#### Scenario: State set from code
- **WHEN** application code changes the state
- **THEN** the handler is not called

### Requirement: Switch label
A switch SHALL support a text label placed after the control by default, or before it. Clicking the label SHALL toggle the switch. A required switch SHALL show an asterisk after its label.

#### Scenario: Click the label
- **WHEN** the user clicks the label of an enabled switch
- **THEN** the switch toggles

#### Scenario: Label before the control
- **WHEN** the label is placed before the control
- **THEN** the text is shown to the left of the control

#### Scenario: Required
- **WHEN** a labelled switch is marked as required
- **THEN** an asterisk in the error color follows the label

### Requirement: Switch appearance
A switch SHALL support small and medium sizes and the default, primary, secondary and error colors. The color SHALL apply to the on state. All colors SHALL come from the active theme and follow a theme change at runtime.

#### Scenario: Theme change
- **WHEN** the active theme changes while a switch that is on is visible
- **THEN** the switch is shown in the matching color of the new theme

#### Scenario: Invalid option
- **WHEN** application code passes no color or no size
- **THEN** the call fails and the previous appearance is kept

### Requirement: Switch motion
When the state of a visible switch changes, its thumb SHALL move smoothly to the other side. The new state SHALL be reported immediately, without waiting for the motion.

#### Scenario: Toggle while visible
- **WHEN** the user toggles a visible switch
- **THEN** the handler is called at once and the thumb then slides to the new side

#### Scenario: Toggle again during the motion
- **WHEN** the user toggles the switch again while the thumb is moving
- **THEN** the thumb turns back from its current position without jumping

#### Scenario: Set before being shown
- **WHEN** the state is set before the switch is visible
- **THEN** the switch first appears with the thumb already in its final position

### Requirement: Switch keyboard and accessibility
An enabled switch SHALL be reachable with Tab, show a visible focus indicator, and toggle with Space. It SHALL expose its label and its on or off state to assistive technology. A disabled switch SHALL ignore mouse and keyboard input.

#### Scenario: Toggle with the keyboard
- **WHEN** a switch has focus and the user presses Space
- **THEN** it toggles and the handler is called

#### Scenario: Disabled
- **WHEN** the user clicks a disabled switch
- **THEN** its state does not change and the handler is not called

#### Scenario: Switch without a visible label
- **WHEN** application code gives an unlabelled switch an accessible name
- **THEN** assistive technology reads that name
