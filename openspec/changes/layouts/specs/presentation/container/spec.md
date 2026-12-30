# Spec Delta

## Purpose

Keeps the content of a page readable in a wide window by limiting its width and centering it.

## ADDED Requirements

### Requirement: Container width
The presentation layer SHALL provide a container that shows one component centered horizontally and no wider than 444, 600, 900, 1200 or 1536 pixels, with 1200 as the default, or without a limit. The limit SHALL include the side padding.

#### Scenario: Wide window
- **WHEN** a container with the 900 pixel limit is 1500 pixels wide
- **THEN** its content area is 900 pixels wide with 300 pixels free on each side

#### Scenario: Narrow window
- **WHEN** the same container is 700 pixels wide
- **THEN** its content area uses all 700 pixels

### Requirement: Container side padding
A container SHALL keep 24 pixels free at the left and right of its content, or 16 pixels when it is narrower than 600 pixels. Application code SHALL be able to turn this off.

#### Scenario: Default padding
- **WHEN** a container with the 900 pixel limit is 1500 pixels wide
- **THEN** its content is 852 pixels wide

#### Scenario: Padding turned off
- **WHEN** the side padding is turned off in the same container
- **THEN** its content is 900 pixels wide

### Requirement: Container height
A container SHALL prefer the height its content needs at the width it is given, and SHALL give the content the full height it receives. Inside a vertical scroll area it SHALL follow the width of that area.

#### Scenario: Table that fills the page
- **WHEN** a container with a table is given a height of 700 pixels
- **THEN** the table is 700 pixels high

#### Scenario: Long page
- **WHEN** a container in a vertical scroll area holds content higher than that area
- **THEN** the content scrolls vertically and never horizontally
