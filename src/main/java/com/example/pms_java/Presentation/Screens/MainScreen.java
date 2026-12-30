package com.example.pms_java.Presentation.Screens;

import com.example.pms_java.Presentation.Components.SideBar.SwingSideBar;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.UI;

import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Sidebar navigation with a swappable content panel.
 */
public final class MainScreen extends JPanel {
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final SwingSideBar sidebar;
    private final List<String> keys = new ArrayList<>();

    /**
     * @brief Creates the screen without pages.
     */
    public MainScreen(UI ui) {
        super(new BorderLayout(Theme.GAP, 0));
        setOpaque(false);

        sidebar = ui.sidebar();
        sidebar.setWidth(190);

        content.setOpaque(false);
        add(sidebar.peer(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
    }

    /**
     * @brief Adds a page with its sidebar item; the first page opens immediately.
     * @param label sidebar text
     * @param screen page content
     */
    public MainScreen add(String label, JComponent screen) {
        String key = "screen-" + keys.size();
        keys.add(key);
        content.add(screen, key);

        int index = sidebar.size();
        sidebar.addItem(label, () -> select(index));
        if (keys.size() == 1) {
            select(0);
        }
        return this;
    }

    /**
     * @brief Opens a page and highlights its sidebar item; an index out of range is ignored.
     * @param index zero-based page index in the order added
     */
    public void select(int index) {
        if (index < 0 || index >= keys.size()) {
            return;
        }
        sidebar.setActive(index);
        cards.show(content, keys.get(index));
    }

    /**
     * @brief Returns the navigation sidebar.
     */
    public SwingSideBar sidebar() {
        return sidebar;
    }
}
