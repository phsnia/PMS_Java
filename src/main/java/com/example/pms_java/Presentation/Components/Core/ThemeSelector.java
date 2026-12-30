package com.example.pms_java.Presentation.Components.Core;

import com.example.pms_java.Presentation.Components.DropMenu.SwingDropMenu;

import javax.swing.JComboBox;
import java.util.List;

/**
 * @brief Drop-down that lists every built-in theme and applies the selected one at runtime.
 */
public class ThemeSelector {
    private final SwingDropMenu menu;
    private boolean syncing;

    /**
     * @brief Creates a selector with the active theme preselected.
     */
    public ThemeSelector() {
        List<ThemePalette> themes = ThemeRegistry.all();
        menu = new SwingDropMenu(themes.stream().map(ThemePalette::displayName).toArray(String[]::new));
        selectCurrent();
        menu.onSelect(this::applySelection);
    }

    /**
     * @brief Applies a theme and selects it in the drop-down.
     * @param id palette id
     * @raise IllegalArgumentException when no theme has this id
     */
    public ThemeSelector select(String id) {
        ThemeManager.setTheme(id);
        selectCurrent();
        return this;
    }

    /**
     * @brief Returns the display name of the active theme.
     */
    public String selected() {
        return ThemeManager.current().displayName();
    }

    /**
     * @brief Returns the Swing component to add to a layout.
     */
    public JComboBox<String> peer() {
        return menu.peer();
    }

    private void selectCurrent() {
        syncing = true;
        try {
            int index = ThemeRegistry.all().indexOf(ThemeManager.current());
            menu.select(index);
        } finally {
            syncing = false;
        }
    }

    private void applySelection(String displayName) {
        if (syncing) {
            return;
        }
        ThemeRegistry.findByName(displayName)
                .ifPresent(theme -> ThemeManager.setTheme(theme.id()));
    }
}
