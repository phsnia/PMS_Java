package com.example.pms_java.Presentation.Components.Core;

import com.example.pms_java.Presentation.Components.Animation.SwingTransition;
import com.example.pms_java.Presentation.Components.Animation.TransitionType;
import com.example.pms_java.Presentation.Components.Dashboard.Dashboard;
import com.example.pms_java.Presentation.Components.Crud.SwingCrud;
import com.example.pms_java.Presentation.Components.Dashboard.SwingDashboard;
import com.example.pms_java.Presentation.Components.DataGrid.SwingDataGrid;
import com.example.pms_java.Presentation.Components.DragDrop.FileDropZone;
import com.example.pms_java.Presentation.Components.DragDrop.SwingFileDropZone;
import com.example.pms_java.Presentation.Components.DropMenu.SwingDropMenu;
import com.example.pms_java.Presentation.Components.FileImportExport.FileImportExport;
import com.example.pms_java.Presentation.Components.FileImportExport.SwingFileImportExport;
import com.example.pms_java.Presentation.Components.Form.FormDialog;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Icon.SvgIcon;
import com.example.pms_java.Presentation.Components.Checkbox.SwingCheckbox;
import com.example.pms_java.Presentation.Components.MenuList.SwingMenuList;
import com.example.pms_java.Presentation.Components.Pagination.SwingPagination;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;
import com.example.pms_java.Presentation.Components.Slider.SwingSlider;
import com.example.pms_java.Presentation.Components.Switch.SwingSwitch;
import com.example.pms_java.Presentation.Components.SideBar.SwingSideBar;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.Window;

/**
 * @brief Single entry point for creating components, so screens never instantiate Swing implementations directly.
 */
public class UI {

    /**
     * @brief Creates the application window shell.
     */
    public SwingApp app(String title) {
        return new SwingApp(title);
    }

    /**
     * @brief Creates an empty text field.
     */
    public SwingTextField textfield() {
        return new SwingTextField();
    }

    /**
     * @brief Creates a text field with initial text.
     */
    public SwingTextField textfield(String text) {
        return new SwingTextField(text);
    }

    /**
     * @brief Creates a native drop-down with the given items.
     */
    public SwingDropMenu dropMenu(String... items) {
        return new SwingDropMenu(items);
    }

    /**
     * @brief Creates a button without text, for example for an icon.
     */
    public SwingButton button() {
        return new SwingButton();
    }

    /**
     * @brief Creates a button with text.
     */
    public SwingButton button(String text) {
        return new SwingButton(text);
    }

    /**
     * @brief Creates a checkbox without a label.
     */
    public SwingCheckbox checkbox() {
        return new SwingCheckbox();
    }

    /**
     * @brief Creates a checkbox with a label.
     */
    public SwingCheckbox checkbox(String label) {
        return new SwingCheckbox(label);
    }

    /**
     * @brief Creates a switch that is off and has no label.
     */
    public SwingSwitch switchInput() {
        return new SwingSwitch();
    }

    /**
     * @brief Creates a switch that is off, with a label.
     */
    public SwingSwitch switchInput(String label) {
        return new SwingSwitch(label);
    }

    /**
     * @brief Creates a slider from `0` to `100`.
     */
    public SwingSlider slider() {
        return new SwingSlider();
    }

    /**
     * @brief Creates a slider between two bounds, starting at the lower one.
     */
    public SwingSlider slider(double min, double max) {
        return new SwingSlider().bounds(min, max).value(min);
    }

    /**
     * @brief Creates a Material-style select without options.
     */
    public SwingSelect select() {
        return new SwingSelect();
    }

    /**
     * @brief Creates a Material-style select whose option values are also the labels.
     */
    public SwingSelect select(String... options) {
        return new SwingSelect(options);
    }

    /**
     * @brief Creates an icon from the built-in Material set.
     */
    public SvgIcon icon(MaterialIcon icon) {
        return icon.create();
    }

    /**
     * @brief Creates an icon from SVG path data drawn for a 24x24 viewport.
     */
    public SvgIcon icon(String pathData) {
        return new SvgIcon(pathData);
    }

    /**
     * @brief Creates a drop-down that switches the theme at runtime.
     */
    public ThemeSelector themeSelector() {
        return new ThemeSelector();
    }

    /**
     * @brief Creates an unconfigured CRUD view; configure it, then call `build()`.
     */
    public <T> SwingCrud<T> crud() {
        return new SwingCrud<>();
    }

    /**
     * @brief Creates a button that opens a hierarchical popup menu.
     */
    public SwingMenuList menuList(String label) {
        return new SwingMenuList(label);
    }

    /**
     * @brief Creates an empty navigation sidebar.
     */
    public SwingSideBar sidebar() {
        return new SwingSideBar();
    }

    /**
     * @brief Creates a drop target for local files.
     */
    public FileDropZone<JPanel> fileDropZone() {
        return new SwingFileDropZone();
    }

    /**
     * @brief Creates a page navigation that starts on page `1`.
     * @param count number of pages
     */
    public SwingPagination pagination(int count) {
        return new SwingPagination().count(count);
    }

    /**
     * @brief Creates an empty typed data grid; add columns before showing rows.
     */
    public <T> SwingDataGrid<T> dataGrid() {
        return new SwingDataGrid<>();
    }

    /**
     * @brief Creates a modal form dialog builder.
     * @param owner window the dialog blocks and centers on
     * @param title dialog title
     */
    public <T> FormDialog<T> form(Window owner, String title) {
        return FormDialog.create(owner, title);
    }

    /**
     * @brief Creates a CSV/XLSX import and export toolbar.
     */
    public <T> FileImportExport<T, JPanel> fileImportExport() {
        return new SwingFileImportExport<>();
    }

    /**
     * @brief Creates an empty dashboard of KPI tiles and charts.
     */
    public Dashboard<JScrollPane> dashboard() {
        return new SwingDashboard();
    }

    /**
     * @brief Wraps a component in a hidden transition of the given type.
     * @param type effect to play
     * @param target component to wrap; add the transition's `peer()` to the layout instead
     * @raise NullPointerException when an argument is `null`
     */
    public SwingTransition transition(TransitionType type, JComponent target) {
        return new SwingTransition(type, target);
    }

    /**
     * @brief Wraps a component in a `FADE` transition.
     */
    public SwingTransition fade(JComponent target) {
        return transition(TransitionType.FADE, target);
    }

    /**
     * @brief Wraps a component in a `GROW` transition.
     */
    public SwingTransition grow(JComponent target) {
        return transition(TransitionType.GROW, target);
    }

    /**
     * @brief Wraps a component in a `SLIDE` transition.
     */
    public SwingTransition slide(JComponent target) {
        return transition(TransitionType.SLIDE, target);
    }

    /**
     * @brief Wraps a component in a `ZOOM` transition.
     */
    public SwingTransition zoom(JComponent target) {
        return transition(TransitionType.ZOOM, target);
    }

    /**
     * @brief Wraps a component in a `COLLAPSE` transition.
     */
    public SwingTransition collapse(JComponent target) {
        return transition(TransitionType.COLLAPSE, target);
    }
}
