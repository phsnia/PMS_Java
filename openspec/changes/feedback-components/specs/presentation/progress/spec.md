# Spec Delta

## Purpose

Shows that work is going on, and how much of it is done when that is known, as a circle or as a bar.

## ADDED Requirements

### Requirement: Indeterminate progress
The presentation layer SHALL provide a circular and a linear progress indicator. Both SHALL be indeterminate by default and animate continuously while they are visible. An indicator that is not visible SHALL NOT use processing time for its animation.

#### Scenario: Unknown duration
- **WHEN** an indicator is shown without further configuration
- **THEN** it animates until it is hidden or changed

#### Scenario: Indicator hidden
- **WHEN** the page that contains the indicator is hidden or removed
- **THEN** its animation stops, and it continues when the page is shown again

### Requirement: Determinate progress
Both indicators SHALL be able to show a value between a minimum and a maximum, `0` and `100` by default. Values outside the bounds SHALL be moved to the nearest bound. A minimum that is not below the maximum, or a value that is not finite, SHALL be rejected.

#### Scenario: Custom bounds
- **WHEN** the bounds are 0 to 8 and the value is 2
- **THEN** a quarter of the indicator is filled

#### Scenario: Value above the maximum
- **WHEN** application code sets the value 120 with the default bounds
- **THEN** the indicator reports 100 and is completely filled

#### Scenario: Invalid bounds
- **WHEN** application code sets the bounds 10 to 10
- **THEN** the call fails with an illegal-argument error and the bounds are unchanged

### Requirement: Smooth value changes
A visible determinate indicator SHALL move to a new value within about 200 milliseconds instead of jumping. The new value SHALL be reported immediately. A change during the movement SHALL continue from the position that is shown.

#### Scenario: Frequent updates
- **WHEN** the value changes from 20 to 40 and, during the movement, to 60
- **THEN** the filled part grows to 60 without jumping or going back

### Requirement: Linear buffer and query
The linear indicator SHALL support a buffer variant that shows a second value behind the first one, and a query variant that runs the indeterminate animation in the opposite direction.

#### Scenario: Buffer
- **WHEN** the value is 30 and the buffer value is 60 in the buffer variant
- **THEN** the bar is filled to 30, shown lighter up to 60, and dotted after that

#### Scenario: Buffer below the value
- **WHEN** the buffer value is lower than the value
- **THEN** no lighter part is shown and the bar is filled to the value

### Requirement: Circular size and track
Application code SHALL be able to set the diameter, `40` pixels by default, and the line thickness of the circular indicator, and to show the full circle behind it. A size or thickness of zero or less SHALL be rejected.

#### Scenario: Visible track
- **WHEN** the track is shown and the value is 25
- **THEN** a quarter of the circle has the full color and the rest a lighter one

#### Scenario: Invalid size
- **WHEN** application code sets a size of zero
- **THEN** the call fails with an illegal-argument error and the size is unchanged

### Requirement: Progress value label
Both indicators SHALL be able to show the value as text, inside the circle or to the right of the bar. The text SHALL be a whole percentage by default and SHALL be customizable. It SHALL NOT be shown while the indicator is indeterminate.

#### Scenario: Default text
- **WHEN** the bounds are 0 to 8, the value is 2 and the label is shown
- **THEN** the text is "25%"

#### Scenario: Custom text
- **WHEN** the label format turns 2 into "2 of 8 files"
- **THEN** the indicator shows "2 of 8 files"

### Requirement: Progress appearance and accessibility
Both indicators SHALL support the primary, which is the default, secondary, error, info, success and warning colors from the active theme. They SHALL expose the progress role, a name set by application code, and the value with its bounds or that the duration is unknown. They SHALL NOT be focusable.

#### Scenario: Known value
- **WHEN** an indicator named "Import" has the value 40
- **THEN** assistive technology can read the name "Import", the value 40, and the bounds 0 and 100

#### Scenario: Unknown duration
- **WHEN** the indicator is indeterminate
- **THEN** it reports the busy state and no value

#### Scenario: Theme change
- **WHEN** the active theme changes
- **THEN** the indicator uses the matching color of the new theme
