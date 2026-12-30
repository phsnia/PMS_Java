# Spec Delta

## Purpose

Places components below or beside each other with even gaps, so that screens do not need spacer components or hand-written size limits.

## ADDED Requirements

### Requirement: Stack direction and gap
The presentation layer SHALL provide a stack that places its children in the order they were added, in a column by default or in a row. Application code SHALL be able to set the gap between children in pixels, `0` by default. A negative gap SHALL be rejected.

#### Scenario: Column with a gap
- **WHEN** three components, each 30 pixels high, are added to a column with a gap of 8
- **THEN** they start at 0, 38 and 76 pixels from the top

#### Scenario: Negative gap
- **WHEN** application code sets a gap of -1
- **THEN** the call fails with an illegal-argument error and the gap is unchanged

### Requirement: Hidden children
A hidden child SHALL take neither space nor a gap. Showing or removing a child SHALL update the stack.

#### Scenario: Child in the middle is hidden
- **WHEN** the second of three children in a column with a gap of 8 is hidden
- **THEN** exactly one gap of 8 pixels separates the first and the third child

### Requirement: Alignment across the stack
A stack SHALL align its children across its direction at the start, center or end, or stretch them, which is the default. Stretching SHALL NOT make a child larger than its own maximum size; such a child SHALL be placed at the start.

#### Scenario: Stretched panel
- **WHEN** a panel without a maximum size is added to a column that is 400 pixels wide
- **THEN** the panel is 400 pixels wide

#### Scenario: Button in a stretched column
- **WHEN** a button that is limited to its natural size is added to a column that is 400 pixels wide
- **THEN** the button keeps its natural width and is placed at the left

### Requirement: Remaining space
Children SHALL keep their preferred size along the stack. Application code SHALL be able to mark children that take the remaining space, shared equally between them. Without such a child, the remaining space SHALL be left at the end, at the start, on both sides, or between the children, with the end as the default.

#### Scenario: Form at the top of a page
- **WHEN** a column that is much higher than its two fields is shown
- **THEN** both fields keep their natural height and stay at the top

#### Scenario: Table that fills the page
- **WHEN** a column 500 pixels high holds a title 30 pixels high and a table marked to take the remaining space, with a gap of 10
- **THEN** the table is 460 pixels high

#### Scenario: Space between
- **WHEN** a row with two buttons places the remaining space between its children
- **THEN** the first button is at the left edge and the second at the right edge

### Requirement: Too little space
When the children do not fit along the stack, they SHALL shrink in proportion to the space they can give up, but not below their minimum sizes.

#### Scenario: Narrow row
- **WHEN** a row holds a component that cannot shrink and one that can, and is narrower than both together
- **THEN** only the second one becomes narrower

### Requirement: Content with a changing height
A stack SHALL measure each child at the width it gives to that child, so that wrapped text is shown completely, also after the width changes and inside a vertical scroll area.

#### Scenario: Alert with a long message
- **WHEN** a column with a long alert and a button below it becomes narrower
- **THEN** the alert becomes higher, shows all its text, and the button moves down

### Requirement: Stack dividers
A stack SHALL be able to show a thin line in the middle between visible children, in the border color of the active theme.

#### Scenario: Three children
- **WHEN** dividers are shown in a stack with three visible children
- **THEN** exactly two lines are shown, and they change color with the theme
