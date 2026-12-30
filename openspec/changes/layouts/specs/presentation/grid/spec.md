# Spec Delta

## Purpose

Arranges components in columns that line up across rows and adapt to the available width, for forms, cards and dashboards.

## ADDED Requirements

### Requirement: Grid columns
The presentation layer SHALL provide a grid that divides its width into 12 equal columns by default, or another positive number. Each item SHALL span a number of columns. Items SHALL be placed from left to right, and an item that does not fit in the current row SHALL start the next one.

#### Scenario: Two halves and a full row
- **WHEN** items spanning 6, 6 and 12 columns are added to a grid without gaps that is 600 pixels wide
- **THEN** the first two are 300 pixels wide and share a row, and the third is 600 pixels wide in the next row

#### Scenario: Span larger than the grid
- **WHEN** an item spans more columns than the grid has
- **THEN** it takes one full row

#### Scenario: Invalid numbers
- **WHEN** application code sets a span or a number of columns below 1
- **THEN** the call fails with an illegal-argument error and the grid is unchanged

### Requirement: Grid gaps
Application code SHALL be able to set one gap in pixels for rows and columns, or one for each, `0` by default. Gaps SHALL NOT appear at the outer edges, and columns SHALL line up across rows with different spans. A negative gap SHALL be rejected.

#### Scenario: Columns line up
- **WHEN** one row holds four items spanning 3 columns and the next holds two items spanning 6, with a gap of 16
- **THEN** the second item of the second row starts at the same position as the third item of the first row

### Requirement: Growing and natural items
An item SHALL be able to grow, sharing the free columns of its row equally with other growing items, or to keep its natural width. An item without a given size SHALL grow.

#### Scenario: Three items without a size
- **WHEN** three items without a size are added to a grid without gaps that is 600 pixels wide
- **THEN** each is 200 pixels wide

#### Scenario: Label and field
- **WHEN** a label with its natural width and a growing field share a row
- **THEN** the field takes all the width that the label leaves

### Requirement: Sizes for different widths
An item SHALL be able to have different sizes from the widths 0, 600, 900, 1200 and 1536 pixels upwards. A size SHALL apply until the next larger width that has its own. The width SHALL be that of the grid itself, not of the window.

#### Scenario: Narrow and wide
- **WHEN** two items span 12 columns and, from 900 pixels, 6 columns
- **THEN** they are below each other in a grid 800 pixels wide and beside each other in one 1000 pixels wide

#### Scenario: Grid beside a side bar
- **WHEN** the window is 1100 pixels wide and the grid in it 850 pixels
- **THEN** the sizes for 850 pixels apply

### Requirement: Grid rows
Each row SHALL be as high as its highest item, measured at the width the item is given. Items SHALL be stretched to that height, which is the default, or aligned at the start, center or end. Stretching SHALL NOT exceed the maximum size of an item. Rows SHALL NOT be stretched when the grid is higher than its content.

#### Scenario: Cards of different heights
- **WHEN** a row holds two panels with natural heights of 80 and 120 pixels
- **THEN** both are 120 pixels high

#### Scenario: Items move to a new row
- **WHEN** a grid inside a vertical scroll area becomes narrower and its items need more rows
- **THEN** the grid becomes higher and every item can be reached by scrolling

### Requirement: Hidden items
A hidden item SHALL take neither columns nor a gap.

#### Scenario: Hidden first item
- **WHEN** the first of two items spanning 6 columns is hidden
- **THEN** the second one is placed at the left edge
