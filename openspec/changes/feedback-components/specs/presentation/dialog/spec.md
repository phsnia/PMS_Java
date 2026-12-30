# Spec Delta

## Purpose

Interrupts the user for critical information, a decision or a short task, in a panel above the application window that follows the active theme.

## ADDED Requirements

### Requirement: Dialog content
The presentation layer SHALL provide a dialog with an optional title, content that is text or any component, and actions aligned to the right at the bottom. When the content is higher than the available space, only the content SHALL scroll, and the title and actions SHALL stay visible. Dividers around the content SHALL be available.

#### Scenario: Long content
- **WHEN** the content is higher than the application window
- **THEN** the content scrolls, and the title and actions stay in place

### Requirement: Open and close
A dialog SHALL open centered above the application window it belongs to, and opening SHALL NOT block the calling code. Application code SHALL be able to close it, ask whether it is open, and open it again. Opening an open dialog or closing a closed one SHALL have no effect.

#### Scenario: Action closes the dialog
- **WHEN** the user presses an action whose handler closes the dialog
- **THEN** the dialog disappears and reports that it is closed

#### Scenario: Reopen
- **WHEN** a closed dialog is opened again
- **THEN** it is shown with its current content

#### Scenario: No window
- **WHEN** a dialog is opened for a component that is not in a window
- **THEN** the call fails with an illegal-state error and the dialog stays closed

### Requirement: Dismissal by the user
By default, pressing Escape or clicking outside a modal dialog SHALL close it and call the close handler once with the reason. Application code SHALL be able to turn this off. Closing from application code SHALL NOT call the handler.

#### Scenario: Escape
- **WHEN** the user presses Escape in an open dialog
- **THEN** the dialog closes and the handler receives the Escape reason

#### Scenario: Drag that ends outside
- **WHEN** the user presses the mouse inside the dialog, for example to select text, and releases it outside
- **THEN** the dialog stays open

#### Scenario: Dismissal turned off
- **WHEN** dismissal is turned off and the user presses Escape or clicks outside
- **THEN** the dialog stays open and the handler is not called

### Requirement: Modality
A modal dialog, which is the default, SHALL dim the application window and prevent mouse and keyboard use of everything behind it, including shortcuts. A non-modal dialog SHALL have no backdrop and leave the application usable.

#### Scenario: Click behind a modal dialog
- **WHEN** a modal dialog is open and the user clicks a button behind it
- **THEN** that button is not pressed

#### Scenario: Shortcut of the page
- **WHEN** a modal dialog is open and the user presses a shortcut that belongs to the page
- **THEN** the shortcut has no effect

#### Scenario: Non-modal
- **WHEN** a non-modal dialog is open and the user clicks a button outside it
- **THEN** the button is pressed and the dialog stays open

### Requirement: Focus and keyboard
When a dialog opens, the focus SHALL move to the component chosen by application code, or else to the first focusable one in it. Tab SHALL stay inside a modal dialog. Enter and Space SHALL press the focused action. When the dialog closes, the focus SHALL return to the component that had it before.

#### Scenario: Tab at the last action
- **WHEN** the last action of a modal dialog has the focus and the user presses Tab
- **THEN** the focus moves to the first focusable component of the dialog

#### Scenario: Focus after closing
- **WHEN** a dialog opened from a button is closed
- **THEN** that button has the focus again

### Requirement: Dialogs above dialogs
Opening a modal dialog while another one is open SHALL place it on top. Only the topmost dialog SHALL react to Escape, clicks and the keyboard, and closing it SHALL return the user to the one below.

#### Scenario: Confirm inside a dialog
- **WHEN** a second dialog is open above a first one and the user presses Escape
- **THEN** only the second dialog closes

### Requirement: Dialog size
A dialog SHALL be as wide as its content needs, up to a maximum of 444, 600, 900, 1200 or 1536 pixels, with 600 as the default, or without a maximum. It SHALL support always using that maximum width, and filling the whole window. It SHALL keep a margin to the window, unless it is full screen, and adapt when the window is resized.

#### Scenario: Full width
- **WHEN** a dialog with the 900 pixel maximum and full width is shown in a window 1400 pixels wide
- **THEN** the dialog is 900 pixels wide

#### Scenario: Small window
- **WHEN** the window becomes narrower than the dialog
- **THEN** the dialog becomes narrower too, stays centered and keeps its margin

### Requirement: Dialog motion
A dialog and its backdrop SHALL fade in and out in less than a quarter of a second. The dialog SHALL accept input as soon as it opens, and SHALL stop accepting it as soon as it starts to close.

#### Scenario: Double click on an action
- **WHEN** the user double-clicks an action that closes the dialog
- **THEN** the action runs only once

### Requirement: Dialog theming and accessibility
A dialog SHALL use the colors of the active theme and follow a change at runtime. It SHALL expose the dialog role, or the alert role for an urgent message, its title as the name, its text as the description, and whether it is modal.

#### Scenario: Alert dialog
- **WHEN** an alert dialog with the title "Delete this order?" is open
- **THEN** assistive technology can read the alert role and that title

#### Scenario: Theme change while open
- **WHEN** the active theme changes while a dialog is open
- **THEN** the dialog uses the colors of the new theme
