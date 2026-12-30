# Design

## Context

See `proposal.md` for motivation. The presentation layer already has reusable `SwingDataTable` (search/sort/paging and create/edit/delete hooks), `FormDialog` (modal form builder), `UI` factories, and theme tokens. `OrderListScreen` currently wires table, form, `SwingWorker`, and refresh logic by hand. The MUI/Refine `<Crud<T>>` reference takes `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, and `pageTitles` and renders list/create/edit/show pages.

Swing has no URL router, no declarative component tree, and no runtime field metadata like React hooks. Those differences shape the API.

## Goals / Non-Goals

**Goals:**
- One reusable `Crud<T>` Swing component for list/create/edit/show.
- API names close to the MUI example: `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, `pageTitles`.
- Typed, testable data source and cache contracts.
- Reuse existing components and theme tokens; no new dependencies.

**Non-Goals:**
- Deep-cloning arbitrary entities, relation fields, list filters, upload fields, or a persisted cache.
- Browser URLs or back-button routing; `rootPath` stays a logical resource key.
- Changing backend modules or adding a production `Note` entity.

## Decisions

**Component contract and factory.** Add `Crud<T>` as a generic contract exposing `peer()` and navigation helpers, and `SwingCrud<T>` as the implementation (matching `DropMenu`/`SwingDropMenu` and `DataTable`/`SwingDataTable`). `UI.crud()` returns `SwingCrud<T>`. Builder-style setters mirror the MUI props:

```java
ui.<Note>crud()
    .dataSource(notesDataSource)
    .dataSourceCache(notesCache)
    .rootPath("/notes")
    .initialPageSize(10)
    .defaultValues(Note::new)                  // Supplier<T> for create
    .pageTitles(CrudPage.CREATE, "New Note")
    .pageTitles(CrudPage.EDIT, id -> "Note " + id + " - Edit")
    .pageTitles(CrudPage.SHOW, id -> "Note " + id)
    .columns(columns)                          // List<Column<Note, ?>>
    .fields(fields)                            // List<CrudField<Note>>
    .build();
```

MUI infers fields from the resource definition; Swing cannot, so `columns` and `fields` are required as Swing-specific additions. A `CrudField<T>` descriptor holds label, editor factory, value getter, value setter, and optional validator; helpers cover text/drop-down fields and reuse `TextBox`/`DropMenu`. `id` is shown only in titles/show; the data source's methods use the object/id passed back.

**Data source contract.** `CrudDataSource<T>` has synchronous methods `List<T> list()`, `T getOne(Object id)`, `T create(T values)`, `T update(Object id, T values)`, and `void delete(Object id)`. The component runs them on `SwingWorker` and catches failures for display, so data sources stay simple and testable (like `OrderService`). IDs come from `getOne`/update/delete arguments supplied by the selected item via a configurable id extractor (default: if the item is a `CrudEntity`/id getter provided in builder; explicit `idOf(Function<T,Object>)` required otherwise, validated before load).

**View state instead of router.** `CrudPage` enum: `LIST`, `CREATE`, `EDIT`, `SHOW`. `SwingCrud` owns a `CardLayout` with one card per view and tracks `currentPage` plus current id. `rootPath` is validated to start with `/`, used as the cache key, and exposed with `navigate(CrudPage, Object id)` / `currentPage()` so host screens/tests can drive views. `pageTitles` maps each non-list page to `Function<Object,String>` (id argument, `null` for create); defaults are `Create`, `Edit <id>`, `Show <id>` based on resource name.

**List view.** Reuses `SwingDataTable` with configured columns and `setPageSize(initialPageSize)`, search/sort/paging inherited. The CRUD owns the top-level title/action bar. A "View" action is needed in addition to existing add/edit/delete; extend `DataTable`/`SwingDataTable` with optional `setShowHandler(Consumer<T>)` and a View row-menu item (plus buttons/toolbar as needed), preserving current behavior for screens that do not set it. CRUD hooks:
- create -> `CREATE` view
- edit/show -> load by id (cache-aware if feasible; list item fallback) then show view
- delete -> confirm dialog on EDT, then data source delete, invalidate cache, reload list

**Cache contract.** `CrudDataSourceCache` is a small key/value cache: `Optional<Object> get(Object key)`, `void put(Object key, Object value)`, `void invalidate(Object key)`. Provide `InMemoryCrudDataSourceCache` synchronized for Swing use; if `dataSourceCache` is null, CRUD always fetches. The list caches `List<T>` under `rootPath`; create/update/delete invalidate that key. Keep cache untyped internally with a checked cast at read, or a generic typed view; simplest is `CrudDataSourceCache` with `Optional<List<T>>` impossible generically, so use `DataSourceCache` from Refine idea keyed by resource and typed at use site with `@SuppressWarnings`. Alternative rejected: caching only inside `SwingCrud`, because the user explicitly passes a shared cache.

**Forms.** `CREATE`/`EDIT` cards are built from `CrudField<T>` descriptors using `FormDialog`-style layout or a reusable mode of `FormDialog`. Problem: `FormDialog` is modal and returns once; the spec wants an in-component view. Decision: `SwingCrud` renders an embedded form panel using the same `CrudField` editors/labels/validation, with Save/Cancel and a "Back to list" action; `FormDialog` stays modal for existing screens. `defaultValues` supplier produces the seed for create; edit seeds from loaded item via getters. Saving builds a value object (copy of seed/loaded item updated through setters) and calls create/update. On success clear fields, invalidate cache, navigate to list, reload.

**Show view.** Read-only panel lists each field/column label and formatted value, with Back, Edit, and Delete actions. Shows `pageTitles.show(id)`.

**Error/loading handling.** Each view shows a status label; data calls run in `SwingWorker`; failures unwrap `ExecutionException` like `OrderListScreen` and display message in status + option pane or inline error. Tests can pass an injectable error reporter or use headless-safe status label assertions to avoid modal `JOptionPane` blocking tests. Design: `SwingCrud` catches and shows errors inline via status label; confirmation dialogs are the only modal interaction (tests can drive handlers or a confirm-supplier seam). Keep seam minimal: package-private `setConfirmHandler(Predicate<String>)` defaulting to `JOptionPane` confirm.

**Theme.** All colors/borders use `Theme` accessors and standard components so runtime theme refresh maps/repaints CRUD view trees like existing screens.

## Risks / Trade-offs

- [API surface grows with columns/fields/helpers] -> keep descriptors minimal, reuse `Column<T,?>`; add helpers only for text/drop-down first.
- [Copying entity for edit] -> values are built from editable fields onto the loaded item copy or a new instance; document that data sources receive the updated object, and require `idOf` for identity.
- [Async tests are flaky] -> expose `awaitIdle()`/`isLoading()` (or use `SwingWorker` completion hooks) so tests can wait deterministically off-EDT; keep view switching on EDT.
- [Modal confirm blocks headless tests] -> small confirm seam defaulting to `JOptionPane`.
- [Extending DataTable with show handler touches existing component] -> additive optional handler; existing tests lock default behavior.
- [Reflection-free fields cost boilerplate for screens] -> accepted trade-off versus fragile reflection; screens with custom forms remain free to hand-wire.

## Migration Plan

1. Add contracts, cache, field/page types.
2. Add optional "View/show" support to DataTable/SwingDataTable.
3. Implement `SwingCrud` list view and navigation shell.
4. Implement create/edit forms and show view.
5. Add UI factory method, in-memory Note example tests and cache tests.
Rollback: remove Crud package/UI factory and show-handler extension; existing screens unaffected.
