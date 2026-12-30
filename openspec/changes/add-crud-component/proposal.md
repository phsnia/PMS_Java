# Proposal

## Why

Screens such as `OrderListScreen` hand-wire the same CRUD scaffolding every time: table setup, row actions, modal forms, delete confirmation, busy/error handling, refresh, and optimistic state. Reuse would shrink screens and make CRUD behavior consistent. The team wants a MUI/Refine-style `<Crud<T>>` component so a screen only declares its data source, cache, columns/fields, and page configuration.

## What Changes

- Add a generic `Crud<T>` presentation component modeled on the MUI Refine `<Crud<T>>` API.
- Support the same configuration concepts: `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, `pageTitles`, plus Swing-specific `columns` and `fields` descriptors because Java/Swing cannot infer form/table metadata from a React resource definition.
- Provide built-in list, create, edit, and show views using the existing `SwingDataTable`, `FormDialog`, `TextBox`, `DropMenu`, and theme tokens.
- Define a typed `CrudDataSource<T>` (list, get-one, create, update, delete) and an optional `CrudDataSourceCache` keyed by `rootPath`; mutations invalidate the cache and refresh the list.
- Run data-source calls off the EDT with busy/error reporting, and switch views in-component because Swing has no URL router; `rootPath` identifies the resource for cache and view state.
- Expose the component through `UI.crud()` and cover it with an in-memory `Note` data-source example/test.

Out of scope: a backend `Note` module, browser URL routing, reflection-based field inference, relation/reference fields, image/file fields, list filter forms, and replacing Spring controllers.

## Capabilities

### New Capabilities

- `presentation/crud`: Generic Swing CRUD view component contract (data source, cache, root path, page size, defaults, page titles), list/create/edit/show behavior, and error handling.

### Modified Capabilities

None. New CRUD views reuse the existing theming tokens without changing theming behavior.

## Impact

- New classes under `com.example.pms_java.Presentation.Components.Crud` (`Crud`, `SwingCrud`, `CrudDataSource`, `CrudDataSourceCache`, `CrudField`, `CrudPage`, titles/config helpers).
- `UI` gains a `crud()` factory.
- Possible small extension to `DataTable`/`SwingDataTable` for a "View" action (show page) if the existing edit/delete hooks are insufficient.
- Tests use an in-memory `Note` data source; no database schema or backend changes.
