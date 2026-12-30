# Design

## Context

See `proposal.md` for motivation. The presentation layer already has reusable `SwingDataGrid` (search/sort/paging and create/edit/delete hooks), `FormDialog` (modal form builder), `UI` factories, and theme tokens. `OrderListScreen` currently wires table, form, `SwingWorker`, and refresh logic by hand. The MUI/Refine `<Crud<T>>` reference takes `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, and `pageTitles` and renders list/create/edit/show pages.

Swing has no URL router, no declarative component tree, and no runtime field metadata like React hooks. Those differences shape the API.

## Goals / Non-Goals

**Goals:**
- Export of what the user sees in a grid, with option names close to MUI.
- One reusable `Crud<T>` Swing component for list/create/edit/show.
- API names close to the MUI example: `dataSource`, `dataSourceCache`, `rootPath`, `initialPageSize`, `defaultValues`, `pageTitles`.
- Typed, testable data source and cache contracts.
- Reuse existing components and theme tokens; no new dependencies.

**Non-Goals:**
- Deep-cloning arbitrary entities, relation fields, list filters, upload fields, or a persisted cache.
- Browser URLs or back-button routing; `rootPath` stays a logical resource key.
- Changing backend modules or adding a production `Note` entity.

## Decisions

**Component contract and factory.** Add `Crud<T>` as a generic contract exposing `peer()` and navigation helpers, and `SwingCrud<T>` as the implementation (matching `Select`/`SwingSelect` and `DataGrid`/`SwingDataGrid`). `UI.crud()` returns `SwingCrud<T>`. Builder-style setters mirror the MUI props:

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

MUI infers fields from the resource definition; Swing cannot, so `columns` and `fields` are required as Swing-specific additions. A `CrudField<T>` descriptor holds label, editor factory, value getter, value setter, and optional validator; helpers cover text/drop-down fields and reuse `TextField`/`Select`. `id` is shown only in titles/show; the data source's methods use the object/id passed back.

**Data source contract.** `CrudDataSource<T>` has synchronous methods `List<T> list()`, `T getOne(Object id)`, `T create(T values)`, `T update(Object id, T values)`, and `void delete(Object id)`. The component runs them on `SwingWorker` and catches failures for display, so data sources stay simple and testable (like `OrderService`). IDs come from `getOne`/update/delete arguments supplied by the selected item via a configurable id extractor (default: if the item is a `CrudEntity`/id getter provided in builder; explicit `idOf(Function<T,Object>)` required otherwise, validated before load).

**View state instead of router.** `CrudPage` enum: `LIST`, `CREATE`, `EDIT`, `SHOW`. `SwingCrud` owns a `CardLayout` with one card per view and tracks `currentPage` plus current id. `rootPath` is validated to start with `/`, used as the cache key, and exposed with `navigate(CrudPage, Object id)` / `currentPage()` so host screens/tests can drive views. `pageTitles` maps each non-list page to `Function<Object,String>` (id argument, `null` for create); defaults are `Create`, `Edit <id>`, `Show <id>` based on resource name.

**List view.** Reuses `SwingDataGrid` with configured columns and `pageSize(initialPageSize)`, search/sort/paging inherited. The CRUD owns the top-level title/action bar. A "View" action is needed in addition to existing add/edit/delete; extend `DataGrid`/`SwingDataGrid` with optional `setShowHandler(Consumer<T>)` and a View row-menu item (plus buttons/toolbar as needed), preserving current behavior for screens that do not set it. CRUD hooks:
- create -> `CREATE` view
- edit/show -> load by id (cache-aware if feasible; list item fallback) then show view
- delete -> confirm dialog on EDT, then data source delete, invalidate cache, reload list

**Cache contract.** `CrudDataSourceCache` is a small key/value cache: `Optional<Object> get(Object key)`, `void put(Object key, Object value)`, `void invalidate(Object key)`. Provide `InMemoryCrudDataSourceCache` synchronized for Swing use; if `dataSourceCache` is null, CRUD always fetches. The list caches `List<T>` under `rootPath`; create/update/delete invalidate that key. Keep cache untyped internally with a checked cast at read, or a generic typed view; simplest is `CrudDataSourceCache` with `Optional<List<T>>` impossible generically, so use `DataSourceCache` from Refine idea keyed by resource and typed at use site with `@SuppressWarnings`. Alternative rejected: caching only inside `SwingCrud`, because the user explicitly passes a shared cache.

**Forms.** `CREATE`/`EDIT` cards are built from `CrudField<T>` descriptors using `FormDialog`-style layout or a reusable mode of `FormDialog`. Problem: `FormDialog` is modal and returns once; the spec wants an in-component view. Decision: `SwingCrud` renders an embedded form panel using the same `CrudField` editors/labels/validation, with Save/Cancel and a "Back to list" action; `FormDialog` stays modal for existing screens. `defaultValues` supplier produces the seed for create; edit seeds from loaded item via getters. Saving builds a value object (copy of seed/loaded item updated through setters) and calls create/update. On success clear fields, invalidate cache, navigate to list, reload.

**Show view.** Read-only panel lists each field/column label and formatted value, with Back, Edit, and Delete actions. Shows `pageTitles.show(id)`.

**Error/loading handling.** Each view shows a status label; data calls run in `SwingWorker`; failures unwrap `ExecutionException` like `OrderListScreen` and show the message in an `Alert`, with "Retry" after a failed load; confirmation dialogs are the only modal interaction. `SwingDialog.confirm` asks by default; `setConfirmHandler(Predicate<String>)` replaces it, which tests use.

**Export API.** The names follow MUI, adapted to Java:

| MUI | Here |
| --- | --- |
| `csvOptions`, `excelOptions`, `printOptions` | `DataGrid.csvOptions(options)`, `excelOptions(options)`, `printOptions(options)` |
| `apiRef.current.exportDataAsCsv(options)` and the Excel and print versions | `DataGrid.exportDataAsCsv()`, `exportDataAsExcel()`, `exportDataAsPrint()` with the options set before |
| `disableExport` on a column | `Column.disableExport(boolean)` |
| `allColumns`, `fields` | `allColumns(boolean)`, `fields(String...)` with column titles, because columns have no other name |
| `getRowsToExport` with a selector | `rowsToExport(ExportRows)`: `SELECTED_OR_FILTERED`, `CURRENT_PAGE`, `FILTERED`, `ALL` |
| `getRowsToExport` with a function | `rowsToExport(Supplier<List<T>>)` |
| `fileName`, `delimiter`, `utf8WithBom`, `escapeFormulas`, `includeHeaders`, `hideFooter`, `disableToolbarButton` | the same names |

```java
grid.csvOptions(new ExportOptions<Book>().fileName("books").delimiter(';').utf8WithBom(true))
        .printOptions(new ExportOptions<Book>().disableToolbarButton(true));
```

One class, `ExportOptions<T>`, serves all three formats, and options that a format does not know have no effect there. `DataGrid.exportFileName(name)` has no MUI counterpart: it is the name for options without a `fileName`, as `document.title` is in MUI, so that a screen can replace the options of a CRUD list and keep the resource name. Alternative: one class per format as in MUI - rejected because most options are shared and Java would need a generic base class for chaining.

**Selected rows first.** As in MUI, a selection limits the export. A click on a row selects it in this grid, so a user could export one row by mistake. The menu therefore shows the number, for example "1 selected row". Alternative: ignore the selection by default - rejected because it differs from MUI and makes checkboxes useless for exports.

**Shared file writing.** `writeAtomically` and the choice of the codec move from `SwingFileImportExport` to a public class, `TabularWriter`, in the same package, so the codecs stay package-private. It writes to a temporary file beside the target and then moves it, so a failure keeps the old file. The delimiter, byte order mark and numeric Excel cells are new parameters. `FileImportExport` keeps its present output: it does not escape formulas, because its files are meant to be imported again and an apostrophe would become part of the value.

**Numbers.** The CSV codec gets text; the grid adds the apostrophe before, because only the grid knows whether a value is a number. For Excel, a `Number` becomes a numeric cell when it survives the conversion to `double` unchanged and has at most 15 significant digits; otherwise it stays text. A finite `double` or `float` is always numeric, because Excel stores the same type.

**Threads.** Reading and formatting the rows happens on the event dispatch thread at the moment the user chooses the export. Only the finished cells go to the `SwingWorker`, so later changes to the rows cannot reach the file.

**Print.** A second, invisible `JTable` with the exported cells, white background and dark text is printed with the printing support of `JTable`, which repeats the header and scales to the page width. Printing the visible table would print only the current page of the grid, in the colors of the theme. An empty grid shows a message instead, because `JTable` has no page for it. "Save as PDF" comes from the printers of the system, such as "Microsoft Print to PDF".

**Feedback.** The export button opens a menu like the row menu. The result appears as an `Alert` between the toolbar and the table, and `SwingDialog.confirm` asks before a file is replaced. The native file chooser of Swing stays, because the kit has none.

**CRUD and export.** `SwingCrud` marks its action column with `disableExport` and sets the last segment of `rootPath` as the file name. `SwingCrud.dataGrid(Consumer<DataGrid<T, JPanel>>)` lets a screen change the list grid while it is built, including the export options. Alternative: repeat the three option methods on `SwingCrud` - rejected because every further grid option would need the same.

**Theme.** All colors/borders use `Theme` accessors and standard components so runtime theme refresh maps/repaints CRUD view trees like existing screens.

## Risks / Trade-offs

- [API surface grows with columns/fields/helpers] -> keep descriptors minimal, reuse `Column<T,?>`; add helpers only for text/drop-down first.
- [Copying entity for edit] -> values are built from editable fields onto the loaded item copy or a new instance; document that data sources receive the updated object, and require `idOf` for identity.
- [Async tests are flaky] -> expose `awaitIdle()`/`isLoading()` (or use `SwingWorker` completion hooks) so tests can wait deterministically off-EDT; keep view switching on EDT.
- [Modal confirm blocks headless tests] -> `setConfirmHandler` replaces the dialog.
- [Extending DataGrid with show handler touches existing component] -> additive optional handler; existing tests lock default behavior.
- [The export button appears on existing screens] -> Intended, as in MUI. `disableToolbarButton` removes entries.
- [Exported files can contain personal data of guests] -> The export contains only columns that the user can already see, unless a screen includes hidden ones. Screens use `disableExport` for sensitive columns.
- [Very large Excel exports need much memory, because POI builds the whole file] -> Lists here have at most some thousand rows. A failure is reported and leaves no partial file.
- [Printing cannot be tested without a printer] -> Tests render the pages into images; the real print dialog is checked by hand.
- [`fields` depends on column titles, which can change] -> An unknown title fails at once with its name in the message.
- [Reflection-free fields cost boilerplate for screens] -> accepted trade-off versus fragile reflection; screens with custom forms remain free to hand-wire.

## Migration Plan

1. Add contracts, cache, field/page types.
2. Add optional "View/show" support to DataGrid/SwingDataGrid.
3. Implement `SwingCrud` list view and navigation shell.
4. Implement create/edit forms and show view.
5. Add UI factory method, in-memory Note example tests and cache tests.
6. Move the file writing to `TabularWriter`, then add the export to the grid and use it in the CRUD list.
Rollback: remove Crud package/UI factory and show-handler extension; existing screens unaffected.
