package com.example.pms_java.Presentation.Components.Pagination;

import com.example.pms_java.Presentation.Components.Button.ButtonSize;
import com.example.pms_java.Presentation.Components.Button.ButtonVariant;
import com.example.pms_java.Presentation.Components.Button.SwingButton;
import com.example.pms_java.Presentation.Components.Icon.MaterialIcon;
import com.example.pms_java.Presentation.Components.Icon.SvgIcon;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.KeyboardFocusManager;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * @brief Default `Pagination` implementation built from `SwingButton`.
 */
public class SwingPagination implements Pagination<JPanel> {
    private static final int ELLIPSIS = 0;

    private final JPanel root = row();
    private final JPanel numbers = row();
    private final SwingButton previous = arrow(MaterialIcon.CHEVRON_LEFT, "Previous page");
    private final SwingButton next = arrow(MaterialIcon.CHEVRON_RIGHT, "Next page");

    private int count = 1;
    private int page = 1;
    private int boundaryCount = 2;
    private int siblingCount = 0;
    private boolean enabled = true;
    private Consumer<Integer> changeHandler;

    /**
     * @brief Creates a pagination with one page.
     */
    public SwingPagination() {
        previous.onClick(() -> choose(page - 1));
        next.onClick(() -> choose(page + 1));
        root.add(previous.peer());
        root.add(numbers);
        root.add(next.peer());
        rebuild();
    }

    @Override
    public SwingPagination count(int count) {
        requireNotNegative(count, "count");
        if (count != this.count) {
            this.count = count;
            page = clamp(page);
            rebuild();
        }
        return this;
    }

    @Override
    public int count() {
        return count;
    }

    @Override
    public SwingPagination page(int page) {
        if (page < 1) {
            throw new IllegalArgumentException("page must be at least 1");
        }
        int target = clamp(page);
        if (target != this.page) {
            this.page = target;
            rebuild();
        }
        return this;
    }

    @Override
    public int page() {
        return page;
    }

    @Override
    public SwingPagination boundaryCount(int count) {
        requireNotNegative(count, "boundaryCount");
        boundaryCount = count;
        rebuild();
        return this;
    }

    @Override
    public SwingPagination siblingCount(int count) {
        requireNotNegative(count, "siblingCount");
        siblingCount = count;
        rebuild();
        return this;
    }

    @Override
    public SwingPagination setEnabled(boolean enabled) {
        this.enabled = enabled;
        rebuild();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    @Override
    public SwingPagination onChange(Consumer<Integer> handler) {
        changeHandler = handler;
        return this;
    }

    @Override
    public JPanel peer() {
        return root;
    }

    private void choose(int target) {
        if (target == page) {
            return;
        }
        page(target);
        if (changeHandler != null) {
            changeHandler.accept(page);
        }
    }

    private int clamp(int page) {
        return Math.max(1, Math.min(page, count));
    }

    /**
     * Page numbers to show, with `ELLIPSIS` for a gap. A gap of one page shows that page instead.
     */
    private List<Integer> items() {
        int siblingsStart = Math.max(Math.min(page - siblingCount, count - boundaryCount - siblingCount * 2 - 1),
                boundaryCount + 2);
        int siblingsEnd = Math.min(Math.max(page + siblingCount, boundaryCount + siblingCount * 2 + 2),
                count - boundaryCount - 1);
        int endStart = Math.max(count - boundaryCount + 1, boundaryCount + 1);

        List<Integer> items = new ArrayList<>();
        addRange(items, 1, Math.min(boundaryCount, count));
        if (siblingsStart > boundaryCount + 2) {
            items.add(ELLIPSIS);
        } else if (boundaryCount + 1 < count - boundaryCount) {
            items.add(boundaryCount + 1);
        }
        addRange(items, siblingsStart, siblingsEnd);
        if (siblingsEnd < count - boundaryCount - 1) {
            items.add(ELLIPSIS);
        } else if (count - boundaryCount > boundaryCount) {
            items.add(count - boundaryCount);
        }
        addRange(items, endStart, count);
        return items;
    }

    private static void addRange(List<Integer> items, int from, int to) {
        for (int i = from; i <= to; i++) {
            items.add(i);
        }
    }

    private void rebuild() {
        Component focusOwner = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        boolean focused = focusOwner != null && focusOwner.getParent() == numbers;
        numbers.removeAll();
        // Equal widths keep the arrows still while the user clicks through the pages.
        Dimension slot = numberButton(count).peer().getPreferredSize();
        for (int item : items()) {
            if (item == ELLIPSIS) {
                numbers.add(sized(new JLabel("\u2026", SwingConstants.CENTER), slot));
                continue;
            }
            SwingButton button = numberButton(item);
            numbers.add(sized(button.peer(), slot));
            if (focused && item == page) {
                button.peer().requestFocusInWindow();
            }
        }
        previous.setEnabled(enabled && page > 1);
        next.setEnabled(enabled && page < count);
        root.revalidate();
        root.repaint();
    }

    private SwingButton numberButton(int number) {
        boolean current = number == page;
        SwingButton button = new SwingButton(String.valueOf(number)).size(ButtonSize.SMALL)
                .variant(current ? ButtonVariant.CONTAINED : ButtonVariant.TEXT)
                .setEnabled(enabled)
                .onClick(() -> choose(number));
        button.peer().getAccessibleContext().setAccessibleName(
                current ? "Page " + number + ", current page" : "Go to page " + number);
        return button;
    }

    private static JComponent sized(JComponent component, Dimension size) {
        component.setPreferredSize(size);
        component.setMaximumSize(size);
        return component;
    }

    private static SwingButton arrow(MaterialIcon icon, String name) {
        SwingButton button = new SwingButton("").size(ButtonSize.SMALL).startIcon(new SvgIcon(icon).fontSize(18));
        button.peer().setToolTipText(name);
        button.peer().getAccessibleContext().setAccessibleName(name);
        return button;
    }

    private static JPanel row() {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        return row;
    }

    private static void requireNotNegative(int value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " cannot be negative");
        }
    }
}
