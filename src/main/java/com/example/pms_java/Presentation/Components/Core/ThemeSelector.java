package com.example.pms_java.Presentation.Components.Core;

import com.example.pms_java.Presentation.Components.Select.SelectSize;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;

import javax.swing.JButton;
import java.util.List;

/**
 * @brief Drop-down that lists every built-in theme and applies the selected one at runtime.
 */
public class ThemeSelector {
    private final SwingSelect menu;
    private boolean syncing;

    /**
     * @brief Creates a selector with the active theme preselected.
     */
    public ThemeSelector() {
        menu = new SwingSelect().size(SelectSize.SMALL).autoWidth(true);
        for (ThemePalette theme : ThemeRegistry.all()) {
            menu.option(theme.id(), theme.displayName());
        }
        selectCurrent();
        menu.onChange(this::applySelection);
        ThemeManager.addListener(this::selectCurrent);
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
    public JButton peer() {
        return menu.peer();
    }

    int optionCount() {
        return menu.optionCount();
    }

    private void selectCurrent() {
        syncing = true;
        try {
            menu.value(ThemeManager.current().id());
        } finally {
            syncing = false;
        }
    }

    private void applySelection(List<String> values) {
        if (syncing || values.isEmpty()) {
            return;
        }
        ThemeManager.setTheme(values.get(0));
    }
}
