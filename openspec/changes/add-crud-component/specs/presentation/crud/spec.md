# Spec Delta

## Purpose

Defines a reusable Swing CRUD component that behaves like the MUI Refine `<Crud<T>>`: it lists, creates, edits, and shows items of a typed resource using an injected data source and optional cache, with configurable root path, page size, default values, and page titles.

## ADDED Requirements

### Requirement: CRUD component configuration
The presentation layer SHALL provide a generic `Crud<T>` component configurable with a data source, optional data source cache, root path, initial page size, default values for creation, page titles, columns, and form fields. The component SHALL be obtainable from the presentation component factory. Unknown or missing required configuration SHALL fail fast before any data-source call.

#### Scenario: Configure a CRUD for notes
- **WHEN** a caller configures a CRUD with a notes data source, cache, `rootPath` `/notes`, page size 10, default title `New note`, and custom create/edit/show titles
- **THEN** the component is constructed and ready to load the notes list

#### Scenario: Missing data source
- **WHEN** a caller builds a CRUD without a data source
- **THEN** construction fails with a clear validation error and no view is shown

### Requirement: List view
The CRUD component SHALL show the root/list view by default. The list SHALL display items from the data source using the configured columns and `initialPageSize`, support search, sorting, and paging through the existing table component, and expose create, edit, and show actions for items. Loading, empty, and error states SHALL be visible.

#### Scenario: Initial load
- **WHEN** the CRUD is shown
- **THEN** it loads items from the data source off the event dispatch thread and displays them in the table using the configured initial page size

#### Scenario: Load failure
- **WHEN** the data source fails while listing items
- **THEN** the view reports the error without crashing and allows retrying

### Requirement: Create and edit forms
The CRUD component SHALL provide create and edit views built from the configured fields. Create fields SHALL be prefilled from `defaultValues`. Edit SHALL load the selected item by id and prefill fields from it. Both forms SHALL validate input and persist via the data source off the event dispatch thread, then return to the refreshed list. The create, edit, and show page titles SHALL honor `pageTitles`, including titles that depend on the item id.

#### Scenario: Create an item with defaults
- **WHEN** the user opens create, changes a field, and confirms valid input
- **THEN** the data source creates the item, the cache is invalidated, and the list refreshes with the new item

#### Scenario: Edit an item
- **WHEN** the user opens edit for an item, changes a field, and confirms valid input
- **THEN** the data source updates that item by id, the cache is invalidated, and the list refreshes

#### Scenario: Invalid form input
- **WHEN** the user confirms a form whose fields fail validation
- **THEN** the form stays open, shows the validation message, and does not call the data source

### Requirement: Show view
The CRUD component SHALL provide a read-only show view for an item that displays its configured fields/values and offers navigation back to the list or into edit.

#### Scenario: Open show page
- **WHEN** the user chooses show for an item
- **THEN** the view displays the item's values read-only with the show title for that item id

### Requirement: Delete behavior
The CRUD component SHALL let the user delete an item after confirmation, deleting via the data source off the event dispatch thread, invalidating the cache, and refreshing the list. Cancel SHALL leave the item unchanged.

#### Scenario: Confirm delete
- **WHEN** the user confirms deleting an item
- **THEN** the data source deletes it by id, the cache is invalidated, and the list reloads

### Requirement: Optional cache and root path
The CRUD component SHALL accept an optional data source cache. When a cache is provided, list results SHALL be stored under the configured `rootPath` and reused for list views; create, update, and delete SHALL invalidate the cached entry. Without a cache, list views SHALL always call the data source. `rootPath` SHALL remain a logical resource key because Swing has no browser router.

#### Scenario: Cache hit
- **WHEN** the list was previously loaded for `/notes` and the CRUD returns to the list without a mutation
- **THEN** the cached list is used instead of repeating the data-source list call

#### Scenario: Mutation invalidates cache
- **WHEN** a note is created, edited, or deleted
- **THEN** the `/notes` cache entry is invalidated and the next list load calls the data source

### Requirement: List export
The list view SHALL offer the export of the data grid without further configuration. The export SHALL contain the configured columns without the row actions, and the suggested file name SHALL be the last segment of `rootPath`. Application code SHALL be able to change the export options of the list or remove the export.

#### Scenario: Export notes
- **WHEN** the user exports the list of a CRUD with `rootPath` `/notes` and the columns "Title" and "Status" as CSV
- **THEN** the suggested name is `notes.csv` and the file contains exactly the columns "Title" and "Status"

#### Scenario: Export removed
- **WHEN** application code removes every export entry of the list
- **THEN** the list view has no export button
