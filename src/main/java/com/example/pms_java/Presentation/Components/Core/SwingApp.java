package com.example.pms_java.Presentation.Components.Core;

import com.example.pms_java.Presentation.Components.DataGrid.DataGrid;
import com.example.pms_java.Presentation.Components.DropMenu.DropMenu;
import com.example.pms_java.Presentation.Components.MenuList.MenuList;
import com.example.pms_java.Presentation.Components.SideBar.Dock;
import com.example.pms_java.Presentation.Components.SideBar.SideBar;
import com.example.pms_java.Presentation.Components.TextField.TextField;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;

/**
 * @brief Frame shell with a header, a swappable content area, and a status bar.
 */
public class SwingApp {
    /**
     * @brief Initial frame width in pixels.
     */
    public static final int DEFAULT_WIDTH = 960;
    /**
     * @brief Initial frame height in pixels.
     */
    public static final int DEFAULT_HEIGHT = 600;
    /**
     * @brief Initial minimum frame width in pixels.
     */
    public static final int MIN_WIDTH = 640;
    /**
     * @brief Initial minimum frame height in pixels.
     */
    public static final int MIN_HEIGHT = 420;

    private final JFrame frame;
    private final JPanel root;
    private final JPanel header;
    private final JLabel titleLabel;
    private final JPanel headerActions;
    private final JPanel content;
    private final JPanel stack;
    private final JLabel statusLabel;

    /**
     * @brief Installs the theme and creates a hidden frame; call `show()` to display it.
     * Closing the frame exits the JVM.
     * @param title text for the window and the header
     */
    public SwingApp(String title) {
        Theme.install();
        frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));

        root = new JPanel(new BorderLayout(Theme.GAP, 0));
        root.setBackground(Theme.background());
        root.setBorder(BorderFactory.createEmptyBorder(Theme.PAD, Theme.PAD, Theme.PAD, Theme.PAD));

        titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.TITLE_FONT);
        titleLabel.setForeground(Theme.text());
        headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
        headerActions.setOpaque(false);
        header = new JPanel(new BorderLayout(Theme.GAP, 0));
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.GAP, 0));

        stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        content = new JPanel(new BorderLayout());
        content.setOpaque(false);
        content.add(stack, BorderLayout.NORTH);

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(Theme.mutedText());
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(Theme.GAP, 0, 0, 0));
        footer.add(statusLabel, BorderLayout.WEST);

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        frame.setContentPane(root);
        frame.setSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    /**
     * @brief Sets the frame size in pixels.
     */
    public SwingApp size(int width, int height) {
        frame.setSize(width, height);
        return this;
    }

    /**
     * @brief Sets the smallest size the user can resize the frame to, in pixels.
     */
    public SwingApp minSize(int width, int height) {
        frame.setMinimumSize(new Dimension(width, height));
        return this;
    }

    /**
     * @brief Changes the window and header title.
     */
    public SwingApp title(String title) {
        titleLabel.setText(title);
        frame.setTitle(title);
        return this;
    }

    /**
     * @brief Replaces the content area, keeping the header, sidebar and footer.
     */
    public SwingApp setContent(JComponent component) {
        content.removeAll();
        content.add(component, BorderLayout.CENTER);
        refresh(content);
        return this;
    }

    /**
     * @brief Returns the content panel between the header and the status bar.
     */
    public JPanel content() {
        return content;
    }

    /**
     * @brief Sets the status bar text; `null` clears it.
     */
    public SwingApp setStatus(String message) {
        statusLabel.setText(message == null ? "" : message);
        return this;
    }

    /**
     * @brief Adds an action component (for example a MenuList button) to the header.
     */
    public SwingApp addHeaderAction(JComponent component) {
        headerActions.add(component);
        refresh(headerActions);
        return this;
    }

    /**
     * @brief Adds a sidebar at the edge given by its `dock()`.
     */
    public <T extends JComponent> void sidebar(SideBar<T> bar) {
        JComponent peer = bar.peer();
        String zone = bar.dock() == Dock.RIGHT ? BorderLayout.EAST : BorderLayout.WEST;
        root.add(peer, zone);
        refresh(root);
    }

    /**
     * @brief Moves an already-added sidebar to the requested edge.
     * `SideBar.setDock` only stores the preference; this method also updates the parent layout.
     * @raise IllegalArgumentException when `dock` is `null`
     */
    public <T extends JComponent> void changeDock(SideBar<T> bar, Dock dock) {
        bar.setDock(dock); // validates LEFT/RIGHT and keeps dock() in sync
        JComponent peer = bar.peer();
        root.remove(peer);
        root.add(peer, dock == Dock.RIGHT ? BorderLayout.EAST : BorderLayout.WEST);
        refresh(root);
    }

    /**
     * @brief Adds any component as a left sidebar.
     */
    public void sidebar(JComponent component) {
        sidebar(component, false);
    }

    /**
     * @brief Adds any component as a sidebar.
     * @param component sidebar content
     * @param right `true` for the right edge, `false` for the left edge
     */
    public void sidebar(JComponent component, boolean right) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(component, right ? BorderLayout.EAST : BorderLayout.WEST);
        root.add(wrap, right ? BorderLayout.EAST : BorderLayout.WEST);
        refresh(root);
    }

    /**
     * @brief Appends a text field to the vertical content stack.
     */
    public <T extends JComponent> void add(TextField<T> component) {
        add(component.peer());
    }

    /**
     * @brief Appends a sidebar to the vertical content stack; use `sidebar` to dock it instead.
     */
    public <T extends JComponent> void add(SideBar<T> component) {
        add(component.peer());
    }

    /**
     * @brief Appends a drop-down to the vertical content stack.
     */
    public <T extends JComponent> void add(DropMenu<T> component) {
        add(component.peer());
    }

    /**
     * @brief Appends a component to the vertical content stack.
     * @note `setContent` removes the stack, so components added afterwards are not visible.
     */
    public void add(JComponent component) {
        stack.add(component);
        stack.add(Box.createVerticalStrut(Theme.GAP));
        refresh(stack);
    }

    /**
     * @brief Adds a text field to a zone; see `add(JComponent, String)`.
     */
    public <T extends JComponent> void add(TextField<T> component, String zone) {
        add(component.peer(), zone);
    }

    /**
     * @brief Adds a sidebar to a zone; see `add(JComponent, String)`.
     */
    public <T extends JComponent> void add(SideBar<T> component, String zone) {
        add(component.peer(), zone);
    }

    /**
     * @brief Adds a drop-down to a zone; see `add(JComponent, String)`.
     */
    public <T extends JComponent> void add(DropMenu<T> component, String zone) {
        add(component.peer(), zone);
    }

    /**
     * @brief Appends a menu button to the vertical content stack.
     */
    public <T extends JComponent> void add(MenuList<T> component) {
        add(component.peer());
    }

    /**
     * @brief Adds a menu button to a zone; see `add(JComponent, String)`.
     */
    public <T extends JComponent> void add(MenuList<T> component, String zone) {
        add(component.peer(), zone);
    }

    /**
     * @brief Appends a data grid to the vertical content stack.
     */
    public <T, P extends JComponent> void add(DataGrid<T, P> component) {
        add(component.peer());
    }

    /**
     * @brief Adds a component to a `BorderLayout` zone of the frame.
     * @param component component to add
     * @param zone `BorderLayout` constant; `WEST` adds a left sidebar
     */
    public void add(JComponent component, String zone) {
        if (BorderLayout.WEST.equals(zone)) {
            sidebar(component);
        } else {
            root.add(component, zone);
            refresh(root);
        }
    }

    /**
     * @brief Centers the frame on the screen; does not show it. Safe to call from any thread.
     */
    public void center() {
        if (SwingUtilities.isEventDispatchThread()) {
            frame.setLocationRelativeTo(null);
        } else {
            SwingUtilities.invokeLater(() -> frame.setLocationRelativeTo(null));
        }
    }

    /**
     * @brief Centers and shows the frame. Safe to call from any thread.
     */
    public void show() {
        if (SwingUtilities.isEventDispatchThread()) {
            showNow();
        } else {
            SwingUtilities.invokeLater(this::showNow);
        }
    }

    /**
     * @brief Returns the underlying frame, for example as a dialog owner.
     */
    public JFrame frame() {
        return frame;
    }

    private void showNow() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static void refresh(JComponent panel) {
        panel.revalidate();
        panel.repaint();
    }
}
