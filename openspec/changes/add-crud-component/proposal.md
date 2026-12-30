# Proposal

## Why

Screens such as `OrderListScreen` hand-wire the same CRUD scaffolding every time: table setup, row actions, modal forms, delete confirmation, busy/error handling, refresh, and optimistic state. Reuse would shrink screens and make CRUD behavior consistent. Users also cannot take a list out of the application: `FileImportExport` exists, but each screen has to repeat its columns for it, and it ignores the search, sorting, selection and visible columns of the grid. The team wants a MUI/Refine-style `<Crud<T>>` component so a screen only declares its data source, cache, columns/fields, and page configuration.

## What Changes

- Add a generic `Crud<T>` presentation component modeled on the MUI Refine `<Crud<T>>` API.
- Support the same configuration concepts: `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, `pageTitles`, plus Swing-specific `columns` and `fields` descriptors because Java/Swing cannot infer form/table metadata from a React resource definition.
- Provide built-in list, create, edit, and show views using the existing `SwingDataGrid`, `FormDialog`, `TextField`, `Select`, and theme tokens.
- Define a typed `CrudDataSource<T>` (list, get-one, create, update, delete) and an optional `CrudDataSourceCache` keyed by `rootPath`; mutations invalidate the cache and refresh the list.
- Run data-source calls off the EDT with busy/error reporting, and switch views in-component because Swing has no URL router; `rootPath` identifies the resource for cache and view state.
- Expose the component through `UI.crud()` and cover it with an in-memory `Note` data-source example/test.
- Add export to `DataGrid`, modelled on the [MUI X export API](https://next.mui.com/x/react-data-grid/export/): CSV, Excel and print, started from the toolbar or from code, with options for columns, rows, file name and format.
- Every CRUD list gets this export without configuration. The column with the row actions is left out, and the file is named after the resource. `SwingCrud` gains one method to configure its grid.

Out of scope: a backend `Note` module, browser URL routing, reflection-based field inference, relation/reference fields, image/file fields, list filter forms, and replacing Spring controllers.

Out of scope for the export:

- Clipboard: Ctrl+C already copies the selected rows, because `JTable` does this.
- CSS options of the MUI print export (`pageStyle`, `copyStyles`, `bodyClassName`), column groups and row groups, which the grid does not have.
- Excel styling, several sheets, and options for a worker.
- Import, which stays in `FileImportExport`.

## Capabilities

### New Capabilities

- `presentation/crud`: Generic Swing CRUD view component contract (data source, cache, root path, page size, defaults, page titles), list/create/edit/show behavior, and error handling.
- `presentation/data-grid-export`: Export of the rows of a data grid to CSV, Excel and print, including which columns and rows are exported and how files are saved.

### Modified Capabilities

None. New CRUD views reuse the existing theming tokens without changing theming behavior.

## Impact

- New classes under `com.example.pms_java.Presentation.Components.Crud` (`Crud`, `SwingCrud`, `CrudDataSource`, `CrudDataSourceCache`, `CrudField`, `CrudPage`, titles/config helpers).
- `UI` gains a `crud()` factory.
- Possible small extension to `DataGrid`/`SwingDataGrid` for a "View" action (show page) if the existing edit/delete hooks are insufficient.
- `DataGrid`/`SwingDataGrid` gain the export methods and a toolbar button, `Column` gains `disableExport`, and `MaterialIcon` gains a download icon.
- Every existing grid shows the export button, including the one on the Orders screen. A screen can remove it.
- The file writing of `SwingFileImportExport` moves to a shared class. Its behavior and file contents stay the same.
- No new dependencies: Apache Commons CSV and POI are already used.
- Tests use an in-memory `Note` data source; no database schema or backend changes.
