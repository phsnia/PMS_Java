package com.example.pms_java.Presentation.Components.Feedback.Dialog;

import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static javax.swing.SwingUtilities.getDeepestComponentAt;
import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/**
 * Uses a root pane without a window, so everything but the real focus can be tested without a display.
 */
class SwingDialogTest {
    private final JRootPane root = new JRootPane();
    private final JButton behind = new JButton("Behind");

    @AfterEach
    void resetTheme() throws Exception {
        invokeAndWait(ThemeManager::reset);
    }

    @Test
    void opensAndClosesRepeatedly() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Delete?");
            assertThat(dialog.isOpen()).isFalse();
            dialog.close();
            for (int i = 0; i < 2; i++) {
                dialog.open().open();
                assertThat(dialog.isOpen()).isTrue();
                assertThat(root.getLayeredPane().getComponents()).containsOnlyOnce(dialog.overlay());
                dialog.close();
                dialog.close();
                assertThat(dialog.isOpen()).isFalse();
                assertThat(root.getLayeredPane().getComponents()).doesNotContain(dialog.overlay());
            }
            SwingDialog lost = new SwingDialog(new JPanel());
            assertThatIllegalStateException().isThrownBy(lost::open);
            assertThat(lost.isOpen()).isFalse();
        });
    }

    @Test
    void widthFollowsTheContentUpToTheMaximum() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Hi").open();
            window(1400, 700);
            assertThat(dialog.paper().getWidth()).isEqualTo(280);

            JPanel wide = new JPanel();
            wide.setPreferredSize(new Dimension(3000, 50));
            dialog.content(wide);
            assertThat(widthOf(dialog)).isEqualTo(600);
            assertThat(widthOf(dialog.maxWidth(DialogWidth.XS))).isEqualTo(444);
            assertThat(widthOf(dialog.maxWidth(DialogWidth.LG))).isEqualTo(1200);
            assertThat(widthOf(dialog.maxWidth(DialogWidth.NONE))).as("keeps the margin").isEqualTo(1400 - 64);
            assertThat(widthOf(dialog.content(null).maxWidth(DialogWidth.MD).fullWidth(true))).isEqualTo(900);

            window(500, 400);
            assertThat(widthOf(dialog)).isEqualTo(500 - 64);
            assertThat(dialog.paper().getX()).as("centered").isEqualTo(32);

            dialog.fullScreen(true);
            layOut();
            assertThat(dialog.paper().getSize()).isEqualTo(new Dimension(500, 400));
        });
    }

    @Test
    void onlyLongContentScrolls() throws Exception {
        invokeAndWait(() -> {
            JPanel high = new JPanel();
            high.setPreferredSize(new Dimension(100, 2000));
            SwingButton ok = new SwingButton("OK");
            SwingDialog dialog = dialog().title("Terms").text("Please read").content(high).actions(ok).open();
            window(800, 500);
            assertThat(dialog.paper().getHeight()).isEqualTo(500 - 64);
            assertThat(dialog.scroll().getVerticalScrollBar().isVisible()).isTrue();
            assertThat(dialog.paper().getWidth()).as("room for the scroll bar")
                    .isEqualTo(280 + dialog.scroll().getVerticalScrollBar().getPreferredSize().width);
            Component title = dialog.paper().getComponent(0);
            assertThat(title.getY() + title.getHeight()).isLessThanOrEqualTo(dialog.scroll().getY());
            Container row = ok.peer().getParent();
            assertThat(row.getY()).isGreaterThanOrEqualTo(dialog.scroll().getY() + dialog.scroll().getHeight());
            assertThat(row.getY() + ok.peer().getY() + ok.peer().getHeight())
                    .isLessThanOrEqualTo(dialog.paper().getHeight());

            press(dialog, ok.peer(), KeyEvent.VK_PAGE_DOWN, 0);
            assertThat(dialog.scroll().getVerticalScrollBar().getValue()).isPositive();

            high.setPreferredSize(new Dimension(100, 20));
            dialog.content(high);
            layOut();
            assertThat(dialog.scroll().getVerticalScrollBar().isVisible()).isFalse();
        });
    }

    @Test
    void longTextWrapsAndIsShownCompletely() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().text("This cannot be undone. ".repeat(30)).open();
            window(800, 700);
            JComponent body = (JComponent) dialog.scroll().getViewport().getView();
            assertThat(dialog.paper().getWidth()).isEqualTo(600);
            assertThat(body.getHeight()).isLessThanOrEqualTo(dialog.scroll().getViewport().getHeight());
            assertThat(body.getComponent(0).getHeight()).isGreaterThan(50);
        });
    }

    @Test
    void theUserDismissesWithEscapeOrAClickOutside() throws Exception {
        invokeAndWait(() -> {
            List<DialogCloseReason> reasons = new ArrayList<>();
            SwingDialog dialog = dialog().title("Hi").onClose(reasons::add).open();
            window(800, 600);

            click(dialog, 400, 300, 5, 5);
            click(dialog, 5, 5, 400, 300);
            assertThat(dialog.isOpen()).as("drags that start or end inside").isTrue();
            click(dialog, 5, 5, 5, 5);
            assertThat(dialog.isOpen()).isFalse();

            dialog.open();
            press(dialog, dialog.overlay(), KeyEvent.VK_ESCAPE, 0);
            assertThat(dialog.isOpen()).isFalse();
            assertThat(reasons).containsExactly(DialogCloseReason.BACKDROP_CLICK, DialogCloseReason.ESCAPE_KEY);

            dialog.dismissible(false).open();
            click(dialog, 5, 5, 5, 5);
            press(dialog, dialog.overlay(), KeyEvent.VK_ESCAPE, 0);
            assertThat(dialog.isOpen()).isTrue();
            dialog.close();
            assertThat(reasons).as("close() does not report").hasSize(2);
        });
    }

    @Test
    void modalDialogsKeepTheMouseAndShortcutsAwayFromThePage() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Hi");
            window(800, 600);
            assertThat(atButtonBehind()).isSameAs(behind);
            dialog.open();
            layOut();
            assertThat(atButtonBehind()).isNotSameAs(behind);
            assertThat(dialog.overlay().isFocusable()).as("Tab cycles only inside a focusable root").isTrue();
            assertThat(press(dialog, dialog.overlay(), KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK)).isTrue();

            dialog.close();
            dialog.modal(false).open();
            layOut();
            assertThat(atButtonBehind()).isSameAs(behind);
            assertThat(getDeepestComponentAt(root.getLayeredPane(), 400, 300)).isNotSameAs(root.getContentPane());
            assertThat(press(dialog, dialog.overlay(), KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK)).isFalse();
        });
    }

    @Test
    void anExtendedKeyCodeDoesNotHideTheRealKey() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Hi").open();
            KeyEvent escape = new KeyEvent(dialog.overlay(), KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_ESCAPE, '\u001b');
            assertThat(dialog.overlay().processKeyBinding(KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), escape,
                    JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT, true)).isFalse();
            assertThat(dialog.isOpen()).isTrue();
        });
    }

    @Test
    void enterPressesTheFocusedAction() throws Exception {
        invokeAndWait(() -> {
            AtomicInteger clicks = new AtomicInteger();
            SwingButton ok = new SwingButton("OK").onClick(clicks::incrementAndGet);
            JTextField field = new JTextField();
            SwingDialog dialog = dialog().content(field).actions(ok).open();
            press(dialog, ok.peer(), KeyEvent.VK_ENTER, 0);
            press(dialog, field, KeyEvent.VK_ENTER, 0);
            assertThat(clicks).hasValue(1);
        });
    }

    @Test
    void theTopmostDialogIsInFront() throws Exception {
        invokeAndWait(() -> {
            SwingDialog first = dialog().title("First").open();
            SwingDialog second = dialog().title("Second").open();
            window(800, 600);
            assertThat(getDeepestComponentAt(root.getLayeredPane(), 5, 5)).isIn(descendants(second.overlay()));
            press(second, second.overlay(), KeyEvent.VK_ESCAPE, 0);
            assertThat(second.isOpen()).isFalse();
            assertThat(first.isOpen()).isTrue();
            assertThat(getDeepestComponentAt(root.getLayeredPane(), 5, 5)).isIn(descendants(first.overlay()));
        });
    }

    @Test
    void aClosingDialogIgnoresInputAndCanBeReopened() throws Exception {
        SwingDialog[] dialog = new SwingDialog[1];
        SwingButton ok = new SwingButton("OK");
        invokeAndWait(() -> {
            dialog[0] = new SwingDialog(root) {
                @Override
                boolean animated() {
                    return true;
                }
            };
            page();
            dialog[0].title("Hi").actions(ok).open();
            window(800, 600);
        });
        Thread.sleep(400);
        invokeAndWait(() -> {
            java.awt.Point at = javax.swing.SwingUtilities.convertPoint(ok.peer(), 5, 5, root.getLayeredPane());
            assertThat(getDeepestComponentAt(root.getLayeredPane(), at.x, at.y)).isSameAs(ok.peer());
            dialog[0].close();
            assertThat(getDeepestComponentAt(root.getLayeredPane(), at.x, at.y)).isNotSameAs(ok.peer());
            assertThat(root.getLayeredPane().getComponents()).as("fading out").contains(dialog[0].overlay());
            dialog[0].open();
        });
        Thread.sleep(400);
        invokeAndWait(() -> {
            assertThat(dialog[0].isOpen()).isTrue();
            assertThat(root.getLayeredPane().getComponents()).contains(dialog[0].overlay());
            dialog[0].close();
        });
        Thread.sleep(400);
        invokeAndWait(() -> assertThat(root.getLayeredPane().getComponents())
                .doesNotContain(dialog[0].overlay()));
    }

    @Test
    void describesItselfToAssistiveTechnology() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Delete this order?").text("This cannot be undone.");
            AccessibleContext context = dialog.overlay().getAccessibleContext();
            assertThat(context.getAccessibleRole()).isEqualTo(AccessibleRole.DIALOG);
            assertThat(context.getAccessibleName()).isEqualTo("Delete this order?");
            assertThat(context.getAccessibleDescription()).isEqualTo("This cannot be undone.");
            assertThat(context.getAccessibleStateSet().contains(AccessibleState.MODAL)).isTrue();
            dialog.alert(true).modal(false);
            assertThat(context.getAccessibleRole()).isEqualTo(AccessibleRole.ALERT);
            assertThat(context.getAccessibleStateSet().contains(AccessibleState.MODAL)).isFalse();
        });
    }

    @Test
    void followsTheTheme() throws Exception {
        invokeAndWait(() -> {
            SwingDialog dialog = dialog().title("Hi").open();
            window(800, 600);
            for (String theme : List.of("ant", "tokyo-night")) {
                ThemeManager.setTheme(theme);
                BufferedImage image = new BufferedImage(800, 600, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = image.createGraphics();
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, 800, 600);
                dialog.overlay().paint(g);
                g.dispose();
                assertThat(new Color(image.getRGB(5, 5)).getRed()).as("dimmed").isBetween(120, 135);
                int x = dialog.paper().getX() + 10;
                int y = dialog.paper().getY() + dialog.paper().getHeight() - 10;
                assertThat(new Color(image.getRGB(x, y))).isEqualTo(Theme.surface());
            }
        });
    }

    private SwingDialog dialog() {
        page();
        return new SwingDialog(root);
    }

    private void page() {
        if (behind.getParent() == null) {
            root.getContentPane().setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
            root.getContentPane().add(behind);
        }
    }

    private Component atButtonBehind() {
        return getDeepestComponentAt(root.getLayeredPane(), behind.getX() + 5, behind.getY() + 5);
    }

    private int widthOf(SwingDialog dialog) {
        layOut();
        return dialog.paper().getWidth();
    }

    private void window(int width, int height) {
        root.setSize(width, height);
        layOut();
        for (Component layer : root.getLayeredPane().getComponents()) {
            if (layer instanceof SwingDialog.Overlay) {
                layer.setSize(width, height); // the resize event arrives later
            }
        }
        layOut();
    }

    /**
     * Nothing is validated without a window, so the layout is run by hand, twice for scroll bars.
     */
    private void layOut() {
        for (int i = 0; i < 2; i++) {
            descendants(root).forEach(Component::doLayout);
        }
    }

    private static List<Component> descendants(Container parent) {
        List<Component> all = new ArrayList<>(List.of(parent));
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i) instanceof Container container) {
                all.addAll(List.of(container.getComponents()));
            }
        }
        return all;
    }

    private static boolean press(SwingDialog dialog, Component focused, int code, int modifiers) {
        KeyEvent event = new KeyEvent(focused, KeyEvent.KEY_PRESSED, 0, modifiers, code, KeyEvent.CHAR_UNDEFINED);
        return dialog.overlay().processKeyBinding(KeyStroke.getKeyStroke(code, modifiers), event,
                JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT, true);
    }

    private static void click(SwingDialog dialog, int fromX, int fromY, int toX, int toY) {
        mouse(dialog, MouseEvent.MOUSE_PRESSED, fromX, fromY);
        mouse(dialog, MouseEvent.MOUSE_RELEASED, toX, toY);
    }

    private static void mouse(SwingDialog dialog, int id, int x, int y) {
        dialog.overlay().dispatchEvent(new MouseEvent(dialog.overlay(), id, 0, InputEvent.BUTTON1_DOWN_MASK,
                x, y, 1, false, MouseEvent.BUTTON1));
    }
}
