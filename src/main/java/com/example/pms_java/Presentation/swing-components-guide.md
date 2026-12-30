# Swing Components: Usage Guide

How to build screens with the component library. This guide only shows how to use it;
for every method, parameter and default, see [Swing-API.md](Swing-API.md).

To see each component running, start the demo (no database needed):

```bash
./gradlew runUiDemo
```

**Contents:**
[First screen](#first-screen) ·
[Basics](#basics) ·
[Inputs](#inputs) ·
[Forms](#forms) ·
[Feedback](#feedback) ·
[Data grid](#data-grid) ·
[Pagination](#pagination) ·
[CRUD pages](#crud-pages) ·
[Background work](#background-work) ·
[Import and export](#import-and-export) ·
[File drop](#file-drop) ·
[Dashboard](#dashboard) ·
[Navigation](#navigation) ·
[Animation](#animation) ·
[Theme](#theme) ·
[Layout](#layout) ·
[Testing](#testing) ·
[Troubleshooting](#troubleshooting)

The examples use this row type and a `books` service that talks to the database:

```java
record Book(String id, String title, String status, Integer year) {
}
```

## First screen

```java
UI ui = new UI();
SwingApp app = ui.app("Library");

SwingDataGrid<Book> grid = ui.dataGrid();
grid.addColumn(Column.of("Title", String.class, Book::title).width(240))
        .addColumn(Column.of("Year", Integer.class, Book::year).width(80));
grid.rows(List.of(new Book("1", "Dune", "available", 1965)));

app.setContent(grid.peer());
app.setStatus("Ready");
app.show();
```

Run this on the event dispatch thread (EDT), for example inside
`SwingUtilities.invokeLater(...)`.

## Basics

- **Create components through `UI`.** Screens should not call `new SwingButton()` and so on.
- **Add `peer()` to layouts.** A component is a wrapper; `peer()` is the Swing component inside it.
- **Chain setters.** They return the component.
- **Pass behavior as handlers.** Components never load, save or validate business data.
- **Touch components only on the EDT.** Do slow work elsewhere; see [Background work](#background-work).

## Inputs

### Text field

```java
SwingTextField email = ui.textfield()
        .label("Email")
        .placeholder("you@example.com")
        .required(true)
        .onSubmit(value -> status.setText("Submitted " + value));   // Enter key
page.add(email.peer());

if (email.text().isBlank()) {
    email.setError("Email is required");
    email.focus();
} else {
    email.setError(null);   // also clears the helper text
}
```

The same component covers passwords and long text:

```java
SwingTextField password = ui.textfield().label("Password").password(true);
SwingTextField notes = ui.textfield().label("Notes").multiline(true).minRows(2).maxRows(6);
```

`onChange` also runs when your own code calls `text(...)`. Take care not to update a field from
its own handler.

### Button

```java
SwingButton save = ui.button("Save")
        .variant(ButtonVariant.CONTAINED)
        .startIcon(ui.icon(MaterialIcon.SAVE));
save.onClick(() -> {
    save.loading(true);     // blocks further clicks; call loading(false) when done
    status.setText("Saving...");
});
page.add(save.peer());
```

### Checkbox

```java
SwingCheckbox agree = ui.checkbox("I agree")
        .onChange(checked -> status.setText(checked ? "Agreed" : "Not agreed"));
page.add(agree.peer());
```

### Switch

Use a switch for a setting that applies immediately, and a checkbox for a choice that is submitted
with a form.

```java
SwingSwitch wifi = ui.switchInput("Wi-Fi")
        .checked(true)
        .onChange(on -> status.setText(on ? "Connecting..." : "Off"));
page.add(wifi.peer());
```

### Slider

```java
SwingSlider volume = ui.slider(0, 100)
        .value(30)
        .step(5)
        .valueLabel(SliderValueLabel.AUTO)
        .accessibleName("Volume")
        .onChangeCommitted(values -> status.setText("Volume " + values.get(0)));
page.add(volume.peer());

double current = volume.value();
```

`onChange` runs many times during a drag. Use `onChangeCommitted` for slow work such as saving.

Set two values to select a range, and marks to label or limit the choices:

```java
SwingSlider price = ui.slider(0, 500).values(100, 250).step(10);

SwingSlider quality = ui.slider(0, 100)
        .marks(new SliderMark(0, "Low"), new SliderMark(50, "Medium"), new SliderMark(100, "High"))
        .marksOnly(true);
```

### Choosing from a list

Use `select` for single or multiple selection, with optional separate labels:

```java
SwingSelect tags = ui.select()
        .label("Tags")
        .option("scifi", "Science fiction")     // value, then the text shown
        .option("fantasy", "Fantasy")
        .multiple(true)
        .onChange(values -> status.setText("Chosen: " + values));
page.add(tags.peer());
```

## Forms

`FormDialog` shows a modal form and returns the result, or empty when the user cancels.

```java
SwingTextField title = ui.textfield().label("Title").required(true);
SwingTextField year = ui.textfield().label("Year");
SwingSelect state = ui.select("available", "borrowed", "lost");

Optional<Book> result = ui.<Book>form(app.frame(), "New book")
        .addText(title)
        .addText(year)
        .addDrop("Status", state)
        .validate(() -> {
            if (title.text().isBlank()) {
                return "Title is required.";
            }
            if (!year.text().matches("\\d{1,4}")) {
                return "Year must be a number.";
            }
            return null;    // valid
        })
        .result(() -> Optional.of(new Book(null, title.text().trim(), state.selected(),
                Integer.valueOf(year.text()))))
        .show();

result.ifPresent(book -> status.setText("Created " + book.title()));
```

To edit, fill the inputs from the existing item first, for example `ui.textfield(book.title())`.

> Do not save inside `result(...)`. Returning an empty `Optional` there means "invalid" and keeps
> the dialog open, so the user could press OK and save twice. Build the value, then save it after
> `show()` returns.

## Feedback

### Alert

Use an alert for a message that stays in the page, and a dialog when the user must answer.

```java
SwingAlert failed = ui.alert(AlertSeverity.ERROR, "The order could not be saved.")
        .title("No connection");
failed.onClose(() -> failed.peer().setVisible(false));
page.add(failed.peer());
```

The close button only calls your handler. To close with an animation, wrap the alert:

```java
SwingAlert saved = ui.alert("Saved");
SwingTransition collapse = ui.collapse(saved.peer()).show();
saved.onClose(collapse::hide);
page.add(collapse.peer());
```

### Skeleton

Show skeletons where the content will appear, then swap them for the content:

```java
CardLayout cards = new CardLayout();
JPanel area = new JPanel(cards);
area.add(ui.skeleton(SkeletonVariant.ROUNDED).height(200).peer(), "loading");
area.add(grid.peer(), "loaded");

cards.show(area, "loaded"); // when the data has arrived
```

### Progress

Without a value, the indicators only show that something is going on:

```java
page.add(ui.circularProgress().accessibleName("Loading orders").peer());
```

Choose a variant with a value when you know how much is done:

```java
LinearProgress upload = ui.linearProgress()
        .variant(LinearProgressVariant.DETERMINATE)
        .bounds(0, 8)
        .showLabel(true)
        .accessibleName("Upload");
page.add(upload.peer());

upload.value(3);
```

### Dialog

To ask before something is lost:

```java
SwingDialog.confirm(page, "Delete this order?", "This cannot be undone.", "Delete",
        () -> status.setText("Deleted"));
```

For anything else, build the dialog. `open()` returns at once. Do the work in the actions, and close the dialog there:

```java
SwingDialog receipt = ui.dialog(page)
        .title("Print the receipt?")
        .text("The order was saved.");
receipt.actions(
        ui.button("Not now").onClick(receipt::close),
        ui.button("Print").variant(ButtonVariant.CONTAINED).onClick(() -> {
            receipt.close();
            status.setText("Printing");
        }));

receipt.open();
```

Escape and a click outside also close it. Use `dismissible(false)` when the user must choose an action,
and `onClose` to react when they do not choose one.

`content(...)` accepts any component:

```java
SwingTextField name = ui.textfield().label("Name");
SwingDialog form = ui.dialog(page).title("New user").content(name.peer());
form.actions(ui.button("Save").onClick(form::close));
```

## Data grid

### Columns

```java
SwingDataGrid<Book> grid = ui.dataGrid();
grid.columns(List.of(
        Column.of("Title", String.class, Book::title).width(240).hideable(false),
        Column.of("Status", String.class, Book::status)
                .formatter(value -> value.toUpperCase(Locale.ROOT)),
        Column.of("Year", Integer.class, Book::year).width(80)));
page.add(grid.peer(), BorderLayout.CENTER);
```

The quick filter, header sorting, column selector and pager are built in. The quick filter looks
at the formatted text of the visible columns, so users find what they see. Sorting uses the raw
value, so keep numbers and dates typed. Numbers are aligned to the right.

### Rows

```java
grid.loading(true);             // shows "Loading..." over the rows
grid.rows(books.findAll());     // in a real screen, load in the background
grid.loading(false);
grid.pageSizeOptions(10, 25, 50).pageSize(25);
grid.onRowDoubleClick(book -> status.setText("Open " + book.title()));
```

`updateRow`, `removeRow` and `rowAt` take the position in `rows()`, not the visible row.

### Selection

One row can be selected by default. Add checkboxes to let users select several:

```java
grid.checkboxSelection(true);
grid.onRowSelectionModelChange(selected -> status.setText(selected.size() + " selected"));

List<Book> chosen = grid.rowSelectionModel();   // read it later, for example in a button handler
```

- The selection covers all pages and is kept while the user sorts, filters or changes page. It can
  therefore include rows that are not visible; show the count before a bulk action.
- Clicking a checkbox adds or removes a row. Clicking elsewhere in a row selects only that row.
- Rows are matched by identity. Reloading with new objects clears the selection.

### Add, edit and delete

```java
grid.setCrudEnabled(true);     // Add button and right-click menu
grid.setCreateHandler(() -> askForBook(null));             // the returned book is appended
grid.setEditHandler(existing -> askForBook(existing));     // the returned book replaces the row
grid.setDeleteHandler(book -> books.delete(book.id()));    // runs after the user confirms
```

Edit and Delete need exactly one selected row.

This version suits data in memory or a very fast store. When saving is slow, start the save in
the background, return `Optional.empty()`, and reload the grid when it finishes:

```java
grid.setCreateHandler(() -> {
    askForBook(null).ifPresent(book -> saveThenReload(book));
    return Optional.empty();    // the reload will show the new row
});
```

The row disappears right after the delete handler returns. If a background delete fails, reload
the grid to bring the row back.

### Export

Every grid has an Export button for CSV, Excel and print. Users get what they see: the visible
columns, and the rows that match the search, on all pages. If rows are selected, only those are
exported; the menu shows how many. Set what fits your screen:

```java
grid.exportFileName("books");
grid.csvOptions(new ExportOptions<Book>().delimiter(';').utf8WithBom(true));    // opens well in Excel
grid.excelOptions(new ExportOptions<Book>().rowsToExport(ExportRows.ALL));      // ignore search and selection
grid.printOptions(new ExportOptions<Book>().disableToolbarButton(true));        // no print entry
```

To export from your own button, call the grid:

```java
page.add(ui.button("Print list").onClick(grid::exportDataAsPrint).peer(), BorderLayout.SOUTH);
```

- Turn on `utf8WithBom` when people open the CSV file in Excel. Without it, Vietnamese text is garbled.
- Leave out a sensitive or purely visual column with `Column.disableExport(true)`. Hiding a column is not
  enough, because users can show it again.
- Exports use the column's `formatter`, not its `renderer`. Excel gets real numbers, so that users can add them up.
- To get a PDF, users choose "Microsoft Print to PDF" as the printer.

## Pagination

`DataGrid` already has one. Use it on its own for lists or cards that you page yourself:

```java
SwingPagination pages = ui.pagination(10)       // < 1 2 … 5 … 9 10 >
        .page(5)
        .onChange(number -> status.setText("Page " + number));
page.add(pages.peer());
```

Page numbers start at 1, unlike `DataGrid.page(...)`, which starts at 0. After loading or
filtering, call `count(...)` with the new number of pages. To show the neighbors of the current
page as well, use `siblingCount(1)`.

## CRUD pages

For a standard resource, `crud` builds the list, create, edit and show pages for you and runs
the data source in the background. Items must be mutable, because form fields write into them.

```java
SwingCrud<Note> crud = ui.<Note>crud()
        .dataSource(noteSource)                 // implements CrudDataSource<Note>
        .rootPath("/notes")
        .idOf(note -> note.id)
        .defaultValues(Note::new)
        .columns(List.of(
                Column.of("Title", String.class, (Note note) -> note.title).width(220),
                Column.of("Status", String.class, (Note note) -> note.status)))
        .fields(List.of(
                CrudField.<Note>text("Title", note -> note.title, (note, value) -> note.title = value)
                        .required(),
                CrudField.<Note>drop("Status", List.of("draft", "published"),
                        note -> note.status, (note, value) -> note.status = value)))
        .build();
page.add(crud.peer(), BorderLayout.CENTER);
```

`CrudField.toggle` adds a switch. Any other component works with `CrudField.of`; say how to read and write its value
as text:

```java
CrudField<Note> title = CrudField.<Note>of("Title", fieldUi -> {
    SwingTextField area = fieldUi.textfield().label("Title").fullWidth(true).multiline(true);
    return new CrudField.Editor(area.peer(), area::text, area::text, area::setError);
}, note -> note.title, (note, value) -> note.title = value);
```

The last argument shows a validation message at the component. Without it, the message appears above the buttons.

The list can be [exported](#export) without further code. Change its grid with `dataGrid`:

```java
SwingCrud<Note> notes = ui.<Note>crud()
        .dataGrid(list -> list.csvOptions(new ExportOptions<Note>().utf8WithBom(true)));
```

Choose `dataGrid` with `FormDialog` instead when the screen needs its own layout or extra actions.

## Background work

Never call the database or network on the EDT: the window freezes until the call returns. Load
in a `SwingWorker` and update components in `done()`, which runs on the EDT.

```java
grid.loading(true);
new SwingWorker<List<Book>, Void>() {
    @Override
    protected List<Book> doInBackground() {
        return books.findAll();
    }

    @Override
    protected void done() {
        grid.loading(false);
        try {
            grid.rows(get());
            status.setText("Loaded");
        } catch (Exception ex) {
            status.setText("Could not load: " + ex.getMessage());
        }
    }
}.execute();
```

`Screens/Order/OrderListScreen.java` shows loading and saving in a complete screen.

## Import and export

Use this for files that are imported again. To only export a grid, use its own [Export](#export) button.

The toolbar handles file choosing, CSV/XLSX, the preview and errors. You describe the columns,
turn each row into an item, and decide what to do with the imported items.

```java
FileImportExport<Book, JPanel> transfer = ui.<Book>fileImportExport()
        .setColumns(List.of(
                TabularColumn.of("Title", Book::title),
                TabularColumn.of("Year", Book::year)))
        .setItems(grid::rows)
        .setRowMapper(row -> {
            String title = row.valueOrDefault("Title", "").trim();
            String year = row.valueOrDefault("Year", "").trim();
            if (title.isEmpty()) {
                return TabularRowResult.invalid("Title", "Title is required.");
            }
            if (!year.matches("\\d{1,4}")) {
                return TabularRowResult.invalid("Year", "Year must be a number.");
            }
            return TabularRowResult.valid(new Book(null, title, "available", Integer.valueOf(year)));
        })
        .setImportHandler(imported -> imported.forEach(grid::addRow));
page.add(transfer.peer(), BorderLayout.NORTH);
```

- Export writes every item from `setItems`, not just the current page or search result.
- An imported file must contain every configured header, in any order.
- Invalid rows appear in the preview. If the user confirms, only the valid rows are imported.
- Files are limited to 20 MB, 10,000 rows and 250,000 cells.
- The mapper runs in the background, so it must not touch components.

## File drop

```java
FileDropZone<JPanel> zone = ui.fileDropZone()
        .setPrompt("Drop a cover image here")
        .onFilesDropped(paths -> status.setText("Received " + paths))
        .onDropRejected(reason -> status.setText(reason));
zone.peer().setPreferredSize(new Dimension(480, 220));
page.add(zone.peer(), BorderLayout.CENTER);
```

The zone checks that the files exist and previews the first image. It does not check the file
type or copy anything; do both in `onFilesDropped`, and process large files in the background.

## Dashboard

Query and format the data yourself, then pass the results as one snapshot:

```java
Dashboard<JScrollPane> dashboard = ui.dashboard()
        .setTitle("Library overview")
        .setData(DashboardData.builder()
                .kpi("Active loans", "128", "+12 this week")
                .kpi("Overdue", "8")
                .barChart("Loans by status", List.of("Active", "Overdue"), List.of(128.0, 8.0))
                .lineChart("Loans per month", List.of("Jan", "Feb"),
                        ChartSeries.of("Borrowed", List.of(42.0, 58.0)),
                        ChartSeries.of("Returned", List.of(40.0, 51.0)))
                .build());
page.add(dashboard.peer(), BorderLayout.CENTER);
```

Every series needs exactly one number per label. To add a Refresh button, call
`setRefreshHandler`, load in a `SwingWorker`, and call `setData` again in `done()`.

## Navigation

`MainScreen` combines a sidebar with one page per item:

```java
MainScreen main = new MainScreen(ui);
main.add("Books", booksPanel);
main.add("Settings", settingsPanel);
app.setContent(main);
```

To add a screen to the desktop app, write a `JPanel` in the `Screens` package and register it
with `main.add(...)` in `SwingLauncher`.

For navigation of your own, use the sidebar directly. It does not move the highlight on click,
so do that in the action:

```java
SwingSideBar nav = ui.sidebar().addSection("Library");
nav.addItem("Books", () -> {
    nav.setActive(0);
    app.setContent(booksPanel);
});
nav.addItem("Settings", ui.icon(MaterialIcon.INFO), () -> {
    nav.setActive(1);
    app.setContent(settingsPanel);
});
app.sidebar(nav);
app.changeDock(nav, Dock.RIGHT);    // moves it later; nav.setDock alone does not
```

`LoginScreen` checks only the format of the input. Check the credentials in its handler:

```java
LoginScreen login = new LoginScreen(ui)
        .onSubmit(credentials -> status.setText("Signing in " + credentials.email()));
app.setContent(login);
```

## Animation

Wrap a component, add the wrapper to the layout, then show or hide it:

```java
SwingTransition details = ui.collapse(detailsPanel).duration(300);
page.add(details.peer());

SwingButton toggle = ui.button("Details");
toggle.onClick(() -> {
    if (details.isShown()) {
        details.hide();
    } else {
        details.show();
    }
});
```

- Wrapped components start hidden. To start visible, call `.duration(0).show()` and then set the
  real duration.
- Use `collapse` when the content below should move. `fade`, `grow`, `slide` and `zoom` keep the
  layout still while they play.
- A hidden wrapper takes no space. To avoid a jump, put it in a container with a fixed preferred
  size.
- To remove a component after it has faded out, do it in `onEnd`.
- Transitions play at the refresh rate of the display, but share the EDT with everything else. Load
  data before `show()` or in the background, not while the transition plays.

## Theme

`ui.app(...)` installs the theme. Let users switch it from the header:

```java
app.addHeaderAction(ui.themeSelector().peer());
```

In your own panels, take colors, fonts and spacing from `Theme`:

```java
JPanel card = new JPanel(new BorderLayout(Theme.GAP, Theme.GAP));
card.setBackground(Theme.surface());
card.setBorder(Theme.cardBorder());
JLabel heading = new JLabel("Details");
heading.setFont(Theme.FONT_BOLD);
heading.setForeground(Theme.mutedText());
card.add(heading, BorderLayout.NORTH);
```

These colors follow a theme switch; hard-coded ones do not. In a custom `paintComponent`, call
`Theme.accent()` and the others while painting instead of storing the color.

## Layout

The parent decides the final size of a component; a preferred size is only a request.

| You want | Use |
| --- | --- |
| A form, or components below each other | `ui.stack()` |
| Buttons or fields beside each other | `ui.row()` |
| Columns that line up, or cards that move to a new row | `ui.grid()` |
| A card, or space around one component | `ui.box(content)` |
| A page that stays readable in a wide window | `ui.container(content)` |
| A page with a side bar, header or footer | `BorderLayout` |
| One page at a time | `CardLayout`, or `MainScreen` |
| A form in its own window | `FormDialog` |

After changing sizes on a visible screen, call `revalidate()`. The layout components do this themselves when you
change them, or hide, add or remove a child.

### Stack

Children keep their height and stay at the top, however high the page is. Give one child the remaining space with
`grow`:

```java
JPanel buttons = ui.row().gap(8).justify(Justify.END)
        .add(ui.button("Cancel").peer(), ui.button("Save").peer())
        .peer();
JPanel screen = ui.stack().gap(16)
        .add(ui.textfield().label("Search").fullWidth(true).peer())
        .grow(ui.dataGrid().peer())
        .add(buttons)
        .peer();
```

Gaps are in pixels, not in steps of 8 as in MUI. Put stacks into each other when gaps differ.

Buttons, fields and selects keep their natural width in a stack. To fill it, use `fullWidth(true)` where the component
has it; otherwise use `ui.row().grow(...)` or a grid.

### Grid

A row has 12 columns. Give each item a number of columns, let it share what is free, or keep its natural width:

```java
JPanel form = ui.grid().gap(16)
        .add(ui.textfield().label("First name").peer(), 6)
        .add(ui.textfield().label("Last name").peer(), 6)
        .add(ui.textfield().label("Street").peer())
        .add(ui.button("Find").peer(), GridSize.auto())
        .peer();
```

For cards, name the span for a narrow grid first and then what changes from a width upwards. The width is that of the
grid, not of the window, so it also works beside a side bar:

```java
GridSize card = GridSize.of(12).from(Breakpoint.SM, 6).from(Breakpoint.LG, 3);
SwingGrid cards = ui.grid().gap(16);
for (String name : List.of("Rooms", "Guests", "Orders", "Revenue")) {
    cards.add(ui.box(new JLabel(name)).padding(16).color(BoxColor.SURFACE).border(true).peer(), card);
}
```

Put a grid with many cards in a `JScrollPane`. It then follows the width and scrolls only vertically.

### Box and Container

```java
JPanel card = ui.box(new JLabel("Welcome"))
        .padding(24).color(BoxColor.SURFACE).border(true).rounded(8)
        .peer();
JPanel screen = ui.container(card).maxWidth(ContainerWidth.MD).peer();
```

Colors follow the theme. With rounded corners, keep some padding: content that paints its own background would cover
them.

`javax.swing.Box` and `java.awt.Container` have the same names as the types here. If the compiler does not find
`padding` or `maxWidth`, check the import; code that only uses the factories needs none.

## Testing

Tests run without a display, so test components and panels, not `JFrame` or dialogs. Work on
the EDT:

```java
SwingUtilities.invokeAndWait(() -> {
    SwingTextField field = new UI().textfield().maxLength(3);
    field.text("abcdef");
    assertThat(field.text()).isEqualTo("abc");
});
```

A row mapper can be tested without a file by building its input with `TabularRow.of(2, Map.of("Title", "Dune"))`.

```bash
./gradlew test
```

## Troubleshooting

| Problem | What to do |
| --- | --- |
| The app shows "Could not start the application context" | Start PostgreSQL and check the `pms.database.*` values in `.env`; `.env.example` lists them. Then run `./gradlew runUi`. |
| `HeadlessException` | The code opened a window without a display. In tests, use the component without `SwingApp` or `FormDialog`. |
| A component does not appear | Add `peer()`, not the wrapper. For a transition, add the transition's `peer()` and call `show()`. |
| Import stays disabled | Set the columns, the row mapper and the import handler. Export needs only the columns. |
| "Crud is not built" | Call `build()` before `peer()`. |
| The window freezes | Something slow runs on the EDT; see [Background work](#background-work). |
