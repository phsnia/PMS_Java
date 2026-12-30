package com.example.pms_java.Presentation.Components.Feedback.Dialog;

import com.example.pms_java.Presentation.Components.Animation.SwingTransition;
import com.example.pms_java.Presentation.Components.Animation.TransitionType;
import com.example.pms_java.Presentation.Components.Button.Button;
import com.example.pms_java.Presentation.Components.Button.ButtonColor;
import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Feedback.WrappedText;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Objects;
import java.util.function.Consumer;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.LayoutFocusTraversalPolicy;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;

/**
 * @brief Default `Dialog` implementation: an overlay on the layered pane of the owner's window.
 * It blocks the mouse, focus and shortcuts of that window only; other windows stay usable.
 */
public class SwingDialog implements Dialog {
    private static final int FADE_MILLIS = 200;
    private static final int MARGIN = 32;
    private static final int PAD = 24;
    private static final int MIN_WIDTH = 280;
    /**
     * Skips the overlay: Tab only cycles inside a focusable root, but the root should not be a stop itself.
     */
    private static final LayoutFocusTraversalPolicy FOCUS_ORDER = new LayoutFocusTraversalPolicy() {
        @Override
        protected boolean accept(Component component) {
            return !(component instanceof Overlay) && super.accept(component);
        }
    };
    private static final Color BACKDROP = new Color(0, 0, 0, 128);

    private final Component owner;
    private final WrappedText titleText = new WrappedText(Theme.TITLE_FONT, Theme::text);
    private final WrappedText bodyText = new WrappedText(Theme.FONT, Theme::mutedText);
    private final Body body = new Body();
    private final JScrollPane scroll = new JScrollPane(body,
            JScrollPane.VERTICAL_SCROLLBAR_NEVER, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    private final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, Theme.GAP, 0));
    private final Paper paper = new Paper();
    private final SwingTransition fade = new SwingTransition(TransitionType.FADE, new Backdrop());
    /**
     * Lies above the dialog while it fades out, so a second click cannot repeat an action or reach the page.
     */
    private final JComponent shield = new JComponent() {
    };
    private final Overlay overlay = new Overlay();
    private final ComponentListener windowResize = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
            fillWindow();
        }
    };
    private final PropertyChangeListener focusGuard = this::keepFocus;

    private JComponent content;
    private boolean dividers;
    private DialogWidth maxWidth = DialogWidth.SM;
    private boolean fullWidth;
    private boolean fullScreen;
    private boolean modal = true;
    private boolean alert;
    private boolean dismissible = true;
    private JComponent initialFocus;
    private Consumer<DialogCloseReason> closeHandler;

    private boolean open;
    private Component previousFocus;

    /**
     * @brief Creates a closed, modal dialog.
     * @param owner window, or any component in it, that the dialog covers
     */
    public SwingDialog(Component owner) {
        this.owner = owner;
        titleText.text("");
        bodyText.text("");
        actionRow.setOpaque(false);
        actionRow.setVisible(false);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        paper.add(titleText);
        paper.add(scroll);
        paper.add(actionRow);
        shield.setVisible(false);
        shield.addMouseListener(new MouseAdapter() {
        });
        fade.duration(FADE_MILLIS).onEnd(() -> {
            if (!open) {
                detach();
            }
        });
        overlay.add(shield);
        overlay.add(fade.peer());
    }

    /**
     * @brief Opens a dialog that asks before something is lost, with "Cancel" focused.
     * It does not wait for the answer.
     * @param owner window, or any component in it, that the dialog covers
     * @param title question, such as "Delete this item?"
     * @param text consequence, or `null`
     * @param action text of the red button, such as "Delete"
     * @param onConfirm called after that button closed the dialog
     * @raise IllegalStateException when the owner is not in a window
     */
    public static SwingDialog confirm(Component owner, String title, String text, String action, Runnable onConfirm) {
        SwingDialog dialog = new SwingDialog(owner).title(title).text(text).alert(true);
        return dialog.actions(
                new SwingButton("Cancel").onClick(dialog::close),
                new SwingButton(action).color(ButtonColor.ERROR).variant(ButtonVariant.CONTAINED).onClick(() -> {
                    dialog.close();
                    onConfirm.run();
                })).open();
    }

    @Override
    public SwingDialog title(String title) {
        titleText.text(title);
        return this;
    }

    @Override
    public String title() {
        return titleText.text();
    }

    @Override
    public SwingDialog text(String text) {
        bodyText.text(text);
        return this;
    }

    @Override
    public String text() {
        return bodyText.text();
    }

    @Override
    public SwingDialog content(JComponent content) {
        if (this.content != null) {
            body.remove(this.content);
        }
        this.content = content;
        if (content != null) {
            body.add(content, BorderLayout.CENTER);
        }
        return relayout();
    }

    @Override
    public SwingDialog actions(Button<?>... actions) {
        actionRow.removeAll();
        for (Button<?> action : actions) {
            actionRow.add(action.peer());
        }
        actionRow.setVisible(actions.length > 0);
        return relayout();
    }

    @Override
    public SwingDialog dividers(boolean dividers) {
        this.dividers = dividers;
        return relayout();
    }

    @Override
    public SwingDialog maxWidth(DialogWidth width) {
        this.maxWidth = Objects.requireNonNull(width, "width");
        return relayout();
    }

    @Override
    public SwingDialog fullWidth(boolean fullWidth) {
        this.fullWidth = fullWidth;
        return relayout();
    }

    @Override
    public SwingDialog fullScreen(boolean fullScreen) {
        this.fullScreen = fullScreen;
        return relayout();
    }

    @Override
    public SwingDialog modal(boolean modal) {
        this.modal = modal;
        overlay.setFocusCycleRoot(modal);
        return relayout();
    }

    @Override
    public SwingDialog alert(boolean alert) {
        this.alert = alert;
        return this;
    }

    @Override
    public SwingDialog dismissible(boolean dismissible) {
        this.dismissible = dismissible;
        return this;
    }

    @Override
    public SwingDialog initialFocus(JComponent component) {
        this.initialFocus = component;
        return this;
    }

    @Override
    public SwingDialog onClose(Consumer<DialogCloseReason> handler) {
        this.closeHandler = handler;
        return this;
    }

    @Override
    public SwingDialog open() {
        JRootPane root = SwingUtilities.getRootPane(owner);
        if (root == null) {
            throw new IllegalStateException("The owner of the dialog is not in a window");
        }
        if (open) {
            return this;
        }
        open = true;
        shield.setVisible(false);
        Window window = SwingUtilities.getWindowAncestor(root);
        previousFocus = window == null ? null : window.getMostRecentFocusOwner();

        JLayeredPane layers = root.getLayeredPane();
        if (overlay.getParent() != layers) {
            detach();
            layers.add(overlay, JLayeredPane.MODAL_LAYER, 0);
            layers.addComponentListener(windowResize);
        }
        layers.moveToFront(overlay);
        // Components created before a theme change keep their old colors until they are shown.
        Theme.refresh(overlay);
        fillWindow();
        fade.duration(animated() ? FADE_MILLIS : 0).show();
        overlay.validate();
        focusFirst();
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("focusOwner", focusGuard);
        return this;
    }

    @Override
    public void close() {
        if (!open) {
            return;
        }
        open = false;
        KeyboardFocusManager.getCurrentKeyboardFocusManager().removePropertyChangeListener("focusOwner", focusGuard);
        shield.setVisible(true);
        // A dialog above this one keeps the focus.
        if (previousFocus != null && isTopmost()) {
            previousFocus.requestFocusInWindow();
        }
        previousFocus = null;
        fade.duration(animated() ? FADE_MILLIS : 0).hide();
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    /**
     * Tests override this, because nothing is showing without a display.
     */
    boolean animated() {
        return overlay.isShowing();
    }

    Overlay overlay() {
        return overlay;
    }

    JComponent paper() {
        return paper;
    }

    JScrollPane scroll() {
        return scroll;
    }

    private void dismiss(DialogCloseReason reason) {
        if (!open || !dismissible) {
            return;
        }
        close();
        if (closeHandler != null) {
            closeHandler.accept(reason);
        }
    }

    private void detach() {
        Container layers = overlay.getParent();
        if (layers != null) {
            layers.removeComponentListener(windowResize);
            layers.remove(overlay);
            layers.repaint();
        }
    }

    private void fillWindow() {
        Container layers = overlay.getParent();
        if (layers != null) {
            overlay.setBounds(0, 0, layers.getWidth(), layers.getHeight());
            relayout();
        }
    }

    private SwingDialog relayout() {
        paper.revalidate();
        overlay.repaint();
        return this;
    }

    private boolean isTopmost() {
        Container layers = overlay.getParent();
        if (layers != null) {
            for (Component other : layers.getComponents()) { // front to back
                if (other == overlay) {
                    return true;
                }
                if (other instanceof Overlay above && above.blocks()) {
                    return false;
                }
            }
        }
        return true;
    }

    // ---- focus ----

    private void focusFirst() {
        Component first = initialFocus != null ? initialFocus
                : FOCUS_ORDER.getFirstComponent(overlay);
        // With nothing else to focus, the overlay takes the focus itself so that Escape works.
        overlay.setFocusable(modal || first == null);
        (first == null ? overlay : first).requestFocusInWindow();
    }

    /**
     * Brings the focus back when code moves it behind a modal dialog. Popups are in front of it.
     */
    private void keepFocus(PropertyChangeEvent e) {
        if (!modal || !(e.getNewValue() instanceof Component target)) {
            return;
        }
        boolean behind = false;
        for (Component layer : overlay.getParent().getComponents()) { // front to back
            if (layer == overlay) {
                behind = true;
            } else if (SwingUtilities.isDescendingFrom(target, layer)) {
                if (behind) {
                    focusFirst();
                }
                return;
            }
        }
    }

    /**
     * Covers the window and keeps the mouse and keyboard away from everything behind the dialog.
     */
    final class Overlay extends JComponent {

        private Overlay() {
            setFocusCycleRoot(true);
            setFocusTraversalPolicy(FOCUS_ORDER);
            addMouseListener(new MouseAdapter() {
                private boolean pressedOutside;

                @Override
                public void mousePressed(MouseEvent e) {
                    pressedOutside = !overPaper(e.getPoint());
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (pressedOutside && !overPaper(e.getPoint()) && SwingUtilities.isLeftMouseButton(e)) {
                        dismiss(DialogCloseReason.BACKDROP_CLICK);
                    }
                    pressedOutside = false;
                }
            });
        }

        private boolean blocks() {
            return modal && open;
        }

        private boolean overPaper(Point point) {
            return SwingUtilities.convertRectangle(paper.getParent(), paper.getBounds(), this).contains(point);
        }

        @Override
        public boolean contains(int x, int y) {
            return modal ? super.contains(x, y) : overPaper(new Point(x, y));
        }

        @Override
        public void doLayout() {
            shield.setBounds(0, 0, getWidth(), getHeight());
            fade.peer().setBounds(0, 0, getWidth(), getHeight());
        }

        @Override
        public boolean isOptimizedDrawingEnabled() {
            return false; // the shield overlaps the dialog
        }

        @Override
        protected boolean processKeyBinding(KeyStroke key, KeyEvent e, int condition, boolean pressed) {
            if (super.processKeyBinding(key, e, condition, pressed)) {
                return true;
            }
            // Swing first tries the "extended" key code, which may differ; the real one comes last.
            if (condition != WHEN_ANCESTOR_OF_FOCUSED_COMPONENT || key.getKeyCode() != e.getKeyCode()) {
                return false;
            }
            if (open && pressed && key.getModifiers() == 0 && handled(e)) {
                return true;
            }
            // Consumed here, the key never reaches shortcuts, menus or the default button of the page.
            return modal;
        }

        private boolean handled(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_ESCAPE -> dismiss(DialogCloseReason.ESCAPE_KEY);
                case KeyEvent.VK_ENTER -> {
                    if (!(e.getComponent() instanceof JButton button)) {
                        return false;
                    }
                    button.doClick(0);
                }
                case KeyEvent.VK_PAGE_DOWN -> scrollPage(1);
                case KeyEvent.VK_PAGE_UP -> scrollPage(-1);
                default -> {
                    return false;
                }
            }
            return true;
        }

        private void scrollPage(int direction) {
            JScrollBar bar = scroll.getVerticalScrollBar();
            bar.setValue(bar.getValue() + direction * bar.getBlockIncrement(direction));
        }

        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override
                    public AccessibleRole getAccessibleRole() {
                        return alert ? AccessibleRole.ALERT : AccessibleRole.DIALOG;
                    }

                    @Override
                    public String getAccessibleName() {
                        return title().isEmpty() ? text() : title();
                    }

                    @Override
                    public String getAccessibleDescription() {
                        return text();
                    }

                    @Override
                    public AccessibleStateSet getAccessibleStateSet() {
                        AccessibleStateSet states = super.getAccessibleStateSet();
                        if (modal) {
                            states.add(AccessibleState.MODAL);
                        }
                        return states;
                    }
                };
            }
            return accessibleContext;
        }
    }

    /**
     * Dims the window and places the dialog in its center.
     */
    private final class Backdrop extends JComponent {

        private Backdrop() {
            add(paper);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (modal) {
                g.setColor(BACKDROP);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        }

        @Override
        public void doLayout() {
            if (fullScreen) {
                paper.setBounds(0, 0, getWidth(), getHeight());
                return;
            }
            int room = Math.max(0, getWidth() - MARGIN * 2);
            int largest = Math.min(maxWidth.pixels(), room);
            int highest = Math.max(0, getHeight() - MARGIN * 2);
            int width = fullWidth ? largest : Math.min(largest, paper.naturalWidth());
            if (!fullWidth && paper.heightFor(width) > highest) {
                width = Math.min(largest, width + scroll.getVerticalScrollBar().getPreferredSize().width);
            }
            int height = Math.min(paper.heightFor(width), highest);
            paper.setBounds((getWidth() - width) / 2, (getHeight() - height) / 2, width, height);
        }
    }

    /**
     * The visible panel: title and actions keep their height, the scrolling content gets the rest.
     */
    private final class Paper extends JComponent {

        private int naturalWidth() {
            int inner = Math.max(titleText.naturalWidth(), Math.max(bodyText.naturalWidth(),
                    content == null ? 0 : content.getPreferredSize().width));
            int actions = actionRow.isVisible() ? actionRow.getPreferredSize().width + Theme.GAP * 2 : 0;
            return Math.max(MIN_WIDTH, Math.max(inner + PAD * 2, actions));
        }

        private int titleHeight(int width) {
            int height = titleText.heightFor(width - PAD * 2);
            return height == 0 ? 0 : height + Theme.PAD * 2;
        }

        private int actionsHeight() {
            return actionRow.isVisible() ? actionRow.getPreferredSize().height + Theme.GAP * 2 : 0;
        }

        private int heightFor(int width) {
            body.updateBorder();
            return titleHeight(width) + body.heightFor(width) + actionsHeight();
        }

        @Override
        public void doLayout() {
            int title = titleHeight(getWidth());
            int actions = actionsHeight();
            body.updateBorder();
            titleText.setBounds(PAD, Theme.PAD, getWidth() - PAD * 2, Math.max(0, title - Theme.PAD * 2));
            int room = Math.max(0, getHeight() - title - actions);
            // Decided here, because the scroll pane measures the text at its previous width.
            boolean scrolls = body.heightFor(getWidth()) > room;
            scroll.setVerticalScrollBarPolicy(scrolls ? JScrollPane.VERTICAL_SCROLLBAR_ALWAYS
                    : JScrollPane.VERTICAL_SCROLLBAR_NEVER);
            body.setSize(getWidth() - (scrolls ? scroll.getVerticalScrollBar().getPreferredSize().width : 0),
                    body.getHeight());
            scroll.setBounds(0, title, getWidth(), room);
            actionRow.setBounds(0, getHeight() - actions + Theme.GAP, getWidth(), actions - Theme.GAP);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                int arc = fullScreen ? 0 : 12;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.surface());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2.setColor(Theme.border());
                if (!fullScreen) {
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
                }
                if (dividers) {
                    Rectangle middle = scroll.getBounds();
                    g2.drawLine(0, middle.y, getWidth(), middle.y);
                    g2.drawLine(0, middle.y + middle.height - 1, getWidth(), middle.y + middle.height - 1);
                }
            } finally {
                g2.dispose();
            }
        }
    }

    /**
     * Text and content; as wide as the dialog, so only the height scrolls.
     */
    private final class Body extends JPanel implements Scrollable {

        private Body() {
            super(new BorderLayout(0, Theme.PAD));
            setOpaque(false);
            add(bodyText, BorderLayout.NORTH);
        }

        private void updateBorder() {
            int top = titleText.text().isEmpty() || dividers ? 20 : 0;
            if (getBorder() == null || getInsets().top != top) {
                setBorder(BorderFactory.createEmptyBorder(top, PAD, 20, PAD));
            }
        }

        private int heightFor(int width) {
            int text = bodyText.heightFor(width - PAD * 2);
            int below = content == null ? 0 : content.getPreferredSize().height;
            int gap = text > 0 && below > 0 ? Theme.PAD : 0;
            return getInsets().top + text + gap + below + getInsets().bottom;
        }

        @Override
        public Dimension getPreferredSize() {
            return getWidth() == 0 ? super.getPreferredSize() : new Dimension(getWidth(), heightFor(getWidth()));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(16, visible.height - 16);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            // Fills a full-screen dialog instead of floating at its top.
            return scroll.getViewport().getHeight() > getPreferredSize().height;
        }
    }
}
