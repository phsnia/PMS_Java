# Spec Delta

## Purpose

Lets users choose a number, or a start and an end, from a bounded range by dragging or with the keyboard, without typing or validating text.

## ADDED Requirements

### Requirement: Slider value and bounds
The presentation layer SHALL provide a slider that holds a number between a minimum and a maximum, `0` and `100` by default, and starts at the minimum. Values outside the bounds SHALL be moved to the nearest bound, also when the bounds change later.

#### Scenario: Value outside the bounds
- **WHEN** application code sets the value 150 on a slider from 0 to 100
- **THEN** the slider reports 100

#### Scenario: Bounds change
- **WHEN** a slider at 80 gets the bounds 0 to 50
- **THEN** it reports 50

#### Scenario: Invalid bounds
- **WHEN** application code sets a minimum that is not below the maximum, or a value that is not a finite number
- **THEN** the call fails with an illegal-argument error and the slider is unchanged

### Requirement: Slider step
User input SHALL select only values that are a whole number of steps from the minimum, plus the maximum itself. The step SHALL be `1` by default and SHALL accept decimals. Reported values SHALL NOT contain floating-point noise.

#### Scenario: Drag between two steps
- **WHEN** the user drags the thumb of a slider with step 10 to the position of 34
- **THEN** the slider reports 30

#### Scenario: Decimal step
- **WHEN** the user moves a slider from 0 with step 0.1 three steps up
- **THEN** it reports exactly 0.3

#### Scenario: Invalid step
- **WHEN** application code sets a step of zero or less
- **THEN** the call fails with an illegal-argument error and the previous step is kept

### Requirement: Slider range
A slider SHALL support a start and an end value with two thumbs, and the start SHALL never be greater than the end. When the user moves one thumb past the other, the thumbs SHALL swap roles and the movement SHALL continue.

#### Scenario: Range set in reverse
- **WHEN** application code sets the values 70 and 20
- **THEN** the slider reports the range 20 to 70

#### Scenario: Thumbs cross
- **WHEN** the user drags the start thumb of the range 20 to 40 to 60
- **THEN** the slider reports the range 40 to 60 and the drag continues with the end thumb

### Requirement: Slider marks
A slider SHALL be able to show a mark at every step, or at chosen values with optional labels. It SHALL support allowing only the marked values.

#### Scenario: Labelled marks
- **WHEN** marks are set at 0 labelled "0°C" and at 100 labelled "100°C"
- **THEN** both marks are shown at their positions with their labels fully visible

#### Scenario: Only marked values
- **WHEN** only the marks 0, 20, 37 and 100 are allowed and the user clicks at the position of 30
- **THEN** the slider reports 37

#### Scenario: Too many marks to draw
- **WHEN** a mark at every step would leave less than a few pixels between marks
- **THEN** the marks are not drawn and every step can still be selected

### Requirement: Slider value label
A slider SHALL support a label that shows the value at the thumb: never, which is the default, while the thumb is hovered, focused or dragged, or always. The text SHALL be customizable. Showing the label SHALL NOT move surrounding components.

#### Scenario: Shown on interaction
- **WHEN** the label is set to appear on interaction and the user drags the thumb
- **THEN** the label follows the thumb with the current value and disappears after the pointer and focus leave

#### Scenario: Custom text
- **WHEN** the label format turns 30 into "30°C"
- **THEN** the label shows "30°C"

### Requirement: Slider pointer input
Pressing on the track SHALL move the nearest thumb there and start a drag. The thumb SHALL follow the pointer while the button is held, also outside the slider. The mouse wheel SHALL NOT change the value, so that scrolling a page is safe.

#### Scenario: Click on the track
- **WHEN** the user presses near the end of the track of the range 20 to 40
- **THEN** the end thumb moves there

#### Scenario: Drag outside
- **WHEN** the user drags beyond the end of the slider
- **THEN** the value stays at the maximum until the pointer comes back

### Requirement: Slider keyboard and accessibility
Each thumb SHALL be reachable with Tab and show a visible focus indicator. Arrow keys SHALL move it by one step, Shift with an arrow key and Page Up or Page Down by the larger step, `10` by default, and Home and End to the bounds. Each thumb SHALL expose its name, value and bounds to assistive technology.

#### Scenario: Arrow keys
- **WHEN** a thumb at 30 with step 1 has focus and the user presses Right or Up
- **THEN** the value becomes 31

#### Scenario: Larger step
- **WHEN** a thumb at 30 has focus and the user presses Page Up
- **THEN** the value becomes 40

#### Scenario: Keys with marked values only
- **WHEN** only marked values are allowed and the user presses an arrow key
- **THEN** the thumb moves to the next marked value

### Requirement: Slider change notification
A slider SHALL call its change handler when user input changes the value, and its commit handler once when the interaction ends with a different value: on mouse release, or after each key press. Changes made by application code SHALL NOT call either handler.

#### Scenario: Drag
- **WHEN** the user drags from 10 to 30 with step 10 and releases
- **THEN** the change handler is called for 20 and 30, and the commit handler once for 30

#### Scenario: Press without a change
- **WHEN** the user presses and releases on a thumb without moving it to another value
- **THEN** neither handler is called

### Requirement: Slider orientation and appearance
A slider SHALL support horizontal and vertical orientation, with the minimum at the left or at the bottom, small and medium sizes, and the primary, secondary and error colors. Colors SHALL follow the active theme at runtime. A disabled slider SHALL look inactive and ignore all input.

#### Scenario: Vertical
- **WHEN** the user drags the thumb of a vertical slider up
- **THEN** the value increases

#### Scenario: Disabled
- **WHEN** the user presses on the track of a disabled slider
- **THEN** the value does not change and no handler is called

#### Scenario: Theme change
- **WHEN** the active theme changes
- **THEN** the track, thumbs, marks and labels use the colors of the new theme
