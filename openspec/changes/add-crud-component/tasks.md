# Tasks

## 1. CRUD contracts and helpers

- [x] 1.1 Add `CrudPage` (`LIST`, `CREATE`, `EDIT`, `SHOW`) and `CrudDataSource<T>` (`list`, `getOne`, `create`, `update`, `delete`) in `Presentation/Components/Crud`; verify it compiles with a test stub.
- [x] 1.2 Add `CrudField<T>` descriptor with label, editor factory, getter, setter, optional validator, plus text/drop-down helpers reusing `UI`/`TextBox`/`DropMenu`; verify unit test builds fields and reads/writes a `Note`.
- [x] 1.3 Add `CrudDataSourceCache` and `InMemoryCrudDataSourceCache` (get/put/invalidate, thread-safe); verify unit test covers put/get/invalidate and invalidate-on-unknown key.
- [x] 1.4 Add `Crud<T>` interface (`peer`, `currentPage`, `navigate`, `setConfirmHandler` or test seam, `refresh`, `awaitIdle`) and `UI.crud()` factory returning `SwingCrud<T>`; verify factory test in `UiSmokeTest`.

## 2. DataTable show action

- [x] 2.1 Add optional `setShowHandler(Consumer<T>)` and a "View" row-menu item to `DataTable`/`SwingDataTable`, preserving behavior when unset; verify existing DataTable tests still pass and a new test triggers the show handler.

## 3. SwingCrud shell and list view

- [x] 3.1 Implement `SwingCrud<T>` config builder (`dataSource` required, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, `pageTitles`, `columns`, `fields`, `idOf`, `build`) with fail-fast validation; verify tests cover missing dataSource/columns/fields/idOf and invalid page size/rootPath.
- [x] 3.2 Implement view shell with `CardLayout`, page titles (`pageTitles` defaults and id-dependent titles), status/error label, and `navigate`; verify tests switch list/create/edit/show and observe titles.
- [x] 3.3 Implement list view using `SwingDataTable` with configured columns and `initialPageSize`, `SwingWorker` loading, cache read under `rootPath`, refresh/retry, and error status; verify in-memory Note data-source tests cover load, cache hit, load failure, and empty list.

## 4. Create, edit, show, delete

- [x] 4.1 Implement create view seeded from `defaultValues`, validation, and save via `dataSource.create` off EDT, cache invalidation, return and refresh list; verify test creates a Note and sees it in the list.
- [x] 4.2 Implement edit view loading the item by id, prefilling fields, validation, save via `dataSource.update`, cache invalidation, list refresh; verify test edits a Note with id-dependent edit title and invalid input keeps the form open.
- [x] 4.3 Implement read-only show view with Back/Edit/Delete actions and `pageTitles` for show; verify test displays Note values and navigates back/edit.
- [x] 4.4 Implement delete with confirmation seam, `dataSource.delete`, cache invalidation, list refresh; verify confirm and cancel paths in tests, plus delete failure reporting without removing the row.

## 5. Integration verification

- [x] 5.1 Add an in-memory `Note` example test data source/cache and an end-to-end headless CRUD test covering list → create → edit → show → delete with `rootPath="/notes"`, `initialPageSize=10`, `defaultValues`, and `pageTitles` from the request; verify `./gradlew test` passes.
- [x] 5.2 Verify CRUD views use `Theme` accessors and repaint after theme switch; run full `./gradlew test` and `openspec validate add-crud-component --strict`.
