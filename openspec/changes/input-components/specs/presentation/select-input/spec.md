# Spec Delta

## Purpose

Defines visual alignment, text clipping, and dropdown popup lifecycle and positioning guarantees for the Swing `Select` input control across variants, sizes, and dynamic layout changes.

## ADDED Requirements

### Requirement: Centered value text across variants and sizes
The `Select` control SHALL vertically center its selected value or placeholder text within the input content area for `OUTLINED`, `FILLED`, and `STANDARD` variants at both `SMALL` and `MEDIUM` sizes, both with and without a label.

#### Scenario: Outlined select with label centers value text
- **WHEN** an `OUTLINED` select with a label is rendered at `MEDIUM` or `SMALL` size
- **THEN** the value/placeholder baseline is centered between the top notch clearance and the bottom border rather than shifted upward toward the label

#### Scenario: Unlabelled select centers value text
- **WHEN** any variant is rendered without a label
- **THEN** the value/placeholder text is vertically centered across the full height of the control

### Requirement: Aligned dropdown indicator and text clipping
The `Select` control SHALL vertically center its chevron indicator within the same content region as its value text, and SHALL clip displayed text before the chevron indicator with consistent horizontal padding.

#### Scenario: Filled and standard chevrons ignore outlined notch offset
- **WHEN** a `FILLED` or `STANDARD` select with a label is rendered
- **THEN** the chevron indicator is centered in the control's height without applying the `OUTLINED` floating-label top inset

#### Scenario: Long value text does not overlap chevron
- **WHEN** the selected label or placeholder exceeds the available horizontal width
- **THEN** the text is clipped before the chevron indicator area so the text and arrow never overlap

### Requirement: Popup closes or repositions on geometry changes
When the `Select` control's dropdown popup is open, changing the control's size or position, or moving, resizing, or hiding its ancestor window, SHALL close the popup (or keep it anchored strictly to the control's current bottom-left screen coordinates) so it never remains stuck at stale coordinates.

#### Scenario: Control or window resized while popup is open
- **WHEN** the dropdown popup is open and the control or its enclosing window is resized
- **THEN** the popup does not remain stranded at its previous screen coordinates or stale width (it closes cleanly or re-anchors to the updated bounds)

#### Scenario: Control or window moved while popup is open
- **WHEN** the dropdown popup is open and the control or its enclosing window moves
- **THEN** the popup does not stay floating at its old screen location

#### Scenario: Control becomes hidden while popup is open
- **WHEN** the dropdown popup is open and the control is removed from a showing hierarchy or hidden
- **THEN** the popup is closed and `isOpen()` returns `false`

### Requirement: Popup width matches anchor control
When the dropdown popup is opened, its minimum width SHALL match the current width of the anchor `Select` control so the menu aligns visually with the left and right edges of the field.

#### Scenario: Short options in wide select
- **WHEN** a `Select` control is wider than its longest option label and the user opens the dropdown
- **THEN** the popup width is at least equal to the control's current width

#### Scenario: Options wider than control
- **WHEN** an option label is wider than the `Select` control and the user opens the dropdown
- **THEN** the popup expands to fit the widest option label without clipping it
