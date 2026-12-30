## AnimationEasing.java

### `public enum AnimationEasing`

Easing curves matching MUI's cubic-bezier presets.


### `public double apply(double t)`

Maps linear progress to eased progress.

- `t`: linear progress; values outside 0..1 are clamped
- Returns: eased progress in 0..1
- Raises `IllegalArgumentException`: when `t` is NaN

## FrameClock.java

### `public final class FrameClock`

Runs every active animation once per display frame, on the EDT.

Used by the components of this library; screens use `Transition` instead.
`javax.swing.Timer` follows the coarse Windows clock (15.6 ms steps), so a 16 ms timer really
fires every 31 ms. One shared thread that sleeps until the next frame is precise, and lets
animations that run together share one repaint. The thread ends when nothing is animating.

### `public static synchronized void start(Runnable frame, GraphicsConfiguration screen)`

Calls `frame` once per display frame until it is stopped; starting it twice has no effect.

- `frame`: callback, run on the EDT
- `screen`: where the animation is shown; `null` uses 60 frames per second

### `public static synchronized void stop(Runnable frame)`

Stops calling `frame`; does nothing when it is not running.

## ShowingAnimation.java

### `public final class ShowingAnimation`

Runs an endless animation only while its component is visible, so hidden pages cost nothing.

Used by the components of this library.

### `public ShowingAnimation(JComponent component, Runnable frame)`

Creates a disabled animation.

- `component`: component whose visibility is followed
- `frame`: called once per display frame on the EDT

### `public void enabled(boolean enabled)`

Turns the animation on or off; it still waits until the component is visible.

## SwingTransition.java

### `public class SwingTransition implements Transition`

Default `Transition` implementation: a transparent wrapper panel around one component.

It transforms the painting of its child, or its own height for `COLLAPSE`.
> Note: Heavyweight (AWT-native) children cannot be faded or transformed.
> Note: `COLLAPSE` needs a parent layout that honours preferred heights, such as `BoxLayout`.

### `public SwingTransition(TransitionType type, JComponent target)`

Wraps a component in a hidden transition.

- `type`: effect to play
- `target`: component to wrap; it is moved into the wrapper
- Raises `NullPointerException`: when an argument is `null`

## Transition.java

### `public interface Transition`

A wrapper that shows and hides a Swing component with an MUI-style transition.

Starts hidden. Option setters return this transition for chaining and apply from the next
`show()` or `hide()`; a running animation keeps the options it started with.
> Note: Use on the EDT only. A hidden wrapper takes no layout space.

### `JComponent peer();`

The wrapper component to add to layouts and containers.


### `Transition duration(int duration);`

Sets the total animation time.

- `duration`: milliseconds, default `225`; `0` jumps straight to the final state
- Raises `IllegalArgumentException`: when negative

### `int duration();`

Returns the animation time in milliseconds.


### `Transition delay(int delay);`

Sets how long to wait before the animation starts.

- `delay`: milliseconds, default `0`
- Raises `IllegalArgumentException`: when negative

### `int delay();`

Returns the start delay in milliseconds.


### `Transition easing(AnimationEasing easing);`

Sets the easing curve, default `EASE_IN_OUT`.

- Raises `NullPointerException`: when `easing` is `null`

### `AnimationEasing easing();`

Returns the easing curve.


### `Transition direction(TransitionDirection direction);`

Sets the entry/exit edge for `SLIDE`, default `DOWN`; other types ignore it.

- Raises `NullPointerException`: when `direction` is `null`

### `TransitionDirection direction();`

Returns the entry/exit edge used by `SLIDE`.


### `Transition onStart(Runnable handler);`

Sets the handler run once when an animation starts, after the delay; `null` clears it.


### `Transition onEnd(Runnable handler);`

Sets the handler run once when an animation finishes; `null` clears it.

It does not run for an animation that was reversed or cancelled.

### `Transition show();`

Animates the wrapped component in; does nothing when it is already shown or showing.

Called while hiding, it reverses from the current frame.

### `Transition hide();`

Animates the wrapped component out; does nothing when it is already hidden or hiding.

Called while showing, it reverses from the current frame.

### `void cancel();`

Stops a running animation without firing `onEnd` and keeps the current frame.


### `boolean isAnimating();`

Returns whether an animation is running, including its delay.


### `boolean isShown();`

Returns whether the component is shown or on its way in or out.

Stays `true` while hiding and becomes `false` when the hide completes.

## TransitionDirection.java

### `public enum TransitionDirection`

Edge from which a `SLIDE` transition enters and exits: `UP`, `DOWN`, `LEFT` or `RIGHT`.

## TransitionType.java

### `public enum TransitionType`

MUI-style transition kind supported by `Transition`.

- `FADE`: opacity from 0 to 1.
- `GROW`: scale from 75% to 100% together with opacity.
- `SLIDE`: moves in from the edge set by `Transition.direction`.
- `ZOOM`: scale from 0% to 100%.
- `COLLAPSE`: preferred height from 0 to the natural height, so siblings move along.

## Button.java

### `public interface Button<T extends JComponent>`

Material-style push button with variants, palette colors, sizes, icons and a loading state.

Setters return this button for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Button<T> text(String text);`

Sets the button text; `null` becomes empty.


### `String text();`

Returns the button text.


### `Button<T> variant(ButtonVariant variant);`

Sets the visual emphasis, default `TEXT`.

- Raises `NullPointerException`: when `variant` is `null`

### `ButtonVariant variant();`

Returns the visual emphasis.


### `Button<T> color(ButtonColor color);`

Sets the palette role, default `PRIMARY`.

- Raises `NullPointerException`: when `color` is `null`

### `ButtonColor color();`

Returns the palette role.


### `Button<T> size(ButtonSize size);`

Sets the button size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `ButtonSize size();`

Returns the button size.


### `Button<T> startIcon(Icon icon);`

Sets the icon before the text; `null` removes it.


### `Button<T> endIcon(Icon icon);`

Sets the icon after the text; `null` removes it.


### `Button<T> fullWidth(boolean fullWidth);`

Stretches the button across the available width in BoxLayout/BorderLayout.


### `boolean isFullWidth();`

Returns whether the button stretches across the available width.


### `Button<T> setEnabled(boolean enabled);`

Enables or disables the button.


### `boolean isEnabled();`

Returns whether the button currently accepts clicks.


### `Button<T> loading(boolean loading);`

Disables clicks and shows a progress indicator while the action runs.


### `boolean isLoading();`

Returns whether the progress indicator is shown.


### `Button<T> onClick(Runnable handler);`

Runs on click; `null` clears the handler.


### `T peer();`

Returns the Swing component to add to a layout.

## ButtonColor.java

### `public enum ButtonColor`

Palette role of a `Button`, mirroring MUI's `color` prop: `PRIMARY`, `SECONDARY` or `ERROR`.

## ButtonSize.java

### `public enum ButtonSize`

Size of a `Button`, mirroring MUI's `size` prop: `SMALL`, `MEDIUM` or `LARGE`.

## ButtonVariant.java

### `public enum ButtonVariant`

Visual emphasis of a `Button`, mirroring MUI's `variant` prop: `TEXT`, `CONTAINED` or `OUTLINED`.

## SwingButton.java

### `public class SwingButton implements Button<JButton>`

Default `Button` implementation.

Painted directly from the active `Theme` so contained/outlined/text variants and loading
state stay correct after a runtime theme switch.

### `public SwingButton()`

Creates a button without text.


### `public SwingButton(String text)`

Creates a button.

- `text`: button text; `null` becomes empty

## Checkbox.java

### `public interface Checkbox<T extends JComponent>`

Material-style checkbox with checked, unchecked and indeterminate visual states.

Setters return this checkbox for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Checkbox<T> checked(boolean checked);`

Sets the checked state without calling the `onChange` handler.


### `boolean checked();`

Returns whether the checkbox is checked.


### `Checkbox<T> indeterminate(boolean indeterminate);`

Shows the dash state visually; the checked value is kept unchanged.

The next user click clears it.

### `boolean isIndeterminate();`

Returns whether the dash state is shown.


### `Checkbox<T> label(String label);`

Sets the text beside the box; `null` becomes empty.


### `String label();`

Returns the label text.


### `Checkbox<T> required(boolean required);`

Draws a red asterisk after the label.


### `boolean isRequired();`

Returns whether the required marker is drawn.


### `Checkbox<T> color(CheckboxColor color);`

Sets the palette role, default `PRIMARY`.

- Raises `NullPointerException`: when `color` is `null`

### `CheckboxColor color();`

Returns the palette role.


### `Checkbox<T> size(CheckboxSize size);`

Sets the box size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `CheckboxSize size();`

Returns the box size.


### `Checkbox<T> icon(Icon icon);`

Sets a custom unchecked icon; `null` restores the default painting.


### `Checkbox<T> checkedIcon(Icon icon);`

Sets a custom checked icon; `null` restores the default painting.


### `Checkbox<T> indeterminateIcon(Icon icon);`

Sets a custom indeterminate icon; `null` restores the default painting.


### `Checkbox<T> setEnabled(boolean enabled);`

Enables or disables user interaction.


### `boolean isEnabled();`

Returns whether the user can toggle the checkbox.


### `Checkbox<T> onChange(Consumer<Boolean> handler);`

Called with the new value after the user toggles the checkbox; `null` clears.


### `T peer();`

Returns the Swing component to add to a layout.

## CheckboxColor.java

### `public enum CheckboxColor`

Palette role of a `Checkbox`, mirroring MUI's `color` prop: `DEFAULT`, `PRIMARY`, `SECONDARY` or `ERROR`.

## CheckboxSize.java

### `public enum CheckboxSize`

Size of a `Checkbox`, mirroring MUI's `size` prop: `SMALL` or `MEDIUM`.

## SwingCheckbox.java

### `public class SwingCheckbox implements Checkbox<JToggleButton>`

Default `Checkbox` implementation backed by a custom-painted `JToggleButton`.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingCheckbox()`

Creates an unchecked checkbox without a label.


### `public SwingCheckbox(String label)`

Creates an unchecked checkbox.

- `label`: text beside the box; `null` becomes empty

## AntTheme.java

### `public final class AntTheme`

Default light theme matching the original presentation colors.


### `public static final ThemePalette PALETTE = new ThemePalette(`

Palette with id `ant`; the default theme.

## MonokaiTheme.java

### `public final class MonokaiTheme`

Dark Monokai theme.


### `public static final ThemePalette PALETTE = new ThemePalette(`

Palette with id `monokai`.

## PlainMenuItem.java

### `public final class PlainMenuItem extends JMenuItem`

Text-only popup menu entry in the colors of the theme, without the icon column of the look and feel.


### `public PlainMenuItem(String label, int pad)`

Creates an entry.

- `label`: entry text
- `pad`: space left and right of the text, in pixels

## SwingApp.java

### `public class SwingApp`

Frame shell with a header, a swappable content area, and a status bar.


### `public static final int DEFAULT_WIDTH = 960;`

Initial frame width in pixels.


### `public static final int DEFAULT_HEIGHT = 600;`

Initial frame height in pixels.


### `public static final int MIN_WIDTH = 640;`

Initial minimum frame width in pixels.


### `public static final int MIN_HEIGHT = 420;`

Initial minimum frame height in pixels.


### `public SwingApp(String title)`

Installs the theme and creates a hidden frame; call `show()` to display it.

Closing the frame exits the JVM.
- `title`: text for the window and the header

### `public SwingApp size(int width, int height)`

Sets the frame size in pixels.


### `public SwingApp minSize(int width, int height)`

Sets the smallest size the user can resize the frame to, in pixels.


### `public SwingApp title(String title)`

Changes the window and header title.


### `public SwingApp setContent(JComponent component)`

Replaces the content area, keeping the header, sidebar and footer.


### `public JPanel content()`

Returns the content panel between the header and the status bar.


### `public SwingApp setStatus(String message)`

Sets the status bar text; `null` clears it.


### `public SwingApp addHeaderAction(JComponent component)`

Adds an action component (for example a theme selector or button) to the header.


### `public <T extends JComponent> void sidebar(SideBar<T> bar)`

Adds a sidebar at the edge given by its `dock()`.


### `public <T extends JComponent> void changeDock(SideBar<T> bar, Dock dock)`

Moves an already-added sidebar to the requested edge.

`SideBar.setDock` only stores the preference; this method also updates the parent layout.
- Raises `IllegalArgumentException`: when `dock` is `null`

### `public void sidebar(JComponent component)`

Adds any component as a left sidebar.


### `public void sidebar(JComponent component, boolean right)`

Adds any component as a sidebar.

- `component`: sidebar content
- `right`: `true` for the right edge, `false` for the left edge

### `public <T extends JComponent> void add(TextField<T> component)`

Appends a text field to the vertical content stack.


### `public <T extends JComponent> void add(SideBar<T> component)`

Appends a sidebar to the vertical content stack; use `sidebar` to dock it instead.


### `public void add(JComponent component)`

Appends a component to the vertical content stack.

> Note: `setContent` removes the stack, so components added afterwards are not visible.

### `public <T extends JComponent> void add(TextField<T> component, String zone)`

Adds a text field to a zone; see `add(JComponent, String)`.


### `public <T extends JComponent> void add(SideBar<T> component, String zone)`

Adds a sidebar to a zone; see `add(JComponent, String)`.


### `public <T, P extends JComponent> void add(DataGrid<T, P> component)`

Appends a data grid to the vertical content stack.


### `public void add(JComponent component, String zone)`

Adds a component to a `BorderLayout` zone of the frame.

- `component`: component to add
- `zone`: `BorderLayout` constant; `WEST` adds a left sidebar

### `public void center()`

Centers the frame on the screen; does not show it. Safe to call from any thread.


### `public void show()`

Centers and shows the frame. Safe to call from any thread.


### `public JFrame frame()`

Returns the underlying frame, for example as a dialog owner.

## Theme.java

### `public final class Theme`

Central facade for the active theme's colors, plus shared fonts and spacing.

Also installs UIManager defaults so every component looks consistent without an external
look and feel.

### `public static final int GAP = 8;`

Standard gap between components, in pixels.


### `public static final int PAD = 16;`

Standard padding inside cards and the frame, in pixels.


### `public static final Font FONT = new Font(fontFamily(), Font.PLAIN, 13);`

Base font, using the platform's usual UI family.


### `public static final Font FONT_BOLD = FONT.deriveFont(Font.BOLD);`

Bold variant of the base font.


### `public static final Font TITLE_FONT = FONT.deriveFont(Font.BOLD, 18f);`

Large bold font for titles.


### `public static Color background()`

Returns the active window background color.


### `public static Color surface()`

Returns the active card and input background color.


### `public static Color border()`

Returns the active border color.


### `public static Color text()`

Returns the active primary text color.


### `public static Color mutedText()`

Returns the active secondary text color.


### `public static Color accent()`

Returns the active accent color.


### `public static Color danger()`

Returns the active error color.


### `public static Color success()`

Returns the active success color.


### `public static Color info()`

Returns the active info color.


### `public static Color warning()`

Returns the active warning color.


### `public static Color tableHeader()`

Returns the active table header background color.


### `public static Color tableAlternate()`

Returns the active alternate table row color.


### `public static Color mix(Color from, Color to, double weight)`

Mixes two colors.

- `weight`: share of `to`, from 0 to 1

### `public static void install()`

Installs the system look and feel and the active palette as `UIManager` defaults.

Call before creating components; existing ones are updated by `refreshAll()`.

### `public static Border cardBorder()`

Creates a line border with standard padding in the active border color.


### `public static Border padded()`

Creates an empty border with standard padding.


### `public static void apply(Window window)`

Sets the base font on a window; `null` is ignored.


### `public static void refresh(Component component)`

Re-applies the active palette colors to an existing component tree.

Only colors that belong to a registered palette are replaced; custom colors are kept.
- `component`: root of the tree; `null` is ignored

### `public static void refreshAll()`

Re-applies the active palette to every open window.

## ThemeManager.java

### `public final class ThemeManager`

Holds the active theme and coordinates runtime application.


### `public static ThemePalette current()`

Returns the active palette.


### `public static List<ThemePalette> list()`

Returns every built-in palette in display order.


### `public static ThemePalette setTheme(String id)`

Activates a theme and repaints every open window; does nothing when it is already active.

Safe to call from any thread; blocks until the EDT has applied the theme.
- `id`: palette id, for example `ant`
- Returns: the active palette
- Raises `IllegalArgumentException`: when no theme has this id

### `public static void reset()`

Restores the default theme and repaints every open window.


### `public static void addListener(Runnable listener)`

Registers a listener invoked on the EDT after the active theme changes.


### `public static void removeListener(Runnable listener)`

Removes a previously registered theme change listener.

## ThemePalette.java

### `public record ThemePalette(`

Immutable set of visual tokens for a presentation theme.

- `id`: stable identifier used by `ThemeManager.setTheme`
- `displayName`: name shown in the theme selector
- `background`: window background
- `surface`: card and input background
- `border`: border and divider color
- `text`: primary text
- `mutedText`: secondary text
- `accent`: accent and primary actions
- `danger`: errors and destructive actions
- `success`: completed work
- `info`: neutral information
- `warning`: something that needs attention
- `tableHeader`: table header background
- `tableAlternate`: alternate table row background
- Raises `IllegalArgumentException`: when a text is blank or a color is `null`

### `public Color[] colors()`

Token colors in a fixed order shared by every palette.

## ThemeRegistry.java

### `public final class ThemeRegistry`

Ordered catalog of built-in themes.


### `public static List<ThemePalette> all()`

Returns every built-in palette in display order.


### `public static Optional<ThemePalette> find(String id)`

Finds a palette by id; empty when there is none.


### `public static Optional<ThemePalette> findByName(String displayName)`

Finds a palette by display name; empty when there is none.


### `public static ThemePalette require(String id)`

Returns the palette with the given id.

- Raises `IllegalArgumentException`: when no theme has this id

## ThemeSelector.java

### `public class ThemeSelector`

Drop-down that lists every built-in theme and applies the selected one at runtime.


### `public ThemeSelector()`

Creates a selector with the active theme preselected.


### `public ThemeSelector select(String id)`

Applies a theme and selects it in the drop-down.

- `id`: palette id
- Raises `IllegalArgumentException`: when no theme has this id

### `public String selected()`

Returns the display name of the active theme.


### `public JButton peer()`

Returns the Swing component to add to a layout.

## TokyoNightTheme.java

### `public final class TokyoNightTheme`

Dark Tokyo Night theme.


### `public static final ThemePalette PALETTE = new ThemePalette(`

Palette with id `tokyo-night`.

## UI.java

### `public class UI`

Single entry point for creating components, so screens never instantiate Swing implementations directly.


### `public SwingApp app(String title)`

Creates the application window shell.


### `public SwingTextField textfield()`

Creates an empty text field.


### `public SwingTextField textfield(String text)`

Creates a text field with initial text.


### `public SwingButton button()`

Creates a button without text, for example for an icon.


### `public SwingButton button(String text)`

Creates a button with text.


### `public SwingCheckbox checkbox()`

Creates a checkbox without a label.


### `public SwingCheckbox checkbox(String label)`

Creates a checkbox with a label.


### `public SwingSwitch switchInput()`

Creates a switch that is off and has no label.


### `public SwingSwitch switchInput(String label)`

Creates a switch that is off, with a label.


### `public SwingSlider slider()`

Creates a slider from `0` to `100`.


### `public SwingSlider slider(double min, double max)`

Creates a slider between two bounds, starting at the lower one.


### `public SwingSelect select()`

Creates a Material-style select without options.


### `public SwingSelect select(String... options)`

Creates a Material-style select whose option values are also the labels.


### `public SvgIcon icon(MaterialIcon icon)`

Creates an icon from the built-in Material set.


### `public SvgIcon icon(String pathData)`

Creates an icon from SVG path data drawn for a 24x24 viewport.


### `public ThemeSelector themeSelector()`

Creates a drop-down that switches the theme at runtime.


### `public <T> SwingCrud<T> crud()`

Creates an unconfigured CRUD view; configure it, then call `build()`.


### `public SwingSideBar sidebar()`

Creates an empty navigation sidebar.


### `public FileDropZone<JPanel> fileDropZone()`

Creates a drop target for local files.


### `public SwingPagination pagination(int count)`

Creates a page navigation that starts on page `1`.

- `count`: number of pages

### `public <T> SwingDataGrid<T> dataGrid()`

Creates an empty typed data grid; add columns before showing rows.


### `public SwingAlert alert(String message)`

Creates a success alert.


### `public SwingAlert alert(AlertSeverity severity, String message)`

Creates an alert.

- Raises `NullPointerException`: when `severity` is `null`

### `public SwingSkeleton skeleton()`

Creates a placeholder for a line of text.


### `public SwingSkeleton skeleton(SkeletonVariant variant)`

Creates a placeholder with a shape.

- Raises `NullPointerException`: when `variant` is `null`

### `public SwingCircularProgress circularProgress()`

Creates a turning circle for work of unknown length.


### `public SwingLinearProgress linearProgress()`

Creates a moving bar for work of unknown length.


### `public SwingDialog dialog(Component owner)`

Creates a closed dialog.

- `owner`: window, or any component in it, that the dialog covers

### `public SwingStack stack()`

Creates an empty stack that places components below each other.


### `public SwingStack row()`

Creates an empty stack that places components beside each other.


### `public SwingGrid grid()`

Creates an empty grid of 12 columns.


### `public SwingBox box(JComponent content)`

Creates a box around a component.


### `public SwingContainer container(JComponent content)`

Creates a container that centers page content and limits its width.


### `public <T> FormDialog<T> form(Window owner, String title)`

Creates a modal form dialog builder.

- `owner`: window the dialog blocks and centers on
- `title`: dialog title

### `public <T> FileImportExport<T, JPanel> fileImportExport()`

Creates a CSV/XLSX import and export toolbar.


### `public Dashboard<JScrollPane> dashboard()`

Creates an empty dashboard of KPI tiles and charts.


### `public SwingTransition transition(TransitionType type, JComponent target)`

Wraps a component in a hidden transition of the given type.

- `type`: effect to play
- `target`: component to wrap; add the transition's `peer()` to the layout instead
- Raises `NullPointerException`: when an argument is `null`

### `public SwingTransition fade(JComponent target)`

Wraps a component in a `FADE` transition.


### `public SwingTransition grow(JComponent target)`

Wraps a component in a `GROW` transition.


### `public SwingTransition slide(JComponent target)`

Wraps a component in a `SLIDE` transition.


### `public SwingTransition zoom(JComponent target)`

Wraps a component in a `ZOOM` transition.


### `public SwingTransition collapse(JComponent target)`

Wraps a component in a `COLLAPSE` transition.

## Crud.java

### `public interface Crud<T>`

Generic list/create/edit/show view contract.

- `<T>`: item type

### `JComponent peer();`

Returns the Swing component to add to a layout.


### `CrudPage currentPage();`

Returns the visible page.


### `Object currentId();`

Returns the id shown by the `EDIT` or `SHOW` page, or `null` on other pages.


### `String pageTitle();`

Returns the title of the visible page.


### `Crud<T> navigate(CrudPage page);`

Opens a page that needs no id.

- `page`: `LIST` or `CREATE`
- Raises `IllegalArgumentException`: for `EDIT` and `SHOW`

### `Crud<T> navigate(CrudPage page, Object id);`

Opens a page; items are loaded in the background.

- `page`: page to open
- `id`: item id, required for `EDIT` and `SHOW`
- Raises `IllegalArgumentException`: when a required id is `null`

### `Crud<T> refresh();`

Reloads the list, bypassing the cache; any other page returns to the list first.


### `Crud<T> setConfirmHandler(Predicate<String> confirmHandler);`

Replaces the delete confirmation dialog.

- `confirmHandler`: receives the question and returns `true` to delete
- Raises `NullPointerException`: when `null`

### `boolean awaitIdle(long timeoutMillis);`

Blocks until background work finishes; intended for tests, not for the EDT.

- `timeoutMillis`: longest time to wait
- Returns: `false` on timeout or interruption

### `boolean isLoading();`

Returns whether background work is running.

## CrudDataSource.java

### `public interface CrudDataSource<T>`

Persistence operations for one CRUD resource.

Calls are synchronous; the CRUD component runs them off the event dispatch thread.
- `<T>`: item type

### `List<T> list();`

Loads every item; `null` is treated as an empty list.


### `T getOne(Object id);`

Loads one item.

- Returns: the item, or `null` when it does not exist

### `T create(T values);`

Stores a new item.

- `values`: item filled from the create form
- Returns: the stored item

### `T update(Object id, T values);`

Stores changes to an existing item.

- `id`: id of the item to change
- `values`: item filled from the edit form
- Returns: the stored item

### `void delete(Object id);`

Deletes an item after the user has confirmed.

## CrudDataSourceCache.java

### `public interface CrudDataSourceCache`

Optional cache shared between CRUD resources, keyed by resource root path.


### `Optional<Object> get(Object key);`

Returns the cached value; empty when there is none.


### `void put(Object key, Object value);`

Stores or replaces a value.


### `void invalidate(Object key);`

Removes a value so the next read loads it again; missing keys are ignored.

## CrudField.java

### `public final class CrudField<T>`

Describes one editable field of a CRUD form.

- `<T>`: item type

### `public record Editor(JComponent component, Supplier<String> read, Consumer<String> write,`

Swing editor plus string read/write operations.

- `component`: editor component shown in the form
- `read`: reads the current text from the editor
- `write`: writes text into the editor
- `error`: shows a message at the editor, or removes it for `null`; when this is `null` itself, the form
shows the message above its buttons
- Raises `NullPointerException`: when another argument is `null`

### `public Editor(JComponent component, Supplier<String> read, Consumer<String> write)`

Creates an editor that cannot show an error itself.


### `public static <T> CrudField<T> text(String label, Function<T, String> getter, BiConsumer<T, String> setter)`

Creates a text field.

- `label`: field label
- `getter`: reads the value from an item
- `setter`: writes the edited value back to an item
- Raises `IllegalArgumentException`: when the label is blank

### `public static <T> CrudField<T> drop(String label,`

Creates a drop-down field.

- `label`: field label
- `options`: selectable values; `null` means none
- `getter`: reads the value from an item
- `setter`: writes the selected value back, or an empty string when nothing is selected
- Raises `IllegalArgumentException`: when the label is blank

### `public static <T> CrudField<T> toggle(String label, Function<T, Boolean> getter, BiConsumer<T, Boolean> setter)`

Creates a switch, shown as "Yes" or "No" on the show page.

- `label`: field label
- `getter`: reads the value from an item; `null` means off
- `setter`: writes the new value back to an item
- Raises `IllegalArgumentException`: when the label is blank

### `public static <T> CrudField<T> of(String label, Function<UI, Editor> editorFactory,`

Creates a field with any other component, such as a slider or a multi-line text field.

- `label`: field label, used for the show page and for messages; the editor shows its own
- `editorFactory`: creates the editor of the form
- `getter`: reads the value from an item as text
- `setter`: writes the edited text back to an item
- Raises `IllegalArgumentException`: when the label is blank

### `public CrudField<T> validate(Function<String, String> validator)`

Sets the validator, replacing any earlier one including `required()`.

- `validator`: returns an error message, or `null` when the value is valid

### `public CrudField<T> required()`

Rejects blank values; replaces any earlier validator.


### `public String label()`

Returns the field label.


### `public Function<UI, Editor> editorFactory()`

Returns the factory that creates this field's editor.


### `public String valueOf(T item)`

Reads the field from an item; `null` items and values become empty.


### `public void writeTo(T item, String value)`

Writes an edited value to an item.

## CrudPage.java

### `public enum CrudPage`

Views managed by a `Crud` component: `LIST`, `CREATE`, `EDIT` and `SHOW`.

## InMemoryCrudDataSourceCache.java

### `public final class InMemoryCrudDataSourceCache implements CrudDataSourceCache`

Thread-safe in-memory `CrudDataSourceCache`.

## SwingCrud.java

### `public class SwingCrud<T> implements Crud<T>`

MUI/Refine-style CRUD view: list, create, edit and show pages over an injected data source.

Set the options, then call `build()`. Until then `peer()`, `navigate` and `refresh`
throw `IllegalStateException`. Setters return this view for chaining.
- `<T>`: item type

### `public SwingCrud<T> dataSource(CrudDataSource<T> dataSource)`

Sets the persistence operations. Required.


### `public SwingCrud<T> dataSourceCache(CrudDataSourceCache dataSourceCache)`

Sets a cache for the loaded list, keyed by root path; `null` disables caching.


### `public SwingCrud<T> rootPath(String rootPath)`

Sets the resource path, default `/items`; its last segment becomes the title.

- `rootPath`: path starting with `/`

### `public SwingCrud<T> initialPageSize(int initialPageSize)`

Sets the rows per page of the list, default `10`.


### `public SwingCrud<T> defaultValues(Supplier<T> defaultValues)`

Sets the supplier of a new item for the create form. Required.


### `public SwingCrud<T> columns(List<Column<T, ?>> columns)`

Replaces the list columns. At least one is required.


### `public SwingCrud<T> dataGrid(Consumer<DataGrid<T, JPanel>> setup)`

Changes the grid of the list page, for example its export options or density.

- `setup`: called once by `build()`, after the view has set up the grid

### `public SwingCrud<T> fields(List<CrudField<T>> fields)`

Replaces the form fields. At least one is required.


### `public SwingCrud<T> idOf(Function<T, Object> idOf)`

Sets how to read an item's id. Required.


### `public SwingCrud<T> pageTitles(CrudPage page, String title)`

Sets a fixed page title.

- `page`: any page except `LIST`; `build()` rejects `LIST`
- `title`: title text
- Raises `IllegalArgumentException`: when an argument is `null`

### `public SwingCrud<T> pageTitles(CrudPage page, Function<Object, String> title)`

Sets a page title computed from the item id.

- `page`: any page except `LIST`; `build()` rejects `LIST`
- `title`: receives the id, or `null` on the create page
- Raises `NullPointerException`: when an argument is `null`

### `public SwingCrud<T> build()`

Validates the options, builds the view and loads the list; later calls do nothing.

- Raises `IllegalStateException`: when a required option is missing or invalid

## ChartCanvas.java

### `final class ChartCanvas extends JComponent`

Small Java2D chart surface embedded in a dashboard card.

It paints a line or bar chart from an immutable `ChartData` snapshot and intentionally owns
no interaction, animation, or data loading.

## ChartData.java

### `public record ChartData(String title, ChartKind kind, List<String> labels, List<ChartSeries> series)`

One chart card: a title, a rendering style, category labels and numeric series.

The component never queries data; callers map raw query values into this snapshot.
- `title`: card title
- `kind`: rendering style
- `labels`: category labels
- `series`: series with exactly one value per label
- Raises `IllegalArgumentException`: when the title is blank or a series has the wrong length

### `public static ChartData line(String title, List<String> labels, List<Double> values)`

Creates a line chart with one series named `Values`.


### `public static ChartData line(String title, List<String> labels, ChartSeries... series)`

Creates a line chart with any number of series.


### `public static ChartData bar(String title, List<String> labels, List<Double> values)`

Creates a bar chart with one series named `Values`.


### `public static ChartData bar(String title, List<String> labels, ChartSeries... series)`

Creates a bar chart with any number of series.

## ChartKind.java

### `public enum ChartKind`

Chart rendering style supported by the dashboard: `LINE` or `BAR`.

## ChartSeries.java

### `public record ChartSeries(String name, List<Double> values)`

One named series of numeric values, aligned by position with the chart's labels.

- `name`: legend text; blank or `null` becomes `Values`
- `values`: finite numbers
- Raises `IllegalArgumentException`: when a value is NaN or infinite

### `public static ChartSeries of(String name, List<Double> values)`

Creates a series; same as the constructor.

## Dashboard.java

### `public interface Dashboard<P extends JComponent>`

Values-only dashboard of KPI tiles and small charts.

The screen owns querying, aggregation, formatting, and refresh scheduling; the component
renders an immutable `DashboardData` snapshot.
- `<P>`: Swing peer type exposed by `peer()`

### `Dashboard<P> setTitle(String title);`

Sets the heading shown above the cards, default `Dashboard`.

- Raises `IllegalArgumentException`: when the title is blank

### `Dashboard<P> setData(DashboardData data);`

Replaces every card with the supplied immutable snapshot.


### `Dashboard<P> setRefreshHandler(Runnable handler);`

Registers the Refresh action.

The handler runs on the EDT and is expected to load data off the EDT, then call
`setData(DashboardData)`. Pass `null` to remove the button.

### `Dashboard<P> refresh();`

Runs the registered refresh handler, or does nothing when none is set.


### `P peer();`

Returns the Swing component to add to a layout.

## DashboardData.java

### `public final class DashboardData`

Immutable dashboard snapshot: KPI tiles followed by chart cards.

Build it after loading data, then hand it to `Dashboard.setData(DashboardData)` on the EDT.
Values are already aggregated and formatted by the screen.

### `public static DashboardData empty()`

Returns a snapshot without cards.


### `public static DashboardData of(List<Kpi> kpis, List<ChartData> charts)`

Creates a snapshot from existing lists, which are copied.


### `public static Builder builder()`

Starts building a snapshot card by card.


### `public List<Kpi> kpis()`

Returns the KPI tiles in display order.


### `public List<ChartData> charts()`

Returns the chart cards in display order.


### `public boolean isEmpty()`

Returns whether there are no cards at all.


### `public static final class Builder`

Mutable builder used by screens to assemble a values-only snapshot.


### `public Builder kpi(Kpi kpi)`

Adds a KPI tile.


### `public Builder kpi(String label, String value)`

Adds a KPI tile without a caption.


### `public Builder kpi(String label, String value, String caption)`

Adds a KPI tile with supporting text.


### `public Builder chart(ChartData chart)`

Adds a chart card.


### `public Builder lineChart(String title, List<String> labels, List<Double> values)`

Adds a line chart with one series.


### `public Builder lineChart(String title, List<String> labels, ChartSeries... series)`

Adds a line chart with any number of series.


### `public Builder barChart(String title, List<String> labels, List<Double> values)`

Adds a bar chart with one series.


### `public Builder barChart(String title, List<String> labels, ChartSeries... series)`

Adds a bar chart with any number of series.


### `public DashboardData build()`

Returns an immutable snapshot of the cards added so far.

## Kpi.java

### `public record Kpi(String label, String value, String caption)`

One KPI tile; all three parts are display strings, so the screen owns formatting.

- `label`: short label
- `value`: preformatted value
- `caption`: supporting text; `null` becomes empty
- Raises `IllegalArgumentException`: when the label or value is blank

### `public static Kpi of(String label, String value)`

Creates a tile without a caption.


### `public static Kpi of(String label, String value, String caption)`

Creates a tile with a caption.

## SwingDashboard.java

### `public class SwingDashboard implements Dashboard<JScrollPane>`

Default `Dashboard` implementation.

The shell, KPI tiles, and card headers use standard Swing components; only the chart surface
inside each chart card is painted with Java2D.

### `public SwingDashboard()`

Creates an empty dashboard titled `Dashboard`, without a Refresh button.

## Column.java

### `public final class Column<T, V>`

Describes one grid column: title, value type, getter, and optional formatting, comparison, rendering, editing, and preferred width.

- `<T>`: row item type
- `<V>`: cell value type

### `public Column(String title, Class<V> valueType, Function<T, V> getter)`

Creates a column.

- `title`: header text
- `valueType`: cell value type
- `getter`: reads the cell value from a row item
- Raises `IllegalArgumentException`: when an argument is `null`

### `public static <T, V> Column<T, V> of(String title, Class<V> type, Function<T, V> getter)`

Creates a column; same as the constructor, with inferred type arguments.


### `public Column<T, V> formatter(Function<? super V, String> formatter)`

Sets how non-null values are turned into display text; `null` uses `String.valueOf`.


### `public Column<T, V> comparator(Comparator<? super V> comparator)`

Sets the sort order of non-null values; `null` uses their natural order.


### `public Column<T, V> renderer(TableCellRenderer renderer)`

Sets a custom cell renderer; `null` uses the table default.


### `public Column<T, V> editor(TableCellEditor editor)`

Stores a custom cell editor.

> Note: It currently has no effect: `SwingDataGrid` cells are read-only.

### `public Column<T, V> width(int width)`

Sets the preferred width in pixels, default `120`.

- Raises `IllegalArgumentException`: when not positive

### `public Column<T, V> sortable(boolean sortable)`

Sets whether clicking the header sorts by this column, default `true`.


### `public Column<T, V> hideable(boolean hideable)`

Sets whether the user can hide this column, default `true`.


### `public Column<T, V> disableExport(boolean disableExport)`

Sets whether this column is left out of exports, default `false`.


### `public String title()`

Returns the header text.


### `public Class<V> valueType()`

Returns the cell value type.


### `public V valueOf(T item)`

Reads this column's value from a row item.


### `public String format(Object value)`

Formats a cell value for display; `null` becomes empty.

- Raises `ClassCastException`: when the value is not of this column's type

### `public int compare(T first, T second)`

Compares two row items by this column; `null` values sort first.

Values that are not `Comparable` are compared as case-insensitive text.

## DataGrid.java

### `public interface DataGrid<T, P extends JComponent>`

Grid of typed rows modelled on the MUI X `DataGrid`: selection, quick filter, sorting, paging, column visibility and optional CRUD actions.

Setters return this grid for chaining. Row indices refer to `rows()`, not to the visible,
filtered or sorted rows. Handlers accept `null` to clear them.
- `<T>`: row type
- `<P>`: Swing peer type exposed by `peer()`

### `DataGrid<T, P> columns(List<Column<T, ?>> columns);`

Replaces every column and clears sorting and column visibility.


### `DataGrid<T, P> addColumn(Column<T, ?> column);`

Appends a column.


### `<V> DataGrid<T, P> addColumn(String title, Class<V> type, Function<T, V> getter);`

Appends a column with default formatting and sorting.


### `DataGrid<T, P> columnVisibility(int column, boolean visible);`

Shows or hides a column. The quick filter ignores hidden columns.

- `column`: zero-based column, in the order the columns were added
- Raises `IndexOutOfBoundsException`: when the column is invalid

### `DataGrid<T, P> disableColumnSelector(boolean disabled);`

Hides the "Columns" control of the toolbar, default `false`.


### `DataGrid<T, P> rows(List<T> rows);`

Replaces every row and returns to the first page.

Rows that are still present, compared by identity, stay selected.
- `rows`: new rows, copied; `null` clears the grid

### `List<T> rows();`

Returns an unmodifiable copy of every row, ignoring filtering, sorting and paging.


### `DataGrid<T, P> addRow(T row);`

Appends a row.


### `DataGrid<T, P> updateRow(int index, T row);`

Replaces a row; it stays selected if it was.

- Raises `IndexOutOfBoundsException`: when the index is invalid

### `DataGrid<T, P> removeRow(int index);`

Removes a row.

- Raises `IndexOutOfBoundsException`: when the index is invalid

### `T rowAt(int index);`

Returns one row.

- Raises `IndexOutOfBoundsException`: when the index is invalid

### `int rowCount();`

Returns the number of rows, ignoring the quick filter.


### `int filteredRowCount();`

Returns the number of rows that match the quick filter.


### `DataGrid<T, P> rowSelection(SelectionMode mode);`

Sets how rows can be selected, default `SINGLE`, and clears the selection.

- Raises `NullPointerException`: when `mode` is `null`

### `DataGrid<T, P> checkboxSelection(boolean enabled);`

Shows or hides a checkbox column, default hidden, and clears the selection.

Showing it switches to `MULTIPLE`; hiding it switches back to `SINGLE`. The header checkbox
selects every row that matches the quick filter, on all pages.

### `List<T> rowSelectionModel();`

Returns the selected rows of all pages, in the order of `rows()`.


### `DataGrid<T, P> onRowSelectionModelChange(Consumer<List<T>> handler);`

Sets the handler called with every selected row when the selection changes; the list can be empty.


### `DataGrid<T, P> onRowClick(Consumer<T> handler);`

Sets the handler called with the row the user clicks; checkbox clicks are ignored.


### `DataGrid<T, P> onRowDoubleClick(Consumer<T> handler);`

Sets the handler called with the row the user double-clicks; checkbox clicks are ignored.


### `DataGrid<T, P> disableColumnSorting(boolean disabled);`

Turns sorting off for the whole grid, default `false`. Clicking a header sorts ascending, then descending, then not at all.


### `DataGrid<T, P> sortModel(int column, boolean ascending);`

Sorts by one column.

- `column`: zero-based column; `-1` clears sorting
- Raises `IndexOutOfBoundsException`: when the column is invalid

### `DataGrid<T, P> quickFilter(String text);`

Filters rows by case-insensitive text and returns to the first page; `null` shows all.


### `DataGrid<T, P> pageSize(int size);`

Sets the rows per page, default `10`, and returns to the first page.

- Raises `IllegalArgumentException`: when not positive

### `DataGrid<T, P> pageSizeOptions(int... sizes);`

Sets the page sizes the user can choose, default `5, 10, 20`. The current size is always offered.

- Raises `IllegalArgumentException`: when a size is not positive

### `DataGrid<T, P> page(int index);`

Opens a page.

- `index`: zero-based page; values past the end open the last page
- Raises `IllegalArgumentException`: when negative

### `int page();`

Returns the zero-based index of the visible page.


### `int pageCount();`

Returns the number of pages after filtering; `0` when nothing matches.


### `DataGrid<T, P> loading(boolean loading);`

Shows or hides the "Loading..." overlay, default hidden.


### `boolean isLoading();`

Returns whether the loading overlay is shown.


### `DataGrid<T, P> density(DataGridDensity density);`

Sets the row height preset, default `STANDARD`.

- Raises `NullPointerException`: when `density` is `null`

### `DataGrid<T, P> showToolbar(boolean show);`

Shows or hides the toolbar with the quick filter, columns, Export and Add button, default shown.


### `DataGrid<T, P> hideFooter(boolean hide);`

Hides the footer with the selection count and paging, default `false`.


### `DataGrid<T, P> csvOptions(ExportOptions<T> options);`

Sets the options of the CSV export.


### `DataGrid<T, P> excelOptions(ExportOptions<T> options);`

Sets the options of the Excel export.


### `DataGrid<T, P> printOptions(ExportOptions<T> options);`

Sets the options of the print export.


### `DataGrid<T, P> exportFileName(String name);`

Sets the file name and print title for options without a `fileName`.

- `name`: name without extension; `null` suggests `table` and prints no title

### `void exportDataAsCsv();`

Asks where to save and writes a CSV file in the background; the grid shows the result.

Does nothing while another export is being written.
- Raises `IllegalArgumentException`: when the options name an unknown column

### `void exportDataAsExcel();`

Asks where to save and writes an `.xlsx` file in the background; the grid shows the result.

Does nothing while another export is being written.
- Raises `IllegalArgumentException`: when the options name an unknown column

### `void exportDataAsPrint();`

Opens the print dialog and prints the table; returns when it is printed or cancelled.

- Raises `IllegalArgumentException`: when the options name an unknown column

### `DataGrid<T, P> setCrudEnabled(boolean enabled);`

Shows or hides the Add button and the row context menu, default hidden.


### `DataGrid<T, P> setCreateHandler(Supplier<Optional<T>> handler);`

Sets the "Add" action.

- `handler`: returns the new row to append, or empty to change nothing, for example when it is saved asynchronously

### `DataGrid<T, P> setEditHandler(Function<T, Optional<T>> handler);`

Sets the "Edit" action for the selected row.

- `handler`: receives the row and returns its replacement, or empty to change nothing

### `DataGrid<T, P> setShowHandler(Consumer<T> handler);`

Sets the optional read-only "View" action for the selected row.


### `DataGrid<T, P> setDeleteHandler(Consumer<T> handler);`

Sets the handler called after the user confirms deletion, before the row is removed from the grid.

Screens use it to persist the deletion.

### `P peer();`

Returns the Swing component to add to a layout.

## DataGridDensity.java

### `public enum DataGridDensity`

Row height preset for `DataGrid`: `COMPACT` (28 px), `STANDARD` (36 px) or `COMFORTABLE` (48 px).

## ExportOptions.java

### `public final class ExportOptions<T>`

Options of one `DataGrid` export, modelled on the export options of MUI X.

The same class serves CSV, Excel and print; an option that a format does not have is ignored.
Setters return these options for chaining. Set them before passing them to the grid.
- `<T>`: row type

### `public ExportOptions()`

Creates options with the defaults.


### `public ExportOptions<T> fileName(String fileName)`

Sets the suggested file name without extension, or the title of a printout.

The default is `DataGrid.exportFileName`.

### `public ExportOptions<T> allColumns(boolean allColumns)`

Sets whether hidden columns are exported too, default `false`.

Columns with `disableExport` stay out.

### `public ExportOptions<T> fields(String... titles)`

Sets the exact columns and their order, overriding `allColumns` and `disableExport`.

- `titles`: column titles; an unknown one makes the export fail

### `public ExportOptions<T> rowsToExport(ExportRows rows)`

Sets which rows are exported, default `SELECTED_OR_FILTERED`.


### `public ExportOptions<T> rowsToExport(Supplier<List<T>> rows)`

Exports the rows of a supplier instead of those of the grid.

- `rows`: called on the event dispatch thread when the export menu opens and when the export starts

### `public ExportOptions<T> includeHeaders(boolean includeHeaders)`

Sets whether a CSV or Excel file starts with the column titles, default `true`.


### `public ExportOptions<T> delimiter(char delimiter)`

CSV: sets the character between values, default a comma.

- Raises `IllegalArgumentException`: for a quote or a line break

### `public ExportOptions<T> utf8WithBom(boolean utf8WithBom)`

CSV: sets whether the file starts with a byte order mark, default `false`.

Excel needs it to show Vietnamese text correctly.

### `public ExportOptions<T> escapeFormulas(boolean escapeFormulas)`

CSV: sets whether text that a spreadsheet would run as a formula gets a leading apostrophe, default `true`.

Turn it off only when users cannot enter the exported text.

### `public ExportOptions<T> hideFooter(boolean hideFooter)`

Print: sets whether the page number is left out, default `false`.


### `public ExportOptions<T> disableToolbarButton(boolean disableToolbarButton)`

Sets whether this export is left out of the toolbar menu, default `false`.

It can still be started from code.

## ExportRows.java

### `public enum ExportRows`

Rows that a `DataGrid` exports: `SELECTED_OR_FILTERED` (the selected rows, or the filtered rows of every page when nothing is selected), `CURRENT_PAGE`, `FILTERED` or `ALL`.

They are always exported in the sorted order.

## GridExport.java

## SelectionMode.java

### `public enum SelectionMode`

Row selection policy for `DataGrid`: `SINGLE`, `MULTIPLE` or `NONE`.

## SwingDataGrid.java

### `public class SwingDataGrid<T> implements DataGrid<T, JPanel>`

Default `DataGrid` implementation backed by a `JTable`, with controls from this component library.

It owns selection, filtering, sorting, paging and the optional CRUD UI; persistence is injected
through handlers.
- `<T>`: row type

### `public SwingDataGrid()`

Creates an empty grid without columns.


### `public int sortColumn()`

Returns the index of the sorted column, or `-1` when unsorted.


### `public boolean sortAscending()`

Returns whether the sort order is ascending.


### `public JTable tableComponent()`

Returns the underlying Swing table, exposed for custom cell actions.

> Note: View and model column indices differ when a column is hidden or moved, or checkboxes are shown.

## FileDropZone.java

### `public interface FileDropZone<P extends JComponent>`

Visible target that receives local files dropped from the desktop.

The component only validates and reports paths. It never opens, copies, moves, or uploads
the dropped files; that remains the screen's job.
- `<P>`: Swing peer type exposed by `peer()`

### `FileDropZone<P> onFilesDropped(Consumer<List<Path>> handler);`

Registers the handler called with an immutable list of normalized absolute paths.

A drop is all-or-nothing: every entry must be an existing regular file.

### `FileDropZone<P> onDropRejected(Consumer<String> handler);`

Registers the handler called with a short, user-displayable reason when a drop is unsupported or invalid.


### `FileDropZone<P> setPrompt(String prompt);`

Changes the visible instruction; it does not change which files are accepted.


### `FileDropZone<P> setEnabled(boolean enabled);`

Enables or disables the target.

A disabled target accepts no drops.

### `FileDropZone<P> clearPreview();`

Removes the current image preview and cancels any preview that is still loading.

It does not change or forget reported dropped files.

### `P peer();`

Returns the Swing component to add to a layout.

## SwingFileDropZone.java

### `public class SwingFileDropZone implements FileDropZone<JPanel>`

Default `FileDropZone` implementation: a panel with a prompt label, an image-preview area, and a file-list-only `TransferHandler`.


### `public SwingFileDropZone()`

Creates an enabled drop zone with a default prompt.


### `public SwingFileDropZone onPreviewChanged(Runnable handler)`

Registers a callback invoked on the EDT after the drawn preview changes, including when it becomes empty.

Screens can use it to reposition their own overlays using `previewBounds()`.

### `public Rectangle previewBounds()`

Returns the bounds of the drawn preview in `peer()` coordinates, or an empty rectangle when no image is shown.

Screens can use this to place their own controls, such as a clear button, over the image.
Call it on the EDT.

## Alert.java

### `public interface Alert<T extends JComponent>`

Shows a message inside a page without interrupting the user, modelled on the MUI `Alert`.

It fills the available width and wraps long text. Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Alert<T> message(String message);`

Sets the message; `null` becomes empty.


### `String message();`

Returns the message, never `null`.


### `Alert<T> title(String title);`

Sets the bold line above the message; `null` or empty removes it.


### `String title();`

Returns the title, never `null`.


### `Alert<T> severity(AlertSeverity severity);`

Sets the meaning, which sets the icon and color, default `SUCCESS`.

- Raises `NullPointerException`: when `severity` is `null`

### `AlertSeverity severity();`

Returns the meaning.


### `Alert<T> color(AlertSeverity color);`

Uses the color of another severity without changing the icon; `null` follows the severity.


### `Alert<T> variant(AlertVariant variant);`

Sets the style, default `STANDARD`.

- Raises `NullPointerException`: when `variant` is `null`

### `AlertVariant variant();`

Returns the style.


### `Alert<T> icon(Icon icon);`

Replaces the icon; `null` uses the icon of the severity.


### `Alert<T> showIcon(boolean show);`

Shows or hides the icon, default shown.


### `Alert<T> action(JComponent action);`

Shows a component, usually a button, at the right side instead of the close button; `null` removes it.


### `Alert<T> onClose(Runnable handler);`

Shows a close button that calls `handler`; `null` removes it.

> Note: The alert stays until the handler hides it.

### `Alert<T> closeText(String text);`

Sets the tooltip and accessible name of the close button, default "Close".


### `T peer();`

Returns the Swing component to add to a layout.

## AlertSeverity.java

### `public enum AlertSeverity`

Meaning of an `Alert`, which sets its icon and color: `SUCCESS`, `INFO`, `WARNING` or `ERROR`.

## AlertVariant.java

### `public enum AlertVariant`

Style of an `Alert`: `STANDARD` has a tinted background, `OUTLINED` a border, `FILLED` a solid background.

## SwingAlert.java

### `public class SwingAlert implements Alert<JComponent>`

Default `Alert` implementation: a custom-painted panel.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingAlert(String message)`

Creates a success alert.

- `message`: text to show; `null` becomes empty

## Dialog.java

### `public interface Dialog`

Panel above the application window that asks for a decision or a short task, modelled on the MUI `Dialog`.

`open()` does not wait for the answer; handle it in the actions. Setters return this component for chaining.

### `Dialog title(String title);`

Sets the title; `null` or empty removes it.


### `String title();`

Returns the title, never `null`.


### `Dialog text(String text);`

Sets the text above the content; `null` or empty removes it.


### `String text();`

Returns the text, never `null`.


### `Dialog content(JComponent content);`

Sets the component below the text; `null` removes it.


### `Dialog actions(Button<?>... actions);`

Sets the buttons at the bottom right, replacing earlier ones.

> Note: They do not close the dialog by themselves; call `close()` in their handler.

### `Dialog dividers(boolean dividers);`

Draws lines above and below the content, default hidden.


### `Dialog maxWidth(DialogWidth width);`

Sets the largest width, default `SM`. The dialog is narrower when its content is.

- Raises `NullPointerException`: when `width` is `null`

### `Dialog fullWidth(boolean fullWidth);`

Always uses the largest width, default `false`.


### `Dialog fullScreen(boolean fullScreen);`

Fills the whole window, default `false`.


### `Dialog modal(boolean modal);`

Blocks and dims the window behind the dialog, default `true`.


### `Dialog alert(boolean alert);`

Marks the dialog as an urgent message for assistive technology, default `false`.


### `Dialog dismissible(boolean dismissible);`

Lets the user close the dialog with Escape or a click outside it, default `true`.


### `Dialog initialFocus(JComponent component);`

Sets the component that gets the focus when the dialog opens; `null` uses the first focusable one.


### `Dialog onClose(Consumer<DialogCloseReason> handler);`

Sets the handler called after the user dismissed the dialog; `null` clears it.

It is not called by `close()`.

### `Dialog open();`

Shows the dialog and returns at once; does nothing when it is already open.

- Raises `IllegalStateException`: when the owner is not in a window

### `void close();`

Closes the dialog; does nothing when it is already closed.


### `boolean isOpen();`

Returns whether the dialog is open.

## DialogCloseReason.java

### `public enum DialogCloseReason`

How the user dismissed a `Dialog`: with a click outside it or with Escape.

## DialogWidth.java

### `public enum DialogWidth`

Largest width of a `Dialog`: `XS` 444, `SM` 600, `MD` 900, `LG` 1200, `XL` 1536 pixels, or `NONE`.

## SwingDialog.java

### `public class SwingDialog implements Dialog`

Default `Dialog` implementation: an overlay on the layered pane of the owner's window.

It blocks the mouse, focus and shortcuts of that window only; other windows stay usable.

### `public SwingDialog(Component owner)`

Creates a closed, modal dialog.

- `owner`: window, or any component in it, that the dialog covers

### `public static SwingDialog confirm(Component owner, String title, String text, String action, Runnable onConfirm)`

Opens a dialog that asks before something is lost, with "Cancel" focused.

It does not wait for the answer.
- `owner`: window, or any component in it, that the dialog covers
- `title`: question, such as "Delete this item?"
- `text`: consequence, or `null`
- `action`: text of the red button, such as "Delete"
- `onConfirm`: called after that button closed the dialog
- Raises `IllegalStateException`: when the owner is not in a window

## CircularProgress.java

### `public interface CircularProgress extends Progress<CircularProgress>`

Shows work in progress as a circle, modelled on the MUI `CircularProgress`.

Setters return this component for chaining.

### `CircularProgress variant(CircularProgressVariant variant);`

Sets the kind, default `INDETERMINATE`.

- Raises `NullPointerException`: when `variant` is `null`

### `CircularProgressVariant variant();`

Returns the kind.


### `CircularProgress size(int size);`

Sets the diameter in pixels, default `40`.

- Raises `IllegalArgumentException`: when not positive

### `CircularProgress thickness(double thickness);`

Sets the width of the line in pixels, default `3.6`.

- Raises `IllegalArgumentException`: when not positive

### `CircularProgress showTrack(boolean show);`

Shows the full circle behind the progress, default hidden.

## CircularProgressVariant.java

### `public enum CircularProgressVariant`

Kind of a `CircularProgress`: `INDETERMINATE` turns, `DETERMINATE` shows the value.

## LinearProgress.java

### `public interface LinearProgress extends Progress<LinearProgress>`

Shows work in progress as a bar that fills the available width, modelled on the MUI `LinearProgress`.

Setters return this component for chaining.

### `LinearProgress variant(LinearProgressVariant variant);`

Sets the kind, default `INDETERMINATE`.

- Raises `NullPointerException`: when `variant` is `null`

### `LinearProgressVariant variant();`

Returns the kind.


### `LinearProgress valueBuffer(double value);`

Sets the second value of the `BUFFER` variant, for example the part already downloaded.

It is moved to the nearest bound when outside.
- Raises `IllegalArgumentException`: when the value is not finite

### `double valueBuffer();`

Returns the second value.

## LinearProgressVariant.java

### `public enum LinearProgressVariant`

Kind of a `LinearProgress`: `INDETERMINATE` moves, `DETERMINATE` shows the value, `BUFFER` also shows a second value, `QUERY` moves in the opposite direction.

## Progress.java

### `public interface Progress<S extends Progress<S>>`

Options shared by `CircularProgress` and `LinearProgress`.

- `<S>`: type returned by the setters for chaining

### `S value(double value);`

Sets the value, moved to the nearest bound when outside; default is the minimum.

It is shown once the variant is one with a value.
- Raises `IllegalArgumentException`: when the value is not finite

### `double value();`

Returns the value.


### `S bounds(double min, double max);`

Sets the lowest and highest value, default `0` and `100`, and moves the value inside.

- Raises `IllegalArgumentException`: when a bound is not finite or `min` is not below `max`

### `double min();`

Returns the lowest value.


### `double max();`

Returns the highest value.


### `S color(ProgressColor color);`

Sets the color, default `PRIMARY`.

- Raises `NullPointerException`: when `color` is `null`

### `S showLabel(boolean show);`

Shows the value as text, default hidden; an unknown duration has no text.


### `S labelFormat(DoubleFunction<String> format);`

Sets the text for a value; `null` shows a whole percentage.


### `S accessibleName(String name);`

Sets the name read by assistive technology; `null` or blank uses "Progress".


### `JComponent peer();`

Returns the Swing component to add to a layout.

## ProgressColor.java

### `public enum ProgressColor`

Color of a progress indicator: `PRIMARY`, `SECONDARY`, `ERROR`, `INFO`, `SUCCESS` or `WARNING`.

## SwingCircularProgress.java

### `public class SwingCircularProgress extends SwingProgress<CircularProgress> implements CircularProgress`

Default `CircularProgress` implementation.


### `public SwingCircularProgress()`

Creates a turning circle.

## SwingLinearProgress.java

### `public class SwingLinearProgress extends SwingProgress<LinearProgress> implements LinearProgress`

Default `LinearProgress` implementation.


### `public SwingLinearProgress()`

Creates a moving bar.

## SwingProgress.java

### `abstract class SwingProgress<S extends Progress<S>> implements Progress<S>`

Shared value, animation and accessibility code of the Swing progress indicators.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

## Skeleton.java

### `public interface Skeleton<T extends JComponent>`

Placeholder with the shape of content that is still loading, modelled on the MUI `Skeleton`.

Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Skeleton<T> variant(SkeletonVariant variant);`

Sets the shape, default `TEXT`.

- Raises `NullPointerException`: when `variant` is `null`

### `SkeletonVariant variant();`

Returns the shape.


### `Skeleton<T> animation(SkeletonAnimation animation);`

Sets the animation, default `PULSE`.

- Raises `NullPointerException`: when `animation` is `null`

### `SkeletonAnimation animation();`

Returns the animation.


### `Skeleton<T> width(int width);`

Sets a fixed width; without one the skeleton fills the available width.

- Raises `IllegalArgumentException`: when negative

### `Skeleton<T> height(int height);`

Sets a fixed height; without one it is the height of a line of text.

- Raises `IllegalArgumentException`: when negative

### `Skeleton<T> sizeOf(JComponent component);`

Uses the preferred size of a component, which is neither shown nor moved.

`width` and `height` take precedence; `null` stops following the component.

### `Skeleton<T> font(Font font);`

Sets the font whose line height is used, default the standard font.

- Raises `NullPointerException`: when `font` is `null`

### `T peer();`

Returns the Swing component to add to a layout.

## SkeletonAnimation.java

### `public enum SkeletonAnimation`

Animation of a `Skeleton`: `PULSE` fades, `WAVE` moves a highlight across it, `NONE` is still.

## SkeletonVariant.java

### `public enum SkeletonVariant`

Shape of a `Skeleton`: a line of `TEXT`, `CIRCULAR`, `RECTANGULAR` or `ROUNDED`.

## SwingSkeleton.java

### `public class SwingSkeleton implements Skeleton<JComponent>`

Default `Skeleton` implementation: a custom-painted component.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingSkeleton()`

Creates a pulsing line of text.


### `public SwingSkeleton(SkeletonVariant variant)`

Creates a pulsing skeleton.

- Raises `NullPointerException`: when `variant` is `null`

## WrappedText.java

### `public final class WrappedText extends JComponent`

Plain text that wraps to its width; used by the feedback components.

A `JTextArea` cannot be measured at another width without starting a new layout.

### `public WrappedText(Font font, Supplier<Color> color)`

Creates an empty text.

- `color`: read every time the text is painted, so it follows the theme

### `public void text(String text)`

Sets the text; `\n` starts a new line and `null` becomes empty.


### `public String text()`

Returns the text, never `null`.


### `public int heightFor(int width)`

Returns the height that shows every line at a width; an empty text needs none.


### `public int naturalWidth()`

Returns the width of the longest line without wrapping, at most 600 pixels.

## FormDialog.java

### `public final class FormDialog<T>`

Small modal form builder.

Field rows are added with a label and a component (usually a `TextField` or `Select`); the
dialog handles layout, validation messages, and OK/Cancel.
- `<T>`: value produced when the user confirms

### `public static <T> FormDialog<T> create(Window owner, String title)`

Creates an empty form dialog.

- `owner`: window the dialog blocks and centers on
- `title`: dialog title

### `public FormDialog<T> addText(TextField<? extends JComponent> input)`

Adds a full-width `TextField`, which already carries its own label.


### `public FormDialog<T> addDrop(String label, Select<? extends JComponent> input)`

Adds a labelled drop-down row.


### `public FormDialog<T> addField(String label, JComponent input)`

Adds a labelled row with any component.


### `public FormDialog<T> validate(Supplier<String> validator)`

Sets the check that runs when the user presses OK.

- `validator`: returns an error message, or `null`/blank when the form is valid

### `public FormDialog<T> result(Supplier<Optional<T>> resultSupplier)`

Builds the result when the user confirms; empty keeps the dialog open.


### `public Optional<T> show()`

Shows the dialog and blocks until it closes.

- Returns: the confirmed value, or empty when the user cancelled

## IconColor.java

### `public enum IconColor`

Palette role of an icon, mirroring MUI's `color` prop.

- `INHERIT`: foreground color of the component that paints the icon.
- `PRIMARY`: theme accent.
- `SECONDARY`: muted text.
- `ACTION`: normal text.
- `ERROR`: theme danger.
- `DISABLED`: border color.

## IconSize.java

### `public enum IconSize`

Standard icon sizes, mirroring MUI's `fontSize` prop: `SMALL` (20 px), `MEDIUM` (24 px) and `LARGE` (35 px).


### `public int pixels()`

Returns the icon width and height in pixels.

## MaterialIcon.java

### `public enum MaterialIcon`

Curated set of filled Material SVG icons (24x24 paths from `@mui/icons-material`).

Call `create()` for a fresh icon or pass the same path to `new SvgIcon(path)`.

### `public String path()`

Returns the SVG path data.


### `public SvgIcon create()`

Creates a new icon component from this path.

## SvgIcon.java

### `public class SvgIcon extends JComponent implements javax.swing.Icon`

Material-style scalable icon.

Implements `javax.swing.Icon` so it can be passed to Button/Checkbox/SideBar and also
extends `JComponent` so it can be added directly to layouts. The path is authored for a
24x24 viewport and painted from the active `Theme` at paint time.

### `public static final int VIEWPORT = 24;`

Width and height of the coordinate system that path data is drawn for.


### `public SvgIcon()`

Creates an empty icon; set its shape with `path`.


### `public SvgIcon(String pathData)`

Creates an icon from SVG path data.


### `public SvgIcon(MaterialIcon icon)`

Creates an icon from the built-in Material set.

- Raises `NullPointerException`: when `icon` is `null`

### `public final SvgIcon path(String pathData)`

Replaces the shape; `null` clears it.

- `pathData`: content of an SVG `d` attribute for a 24x24 viewport

### `public String pathData()`

Returns the SVG path data.


### `public SvgIcon color(IconColor color)`

Sets the palette role, default `INHERIT`.

- Raises `NullPointerException`: when `color` is `null`

### `public IconColor color()`

Returns the palette role.


### `public SvgIcon htmlColor(Color htmlColor)`

Sets an explicit color that wins over `color()`; `null` returns to the palette role.


### `public Color htmlColor()`

Returns the explicit color, or `null` when the palette role is used.


### `public SvgIcon fontSize(IconSize size)`

Sets a standard icon size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `public SvgIcon fontSize(int pixels)`

Sets the icon width and height in pixels.

- Raises `IllegalArgumentException`: when not positive

### `public int fontSize()`

Returns the icon width and height in pixels.


### `public SvgIcon titleAccess(String title)`

Marks a semantic icon; also used as tooltip and accessible name.


### `public String titleAccess()`

Returns the accessible title; empty for a decorative icon.


### `public SvgIcon peer()`

Returns this icon, which is itself a Swing component.

## SvgPath.java

### `final class SvgPath`

Minimal SVG path-data parser for the 24x24 Material icon viewport.

Supports M/L/H/V/C/S/Q/T/A/Z in absolute and relative form, including implicit repeated
arguments.

## CodecSupport.java

### `final class CodecSupport`

Shared validation and limit checks for both codecs.

## CsvTabularCodec.java

### `final class CsvTabularCodec implements TabularCodec`

UTF-8 CSV codec using Apache Commons CSV.

The library owns quoting and embedded-newline handling; this class only maps records to
strings and source row numbers.

## FileImportExport.java

### `public interface FileImportExport<T, P extends JComponent>`

Import/export actions for a typed table.

The screen supplies the export schema, a stable item snapshot supplier, an import row
mapper, and the confirmed-row handler. The component owns file selection, CSV/XLSX handling,
preview, validation display, and background I/O.
- `<T>`: row item type
- `<P>`: Swing peer type exposed by `peer()`

### `FileImportExport<T, P> setColumns(List<TabularColumn<T>> columns);`

Defines the ordered export columns and the required import headers.


### `FileImportExport<T, P> setItems(Supplier<List<T>> items);`

Supplies the full item set for export.

The supplier is called on the EDT and its result is snapshotted before the background export
starts.

### `FileImportExport<T, P> setRowMapper(TabularRowMapper<T> mapper);`

Maps each imported file row to an item or a validation error.


### `FileImportExport<T, P> setImportHandler(Consumer<List<T>> handler);`

Receives the confirmed valid rows exactly once per confirmed import.

The handler decides whether to append, replace, or persist them.

### `FileImportExport<T, P> setEnabled(boolean enabled);`

Enables or disables both actions.

A busy component stays disabled.

### `P peer();`

Toolbar with Import, Export, and status text.

## SwingFileImportExport.java

### `public class SwingFileImportExport<T> implements FileImportExport<T, JPanel>`

Default `FileImportExport` implementation: a toolbar that exports the configured columns to CSV/XLSX and imports files through a preview-and-confirm workflow.

Parsing, mapping, and writing run in a `SwingWorker`.
- `<T>`: row item type

### `public SwingFileImportExport()`

Creates the toolbar; set the columns and handlers to enable its actions.

## TabularCodec.java

### `interface TabularCodec`

Package-private format codec.

Implementations hide the CSV and POI libraries from the public component API and return raw
strings plus structural errors.

## TabularColumn.java

### `public final class TabularColumn<T>`

One export/import column: a stable header plus a value extractor and optional formatter.

Import interpretation remains the row mapper's responsibility.
- `<T>`: row item type

### `public static <T> TabularColumn<T> of(String header, Function<T, ?> getter)`

Creates a column whose values use the default stable formatter.

- Raises `IllegalArgumentException`: when the header is blank

### `public TabularColumn<T> formatter(Function<Object, String> formatter)`

Overrides how exported values are rendered.

The formatter may return `null`, which becomes an empty cell.

### `public String header()`

Returns the trimmed column header.


### `public String valueOf(T item)`

Formats one item's value for export.

Never returns `null`.

## TabularException.java

### `public class TabularException extends IOException`

User-facing failure while reading, validating, or writing a tabular file.

Messages are safe to display; they never include dropped file contents.

### `public TabularException(String message)`

Creates an exception with a user-displayable message.


### `public TabularException(String message, Throwable cause)`

Creates an exception with a user-displayable message and its cause.

## TabularFormat.java

### `public enum TabularFormat`

File formats supported by the import/export component.

The format is chosen from the file extension; unknown extensions are rejected instead of
guessed.

### `public String extension()`

Lower-case extension including the leading dot, for example `".csv"`.


### `public static TabularFormat fromPath(Path path) throws TabularException`

Resolves the format from the file name.

- Raises `TabularException`: when the extension is not `.csv` or `.xlsx`

## TabularImportResult.java

### `public final class TabularImportResult<T>`

Parsed and mapped import data: valid items plus every structural or mapper error.

The UI can preview valid rows and show errors before confirmation.
- `<T>`: row item type

### `public List<T> validRows()`

Returns the mapped items in source order.


### `public List<TabularRowError> errors()`

Returns every structural and mapping error.


### `public int totalRows()`

Number of data records examined, excluding blank rows.


### `public int validCount()`

Returns the number of valid rows.


### `public int invalidCount()`

Returns the number of errors.


### `public boolean hasErrors()`

Returns whether any row was rejected.


### `public boolean hasValidRows()`

Returns whether there is anything to import.

## TabularLimits.java

### `final class TabularLimits`

Bounds applied before trusting an imported file.

## TabularRow.java

### `public final class TabularRow`

One data row presented to a `TabularRowMapper`, keyed by header name.

Values are never `null`: empty cells are empty strings, and a missing column makes
`value(String)` return an empty `Optional`.

### `public static TabularRow of(int rowNumber, Map<String, String> values)`

Creates a row for programmatic use in a mapper unit test.

Row numbers are 1-based and include the header as row 1. Null values become empty strings.

### `public int rowNumber()`

1-based source row number; the header is row 1.


### `public Optional<String> value(String header)`

Returns the cell text; an empty `Optional` when the column does not exist.


### `public String valueOrDefault(String header, String fallback)`

Returns the cell text, or the fallback when the column does not exist.

An existing but empty cell returns an empty string, not the fallback.

### `public boolean hasColumn(String header)`

Returns whether the row has this column.


### `public Map<String, String> values()`

Immutable header-to-value map in source order.


### `public Set<String> headers()`

Returns the headers in source order.

## TabularRowError.java

### `public record TabularRowError(int rowNumber, String column, String message)`

One import validation or structural error, tied to a source row.

- `rowNumber`: 1-based source row; the header is row 1
- `column`: column header; blank becomes `null` when the error concerns the whole row
- `message`: user-displayable text
- Raises `IllegalArgumentException`: when the row number is not positive or the message is blank

### `public String display()`

Short, user-displayable text, for example `Row 3, column 'Year': ...`.

## TabularRowMapper.java

### `@FunctionalInterface public interface TabularRowMapper<T>`

Maps one header/value row into an application item or a validation error.

Implementations must not persist anything and must not rely on column order.
- `<T>`: row item type

### `TabularRowResult<T> map(TabularRow row);`

Maps one row.

- Returns: `TabularRowResult.valid` with the item, or `TabularRowResult.invalid` with a message

## TabularRowResult.java

### `public final class TabularRowResult<T>`

Result of mapping one `TabularRow`: either a valid item or a user-displayable validation message, optionally tied to a column.

- `<T>`: row item type

### `public static <T> TabularRowResult<T> valid(T item)`

Creates a successful result.

- Raises `NullPointerException`: when `item` is `null`

### `public static <T> TabularRowResult<T> invalid(String message)`

Creates an error for the whole row.

- Raises `IllegalArgumentException`: when the message is blank

### `public static <T> TabularRowResult<T> invalid(String column, String message)`

Creates an error for one column.

- `column`: column header; blank means the whole row
- `message`: user-displayable text
- Raises `IllegalArgumentException`: when the message is blank

### `public boolean isValid()`

Returns whether the row was mapped to an item.


### `public Optional<T> item()`

Returns the mapped item; empty for an error.


### `public Optional<String> column()`

Returns the header of the invalid column, if known.


### `public Optional<String> message()`

Returns the validation message; empty for a valid row.

## TabularWriter.java

### `public final class TabularWriter`

Writes a table of cells to a `.csv` or `.xlsx` file.

A failure leaves an existing file unchanged. Call `write` off the event dispatch thread.

### `public TabularWriter()`

Creates a writer with a comma as the CSV delimiter and no byte order mark.


### `public TabularWriter delimiter(char delimiter)`

Sets the character between CSV values; it has no effect on `.xlsx` files.


### `public TabularWriter utf8WithBom(boolean utf8WithBom)`

Sets whether a CSV file starts with a byte order mark, by which Excel recognizes UTF-8.


### `public void write(Path path, List<String> headers, List<? extends List<?>> rows) throws IOException`

Writes the file, replacing an existing one.

- `path`: target whose extension selects the format
- `headers`: column titles, or an empty list for a file without them
- `rows`: cells of each row. A `Number` becomes a numeric cell in `.xlsx` unless Excel would
round it; everything else is written as text, and `null` as an empty cell
- Raises `TabularException`: when the extension is unknown or the content does not fit the format
- Raises `IOException`: when the file cannot be written, for example because Excel has it open

## XlsxTabularCodec.java

### `final class XlsxTabularCodec implements TabularCodec`

First-worksheet `.xlsx` codec.

Strings, booleans, plain numbers, and dates are supported. Dates are reported as ISO
`yyyy-MM-dd` when the time is midnight, otherwise as ISO local date-time; numbers use plain
decimal form. Formula and error cells are reported as row/column errors, never evaluated.

## Align.java

### `public enum Align`

Position of a component in the space across its row or column.

`STRETCH` fills that space, but never makes a component larger than its maximum size.

## Box.java

### `public interface Box<T extends JComponent>`

Surrounds one component with padding, a background and a border, modelled on the MUI `Box`.

It is transparent by default and as large as its content allows. Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Box<T> content(JComponent content);`

Replaces the component inside; `null` removes it.


### `JComponent content();`

Returns the component inside, or `null`.


### `Box<T> padding(int pixels);`

Sets the space around the content in pixels, default 0.

- Raises `IllegalArgumentException`: when `pixels` is negative

### `Box<T> padding(int vertical, int horizontal);`

Sets the space above and below, and the space left and right of the content in pixels.

- Raises `IllegalArgumentException`: when a value is negative

### `Box<T> color(BoxColor color);`

Sets the background, default `TRANSPARENT`.

- Raises `NullPointerException`: when `color` is `null`

### `BoxColor color();`

Returns the background.


### `Box<T> border(boolean border);`

Shows a thin border outside the padding, default `false`.


### `boolean border();`

Returns whether the border is shown.


### `Box<T> rounded(int radius);`

Sets the corner radius in pixels, default 0.

> Note: The content is not clipped, so keep some padding when it paints its own background.
- Raises `IllegalArgumentException`: when `radius` is negative

### `int rounded();`

Returns the corner radius in pixels.


### `T peer();`

Returns the Swing component to add to a layout.

## BoxColor.java

### `public enum BoxColor`

Background of a `Box`, taken from the active theme.

## Breakpoint.java

### `public enum Breakpoint`

Grid width from which a size applies: `XS` 0, `SM` 600, `MD` 900, `LG` 1200, `XL` 1536 pixels.

## Container.java

### `public interface Container<T extends JComponent>`

Centers the content of a page and limits its width, modelled on the MUI `Container`.

Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Container<T> content(JComponent content);`

Replaces the component inside; `null` removes it.


### `JComponent content();`

Returns the component inside, or `null`.


### `Container<T> maxWidth(ContainerWidth width);`

Sets the largest width, side padding included, default `LG`.

- Raises `NullPointerException`: when `width` is `null`

### `ContainerWidth maxWidth();`

Returns the largest width.


### `Container<T> gutters(boolean gutters);`

Keeps 24 pixels free at each side, or 16 when narrower than 600 pixels; default `true`.


### `boolean gutters();`

Returns whether the sides are kept free.


### `T peer();`

Returns the Swing component to add to a layout.

## ContainerWidth.java

### `public enum ContainerWidth`

Largest width of a `Container`: `XS` 444, `SM` 600, `MD` 900, `LG` 1200, `XL` 1536 pixels, or `NONE`.

## Grid.java

### `public interface Grid<T extends JComponent>`

Places components in columns that line up across rows, modelled on the MUI `Grid`.

An item that does not fit in the current row starts the next one. Items are always as wide as their columns,
even beyond their maximum size. Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Grid<T> add(JComponent child);`

Adds a component that shares the free columns of its row.

- Raises `NullPointerException`: when `child` is `null`

### `Grid<T> add(JComponent child, int span);`

Adds a component that spans a number of columns; more than the grid has means a full row.

- Raises `IllegalArgumentException`: when `span` is below 1
- Raises `NullPointerException`: when `child` is `null`

### `Grid<T> add(JComponent child, GridSize size);`

Adds a component with a size that can change with the width of the grid.

- Raises `NullPointerException`: when an argument is `null`

### `Grid<T> columns(int columns);`

Sets the number of columns, default 12.

- Raises `IllegalArgumentException`: when `columns` is below 1

### `int columns();`

Returns the number of columns.


### `Grid<T> gap(int pixels);`

Sets the space between rows and between columns in pixels, default 0.

- Raises `IllegalArgumentException`: when `pixels` is negative

### `Grid<T> gap(int rows, int columns);`

Sets the space between rows and the space between columns in pixels.

- Raises `IllegalArgumentException`: when a value is negative

### `int rowGap();`

Returns the space between rows in pixels.


### `int columnGap();`

Returns the space between columns in pixels.


### `Grid<T> align(Align align);`

Sets the vertical position of items in their row, default `STRETCH`.

- Raises `NullPointerException`: when `align` is `null`

### `Align align();`

Returns the vertical position of items in their row.


### `T peer();`

Returns the Swing component to add to a layout. Remove items from it as from any panel.

## GridSize.java

### `public final class GridSize`

Width of an item in a `Grid`, which can change with the width of the grid.

Instances do not change; `from` returns a new one.

### `public static GridSize of(int span)`

Spans a number of columns; more than the grid has means a full row.

- Raises `IllegalArgumentException`: when `span` is below 1

### `public static GridSize grow()`

Shares the free columns of the row equally with the other growing items.


### `public static GridSize auto()`

Keeps the natural width of the component.


### `public GridSize from(Breakpoint breakpoint, int span)`

Returns this size with another span from a grid width upwards.

- Raises `IllegalArgumentException`: when `span` is below 1
- Raises `NullPointerException`: when `breakpoint` is `null`

### `public GridSize from(Breakpoint breakpoint, GridSize size)`

Returns this size with another one from a grid width upwards, such as `GridSize.auto()`.

- Raises `NullPointerException`: when an argument is `null`

## Justify.java

### `public enum Justify`

Where a `Stack` puts its children when space remains.

## LayoutPanel.java

## SingleChildPanel.java

## Stack.java

### `public interface Stack<T extends JComponent>`

Places components below or beside each other with even gaps, modelled on the MUI `Stack`.

Children keep their natural size along the stack and are stretched across it, up to their maximum size.
Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Stack<T> add(JComponent... children);`

Adds components at the end.

- Raises `NullPointerException`: when a child is `null`

### `Stack<T> grow(JComponent child);`

Adds a component that takes the remaining space, shared equally with other such components.

It may become larger than its maximum size.
- Raises `NullPointerException`: when `child` is `null`

### `Stack<T> gap(int pixels);`

Sets the space between visible children in pixels, default 0.

- Raises `IllegalArgumentException`: when `pixels` is negative

### `int gap();`

Returns the space between children in pixels.


### `Stack<T> align(Align align);`

Sets the position across the stack, default `STRETCH`.

- Raises `NullPointerException`: when `align` is `null`

### `Align align();`

Returns the position across the stack.


### `Stack<T> justify(Justify justify);`

Sets where the children go when space remains and none of them grows, default `START`.

- Raises `NullPointerException`: when `justify` is `null`

### `Justify justify();`

Returns where the children go when space remains.


### `Stack<T> dividers(boolean dividers);`

Shows a thin line in the middle between visible children, default `false`.


### `boolean dividers();`

Returns whether lines are shown between children.


### `T peer();`

Returns the Swing component to add to a layout. Remove children from it as from any panel.

## SwingBox.java

### `public final class SwingBox implements Box<JPanel>`

Swing implementation of `Box`.


### `public SwingBox(JComponent content)`

Creates a transparent box without padding.

- `content`: component inside, or `null`

## SwingContainer.java

### `public final class SwingContainer implements Container<JPanel>`

Swing implementation of `Container`.


### `public SwingContainer(JComponent content)`

Creates a container at most 1200 pixels wide.

- `content`: component inside, or `null`

## SwingGrid.java

### `public final class SwingGrid implements Grid<JPanel>`

Swing implementation of `Grid`.

## SwingStack.java

### `public final class SwingStack implements Stack<JPanel>`

Swing implementation of `Stack`.


### `public static SwingStack column()`

Creates an empty stack that places its children below each other.


### `public static SwingStack row()`

Creates an empty stack that places its children beside each other.

## Pagination.java

### `public interface Pagination<P extends JComponent>`

Page navigation such as `< 1 2 … 5 … 9 10 >`, modelled on the MUI `Pagination`.

Pages are numbered from `1`. The row keeps the same number of buttons while the user moves
through the pages. Setters return this component for chaining.
- `<P>`: Swing peer type exposed by `peer()`

### `Pagination<P> count(int count);`

Sets the number of pages, default `1`; a current page past the end moves to the last page.

- Raises `IllegalArgumentException`: when negative

### `int count();`

Returns the number of pages.


### `Pagination<P> page(int page);`

Opens a page without calling the `onChange` handler.

- `page`: page number from `1`; values past the end open the last page
- Raises `IllegalArgumentException`: when less than `1`

### `int page();`

Returns the current page number; `1` when there are no pages.


### `Pagination<P> boundaryCount(int count);`

Sets how many pages are always shown at the start and at the end, default `2`.

- Raises `IllegalArgumentException`: when negative

### `Pagination<P> siblingCount(int count);`

Sets how many pages are shown on each side of the current page, default `0`.

- Raises `IllegalArgumentException`: when negative

### `Pagination<P> setEnabled(boolean enabled);`

Enables or disables every button, default enabled.


### `boolean isEnabled();`

Returns whether the user can change the page.


### `Pagination<P> onChange(Consumer<Integer> handler);`

Sets the handler called with the new page number when the user changes the page; `null` clears it.


### `P peer();`

Returns the Swing component to add to a layout.

## SwingPagination.java

### `public class SwingPagination implements Pagination<JPanel>`

Default `Pagination` implementation built from `SwingButton`.


### `public SwingPagination()`

Creates a pagination with one page.

## Select.java

### `public interface Select<T extends JComponent>`

Material-style select box with single or multiple selection and an error state.

Setters return this select for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Select<T> options(String... values);`

Replaces every option; each value is also its label.

Selected values that no longer exist are dropped.

### `Select<T> option(String value, String label);`

Adds an option, or relabels the one with the same value.

- `value`: value returned by `selected()`
- `label`: text shown to the user; `null` shows the value
- Raises `NullPointerException`: when `value` is `null`

### `Select<T> clearOptions();`

Removes every option and the selection.


### `int optionCount();`

Returns the number of options.


### `Select<T> value(String value);`

Selects one value without calling the `onChange` handler.

- `value`: option value; `null` or an unknown value clears the selection

### `String selected();`

Returns the first selected value, or `null` when nothing is selected.


### `Select<T> values(String... values);`

Selects values without calling the `onChange` handler.

Unknown values are ignored; in single mode only the first known value is kept.

### `List<String> selectedValues();`

Returns the selected values in option order, as an immutable list.


### `Select<T> multiple(boolean multiple);`

Switches between single and multiple selection, default single.

Switching to single keeps only the first selected value.

### `boolean isMultiple();`

Returns whether several values can be selected.


### `Select<T> label(String label);`

Sets the field label; `null` becomes empty.


### `String label();`

Returns the field label.


### `Select<T> placeholder(String placeholder);`

Muted text shown while nothing is selected.


### `String placeholder();`

Returns the placeholder text.


### `Select<T> required(boolean required);`

Draws a red asterisk after the label.


### `boolean isRequired();`

Returns whether the required marker is drawn.


### `Select<T> variant(SelectVariant variant);`

Sets the visual variant, default `OUTLINED`.

- Raises `NullPointerException`: when `variant` is `null`

### `SelectVariant variant();`

Returns the visual variant.


### `Select<T> size(SelectSize size);`

Sets the control size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `SelectSize size();`

Returns the control size.


### `Select<T> autoWidth(boolean autoWidth);`

Sizes the control to the widest option/label text instead of the default width.


### `boolean isAutoWidth();`

Returns whether the control sizes to its widest option.


### `Select<T> setError(String message);`

Shows a danger border/underline and a tooltip.

- `message`: tooltip text; `null` or blank clears the error

### `String error();`

Returns the error message, or `null` when there is none.


### `Select<T> setEnabled(boolean enabled);`

Enables or disables the control; disabling closes the popup.


### `boolean isEnabled();`

Returns whether the user can open the control.


### `Select<T> open(boolean open);`

Opens or closes the popup; opening a disabled control does nothing.

A change of state calls the `onOpen` or `onClose` handler, just like a user action.

### `boolean isOpen();`

Returns whether the popup is open.


### `Select<T> onOpen(Runnable handler);`

Sets the handler run when the popup opens; `null` clears it.


### `Select<T> onClose(Runnable handler);`

Sets the handler run when the popup closes; `null` clears it.


### `Select<T> onChange(Consumer<List<String>> handler);`

Sets the handler called after the user changes the selection; `null` clears it.

- `handler`: receives the immutable list of selected values

### `T peer();`

Returns the Swing component to add to a layout.

## SelectSize.java

### `public enum SelectSize`

Size of a `Select`, mirroring MUI's `size` prop: `SMALL` or `MEDIUM`.

## SelectVariant.java

### `public enum SelectVariant`

Visual variant of a `Select`, mirroring MUI's `variant` prop: `OUTLINED`, `FILLED` or `STANDARD`.

## SwingSelect.java

### `public class SwingSelect implements Select<JButton>`

Default `Select` implementation backed by a custom-painted `JButton` and a `JPopupMenu`.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingSelect()`

Creates a select without options.


### `public SwingSelect(String... values)`

Creates a select whose option values are also the labels.

## Alignment.java

### `public enum Alignment`

Horizontal alignment of sidebar items: `LEFT`, `CENTER` or `RIGHT`.

## Arrangement.java

### `public enum Arrangement`

How items are laid out inside the sidebar.

- `GRID`: single column, items stretch to the sidebar width.
- `BOX_Y`: vertical box layout.
- `BOX_X`: horizontal box layout.
- `FLOW`: wrapping flow layout.

## Dock.java

### `public enum Dock`

Side of the host window the sidebar is docked to: `LEFT` or `RIGHT`.

## ItemWidth.java

### `public enum ItemWidth`

Whether sidebar items `FILL` the available width or size to their `CONTENT`.

## SideBar.java

### `public interface SideBar<T extends JComponent>`

Navigation rail with configurable layout.

Setters return this sidebar for chaining. Item indices count items only, not sections.
- `<T>`: Swing peer type exposed by `peer()`

### `SideBar<T> setWidth(double width);`

Sets the width in pixels, default `160`; values below 1 become 1.


### `SideBar<T> setSpacing(double spacing);`

Sets the gap between items in pixels, default `4`; negative values become 0.


### `SideBar<T> setDock(Dock dock);`

Stores the preferred window edge, default `LEFT`.

> Note: It does not move a sidebar that is already shown; use `SwingApp.changeDock` for that.
- Raises `IllegalArgumentException`: when `dock` is `null`

### `Dock dock();`

Returns the preferred window edge.


### `SideBar<T> setArrangement(Arrangement arrangement);`

Sets how items are laid out, default `GRID`.


### `Arrangement arrangement();`

Returns how items are laid out.


### `SideBar<T> setItemAlignment(Alignment alignment);`

Sets the horizontal alignment of item text, default `LEFT`.


### `Alignment itemAlignment();`

Returns the horizontal alignment of item text.


### `SideBar<T> setItemWidth(ItemWidth width);`

Sets whether items fill the sidebar or size to their content, default `FILL`.


### `ItemWidth itemWidth();`

Returns the item width policy.


### `SideBar<T> addItem(String label, Runnable action);`

Adds an item without an icon; the first item becomes active.

- `label`: item text
- `action`: runs on click; `null` does nothing

### `SideBar<T> addItem(String label, Icon icon, Runnable action);`

Adds an item; the first item becomes active.

- `label`: item text
- `icon`: icon before the text; `null` for none
- `action`: runs on click; it must call `setActive` itself to move the highlight

### `SideBar<T> addSection(String title);`

Adds a non-clickable group heading.


### `SideBar<T> setActive(int index);`

Highlights an item without running its action.

- `index`: zero-based item index; `-1` or an index out of range clears the highlight

### `int activeIndex();`

Returns the highlighted item index, or `-1` when there is none.


### `SideBar<T> clear();`

Removes every item and section.


### `int size();`

Returns the number of items, not counting sections.


### `T peer();`

Returns the Swing component to add to a layout.

## SwingSideBar.java

### `public class SwingSideBar implements SideBar<JScrollPane>`

Default `SideBar` implementation.

Items live inside a vertical scroll pane so long navigation lists remain usable. Use
`setActive(int)` to highlight the current destination.

### `public SwingSideBar()`

Creates an empty sidebar.

## Slider.java

### `public interface Slider<T extends JComponent>`

Selects one number, or a start and an end, between two bounds, modelled on the MUI `Slider`.

Setters return this component for chaining and never call the handlers.
- `<T>`: Swing peer type exposed by `peer()`

### `Slider<T> value(double value);`

Selects one value, moved to the nearest bound when outside; default is the minimum.

The value is not rounded to a step.
- Raises `IllegalArgumentException`: when the value is not finite

### `double value();`

Returns the value, or the start of a range.


### `Slider<T> values(double first, double second);`

Selects a range and shows two thumbs; `value(double)` goes back to one.

The arguments can be in any order.
- Raises `IllegalArgumentException`: when a value is not finite

### `List<Double> values();`

Returns the value, or the start and the end of a range.


### `boolean isRange();`

Returns whether two values are selected.


### `Slider<T> bounds(double min, double max);`

Sets the lowest and highest value, default `0` and `100`, and moves the values inside.

- Raises `IllegalArgumentException`: when a bound is not finite or `min` is not below `max`

### `double min();`

Returns the lowest value.


### `double max();`

Returns the highest value.


### `Slider<T> step(double step);`

Sets the distance between the values the user can select, counted from the minimum, default `1`.

The maximum can always be selected.
- Raises `IllegalArgumentException`: when not positive

### `Slider<T> shiftStep(double step);`

Sets the distance for Shift with an arrow key and for Page Up and Page Down, default `10`.

- Raises `IllegalArgumentException`: when not positive

### `Slider<T> marks(boolean everyStep);`

Shows a mark at every step, or removes all marks.

> Note: Marks are not drawn when they would be less than 4 pixels apart.

### `Slider<T> marks(SliderMark... marks);`

Shows marks at chosen values, replacing earlier marks; marks outside the bounds are ignored.


### `Slider<T> marksOnly(boolean marksOnly);`

Lets the user select only the values set with `marks(SliderMark...)`, default `false`.

It has no effect while there are none.

### `Slider<T> valueLabel(SliderValueLabel mode);`

Sets when the value is shown at the thumb, default `OFF`.

- Raises `NullPointerException`: when `mode` is `null`

### `Slider<T> valueLabelFormat(DoubleFunction<String> format);`

Sets the text of the value label; `null` shows the plain number.


### `Slider<T> orientation(SliderOrientation orientation);`

Sets the direction, default `HORIZONTAL`.

- Raises `NullPointerException`: when `orientation` is `null`

### `Slider<T> color(SliderColor color);`

Sets the color, default `PRIMARY`.

- Raises `NullPointerException`: when `color` is `null`

### `Slider<T> size(SliderSize size);`

Sets the size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `Slider<T> accessibleName(String name);`

Sets the name read by assistive technology; `null` or blank uses "Slider".


### `Slider<T> setEnabled(boolean enabled);`

Enables or disables user input, default enabled.


### `boolean isEnabled();`

Returns whether the user can change the value.


### `Slider<T> onChange(Consumer<List<Double>> handler);`

Sets the handler called with `values()` at every change by the user, also while dragging; `null` clears it.


### `Slider<T> onChangeCommitted(Consumer<List<Double>> handler);`

Sets the handler called with `values()` once the user releases the thumb or presses a key; `null` clears it.


### `T peer();`

Returns the Swing component to add to a layout.

## SliderColor.java

### `public enum SliderColor`

Color of a `Slider`: `PRIMARY`, `SECONDARY` or `ERROR`.

## SliderMark.java

### `public record SliderMark(double value, String label)`

Marked value on a `Slider`.

- `value`: position of the mark
- `label`: text beside the mark; `null` becomes empty

### `public SliderMark(double value)`

Creates a mark without a label.

## SliderOrientation.java

### `public enum SliderOrientation`

Direction of a `Slider`: `HORIZONTAL` grows to the right, `VERTICAL` grows upwards.

## SliderSize.java

### `public enum SliderSize`

Size of a `Slider`: `SMALL` or `MEDIUM`.

## SliderValueLabel.java

### `public enum SliderValueLabel`

When a `Slider` shows its value: `OFF` never, `AUTO` while a thumb is hovered, focused or dragged, `ON` always.

## SwingSlider.java

### `public class SwingSlider implements Slider<JComponent>`

Default `Slider` implementation: a custom-painted component with one focusable child per thumb.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingSlider()`

Creates a slider from `0` to `100` with the value `0`.

## SwingSwitch.java

### `public class SwingSwitch implements Switch<JToggleButton>`

Default `Switch` implementation backed by a custom-painted `JToggleButton`.

Colors are read from the active `Theme` at paint time so runtime theme switching works.

### `public SwingSwitch()`

Creates a switch that is off and has no label.


### `public SwingSwitch(String label)`

Creates a switch that is off.

- `label`: text beside the control; `null` becomes empty

## Switch.java

### `public interface Switch<T extends JComponent>`

Turns a single setting on or off with immediate effect, modelled on the MUI `Switch`.

Setters return this component for chaining.
- `<T>`: Swing peer type exposed by `peer()`

### `Switch<T> checked(boolean checked);`

Turns the switch on or off without calling the `onChange` handler, default off.


### `boolean checked();`

Returns whether the switch is on.


### `Switch<T> label(String label);`

Sets the label; clicking it also toggles the switch.

- `label`: text beside the control; `null` becomes empty

### `String label();`

Returns the label, never `null`.


### `Switch<T> labelPlacement(SwitchLabelPlacement placement);`

Sets the side that shows the label, default `END`.

- Raises `NullPointerException`: when `placement` is `null`

### `SwitchLabelPlacement labelPlacement();`

Returns the side that shows the label.


### `Switch<T> required(boolean required);`

Shows an asterisk after the label; it does not validate anything.


### `boolean isRequired();`

Returns whether the switch is marked as required.


### `Switch<T> color(SwitchColor color);`

Sets the color of the on state, default `PRIMARY`.

- Raises `NullPointerException`: when `color` is `null`

### `SwitchColor color();`

Returns the color of the on state.


### `Switch<T> size(SwitchSize size);`

Sets the size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `SwitchSize size();`

Returns the size.


### `Switch<T> accessibleName(String name);`

Sets the name read by assistive technology; `null` or blank uses the label.


### `Switch<T> setEnabled(boolean enabled);`

Enables or disables user input, default enabled.


### `boolean isEnabled();`

Returns whether the user can toggle the switch.


### `Switch<T> onChange(Consumer<Boolean> handler);`

Sets the handler called with the new state when the user toggles the switch; `null` clears it.


### `T peer();`

Returns the Swing component to add to a layout.

## SwitchColor.java

### `public enum SwitchColor`

Color of a `Switch` that is on: `DEFAULT`, `PRIMARY`, `SECONDARY` or `ERROR`.

## SwitchLabelPlacement.java

### `public enum SwitchLabelPlacement`

Side of a `Switch` that shows the label: `START` is before the control, `END` after it.

## SwitchSize.java

### `public enum SwitchSize`

Size of a `Switch`: `SMALL` or `MEDIUM`.

## SwingTextField.java

### `public class SwingTextField implements TextField<JPanel>`

Default `TextField` implementation.

A custom-painted root draws the label, outline/underline and helper text around a
transparent inner Swing text component: a `JPasswordField` for single-line input (and
password masking) or a `JTextArea` when multiline is enabled.

### `public SwingTextField()`

Creates an empty text field.


### `public SwingTextField(String text)`

Creates a text field with initial text; `null` becomes empty.

## TextField.java

### `public interface TextField<T extends JComponent>`

Material-style text field: label, input, helper text and validation state in one control.

The label, placeholder and helper text are purely visual and never become part of
`text()`. Setters return this field for chaining; `null` texts become empty.
- `<T>`: Swing peer type exposed by `peer()`

### `TextField<T> text(String text);`

Replaces the input text and calls the `onChange` handler.


### `String text();`

Returns the input text, never `null`.


### `TextField<T> clear();`

Empties the input; same as `text("")`.


### `TextField<T> label(String label);`

Sets the field label.


### `String label();`

Returns the field label.


### `TextField<T> placeholder(String placeholder);`

Sets the hint shown while the input is empty.


### `String placeholder();`

Returns the placeholder text.


### `TextField<T> helperText(String helperText);`

Sets the small text below the field.


### `String helperText();`

Returns the helper text, which is the message after `setError`.


### `TextField<T> required(boolean required);`

Draws a red asterisk after the label.


### `boolean isRequired();`

Returns whether the required marker is drawn.


### `TextField<T> variant(TextFieldVariant variant);`

Sets the visual variant, default `OUTLINED`.

- Raises `NullPointerException`: when `variant` is `null`

### `TextFieldVariant variant();`

Returns the visual variant.


### `TextField<T> size(TextFieldSize size);`

Sets the control size, default `MEDIUM`.

- Raises `NullPointerException`: when `size` is `null`

### `TextFieldSize size();`

Returns the control size.


### `TextField<T> fullWidth(boolean fullWidth);`

Sets whether the field stretches across the available width.


### `boolean isFullWidth();`

Returns whether the field stretches across the available width.


### `TextField<T> error(boolean error);`

Turns the error color on or off without changing the helper text.


### `boolean isError();`

Returns whether the field shows an error.


### `TextField<T> setError(String message);`

Sets error state and helper/tooltip text; blank clears error and helper text.


### `TextField<T> readOnly(boolean readOnly);`

Sets whether the text can be selected but not edited.


### `boolean isReadOnly();`

Returns whether the field is read-only.


### `TextField<T> multiline(boolean multiline);`

Switches between single-line input and a wrapping multiline text area.


### `boolean isMultiline();`

Returns whether the field is a multiline text area.


### `TextField<T> rows(int rows);`

Sets the fixed visible row count for multiline mode, default `3`.

- Raises `IllegalArgumentException`: when below 1

### `int rows();`

Returns the fixed visible row count.


### `TextField<T> minRows(int minRows);`

Sets the minimum visible rows when a multiline field sizes to its content.

- `minRows`: row count; `0` disables the bound
- Raises `IllegalArgumentException`: when negative or above `maxRows()`

### `int minRows();`

Returns the minimum visible rows; `0` when unbounded.


### `TextField<T> maxRows(int maxRows);`

Sets the maximum visible rows when a multiline field sizes to its content.

- `maxRows`: row count; `0` removes the cap
- Raises `IllegalArgumentException`: when negative or below `minRows()`

### `int maxRows();`

Returns the maximum visible rows; `0` when uncapped.


### `TextField<T> setEnabled(boolean enabled);`

Enables or disables the field.


### `boolean isEnabled();`

Returns whether the field is enabled.


### `TextField<T> password(boolean password);`

Sets whether input is masked with bullets; multiline fields are never masked.


### `boolean isPassword();`

Returns whether masking is turned on.


### `TextField<T> maxLength(int maxLength);`

Caps the text length for later edits.

- `maxLength`: character count; `0` removes the cap
- Raises `IllegalArgumentException`: when negative

### `TextField<T> onChange(Consumer<String> handler);`

Sets the handler called with the text after every change; `null` clears it.

It also runs for changes made with `text(String)` and `clear()`.

### `TextField<T> onSubmit(Consumer<String> handler);`

Sets the handler called with the text when Enter is pressed; `null` clears it.

It does not run in multiline mode, where Enter inserts a new line.

### `void focus();`

Requests keyboard focus.


### `T peer();`

Returns the Swing component to add to a layout.

## TextFieldSize.java

### `public enum TextFieldSize`

Size of a `TextField`, mirroring MUI's `size` prop: `SMALL` or `MEDIUM`.

## TextFieldVariant.java

### `public enum TextFieldVariant`

Visual variant of a `TextField`, mirroring MUI's `variant` prop: `OUTLINED`, `FILLED` or `STANDARD`.

## LoginScreen.java

### `public final class LoginScreen extends JPanel`

Minimal login form.

Authentication is delegated through `onSubmit`; this screen only owns the fields and
validation.

### `public record Credentials(String email, String password)`

Values submitted by the form.

- `email`: trimmed email address
- `password`: password as typed

### `public LoginScreen(UI ui)`

Creates the form.


### `public LoginScreen onSubmit(Consumer<Credentials> handler)`

Sets the handler called with the credentials once they pass validation.

The form only checks the email format and a password length of at least 4 characters.

## MainScreen.java

### `public final class MainScreen extends JPanel`

Sidebar navigation with a swappable content panel.


### `public MainScreen(UI ui)`

Creates the screen without pages.


### `public MainScreen add(String label, JComponent screen)`

Adds a page with its sidebar item; the first page opens immediately.

- `label`: sidebar text
- `screen`: page content

### `public void select(int index)`

Opens a page and highlights its sidebar item; an index out of range is ignored.

- `index`: zero-based page index in the order added

### `public SwingSideBar sidebar()`

Returns the navigation sidebar.

## OrderListScreen.java

### `public final class OrderListScreen extends JPanel`

Order list with search, sorting, paging and CRUD backed by `OrderService`.


### `public OrderListScreen(UI ui, Window owner, OrderService service)`

Creates the screen and starts loading the orders.

- `ui`: component factory
- `owner`: window that owns the form dialogs
- `service`: order persistence, called off the EDT

### `public void refresh()`

Reloads the orders in the background and shows the result in the status line.

## SwingDemo.java

### `public final class SwingDemo`

Manual smoke-test frame for every component; needs no database.

Run with `./gradlew runUiDemo`.

### `public static void main(String[] args)`

Opens the demo window.

## SwingLauncher.java

### `public final class SwingLauncher`

Desktop entry point: boots the Spring context in the same JVM, then shows the Swing UI.


### `public static void main(String[] args)`

Starts Spring without a web server, then opens the main window.

A startup failure is shown in a dialog instead of the window.
- `args`: passed on to Spring
