package com.example.pms_java.Presentation.Components.Layout;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * @brief Swing implementation of `Grid`.
 */
public final class SwingGrid implements Grid<JPanel> {
    private final Panel peer = new Panel();
    private int columns = 12;
    private int rowGap;
    private int columnGap;
    private Align align = Align.STRETCH;

    @Override
    public SwingGrid add(JComponent child) {
        return add(child, GridSize.grow());
    }

    @Override
    public SwingGrid add(JComponent child, int span) {
        return add(child, GridSize.of(span));
    }

    @Override
    public SwingGrid add(JComponent child, GridSize size) {
        peer.add(child, Objects.requireNonNull(size, "size"));
        return this;
    }

    @Override
    public SwingGrid columns(int columns) {
        if (columns < 1) {
            throw new IllegalArgumentException("columns must be at least 1");
        }
        this.columns = columns;
        peer.changed();
        return this;
    }

    @Override
    public int columns() {
        return columns;
    }

    @Override
    public SwingGrid gap(int pixels) {
        return gap(pixels, pixels);
    }

    @Override
    public SwingGrid gap(int rows, int columns) {
        LayoutPanel.requireNotNegative(rows, "row gap");
        LayoutPanel.requireNotNegative(columns, "column gap");
        rowGap = rows;
        columnGap = columns;
        peer.changed();
        return this;
    }

    @Override
    public int rowGap() {
        return rowGap;
    }

    @Override
    public int columnGap() {
        return columnGap;
    }

    @Override
    public SwingGrid align(Align align) {
        this.align = Objects.requireNonNull(align, "align");
        peer.changed();
        return this;
    }

    @Override
    public Align align() {
        return align;
    }

    @Override
    public JPanel peer() {
        return peer;
    }

    /**
     * One row: how many columns are taken, how many items grow, and how many pixels items of natural width need.
     */
    private static final class Row {
        private final List<Component> items = new ArrayList<>();
        private int columns;
        private int growing;
        private int pixels;
    }

    private final class Panel extends LayoutPanel {
        private final Map<Component, GridSize> sizes = new HashMap<>();

        @Override
        public void addLayoutComponent(Component child, Object constraints) {
            sizes.put(child, constraints instanceof GridSize size ? size : GridSize.grow());
            super.addLayoutComponent(child, constraints);
        }

        @Override
        public void removeLayoutComponent(Component child) {
            sizes.remove(child);
            super.removeLayoutComponent(child);
        }

        private int sizeOf(Component child, int width) {
            return Math.min(columns, sizes.get(child).at(width));
        }

        /**
         * Space an item of natural width takes, with the gap after it.
         */
        private int naturalSlot(Component child, int width) {
            return Math.min(width, child.getPreferredSize().width) + columnGap;
        }

        private List<Row> rows(int width) {
            List<Row> rows = new ArrayList<>();
            // With one more gap at the end, every column is as wide as the next.
            long total = (long) width + columnGap;
            Row row = null;
            for (Component child : visibleChildren()) {
                int size = sizeOf(child, width);
                // A growing item needs at least one column.
                int span = size == GridSize.AUTO ? 0 : Math.max(1, size);
                int pixels = size == GridSize.AUTO ? naturalSlot(child, width) : 0;
                if (row == null || (row.columns + row.growing + span) * total
                        > (total - row.pixels - pixels) * columns) {
                    row = new Row();
                    rows.add(row);
                }
                row.items.add(child);
                row.pixels += pixels;
                if (size == GridSize.GROW) {
                    row.growing++;
                } else {
                    row.columns += span;
                }
            }
            return rows;
        }

        /**
         * Returns the left edges of the items in a row, and the end of the last one with its gap.
         */
        private int[] edges(Row row, int width) {
            long total = (long) width + columnGap;
            double free = total - row.pixels - (double) (row.columns * total) / columns;
            int[] edges = new int[row.items.size() + 1];
            long taken = 0;
            double pixels = 0;
            for (int i = 0; i < row.items.size(); i++) {
                int size = sizeOf(row.items.get(i), width);
                switch (size) {
                    case GridSize.AUTO -> pixels += naturalSlot(row.items.get(i), width);
                    case GridSize.GROW -> pixels += free / row.growing;
                    default -> taken += size;
                }
                // Rounded from the left edge of the grid, so that columns line up across rows.
                edges[i + 1] = (int) Math.round((double) (taken * total) / columns + pixels);
            }
            return edges;
        }

        private int[] widths(int[] edges) {
            int[] widths = new int[edges.length - 1];
            for (int i = 0; i < widths.length; i++) {
                widths[i] = Math.max(0, edges[i + 1] - edges[i] - columnGap);
            }
            return widths;
        }

        /**
         * Narrowest width at which every item has its natural width, with the sizes for narrow grids.
         */
        private int naturalWidth() {
            int widest = 0;
            int rowColumns = 0;
            int rowWidth = 0;
            for (Component child : visibleChildren()) {
                int size = sizeOf(child, 0);
                int natural = child.getPreferredSize().width;
                int span = size == GridSize.AUTO ? 0 : Math.max(1, size);
                if (rowColumns + span > columns) {
                    rowColumns = 0;
                    rowWidth = 0;
                }
                rowColumns += span;
                rowWidth += natural + (rowWidth > 0 ? columnGap : 0);
                widest = Math.max(widest, rowWidth);
                if (size > 0) {
                    widest = Math.max(widest, (int) Math.ceil((natural + columnGap) * (double) columns / size)
                            - columnGap);
                }
            }
            return widest;
        }

        @Override
        Dimension measure(int width) {
            int natural = naturalWidth();
            int used = width > 0 ? width : natural;
            int height = 0;
            for (Row row : rows(used)) {
                int[] widths = widths(edges(row, used));
                int highest = 0;
                for (int i = 0; i < widths.length; i++) {
                    Component child = row.items.get(i);
                    highest = Math.max(highest,
                            width > 0 ? heightAt(child, widths[i]) : child.getPreferredSize().height);
                }
                height += highest + (height > 0 ? rowGap : 0);
            }
            return new Dimension(natural, height);
        }

        @Override
        Dimension minimum(int width) {
            int widest = visibleChildren().stream().mapToInt(child -> child.getMinimumSize().width).max().orElse(0);
            return new Dimension(widest, measure(width).height);
        }

        @Override
        void arrange(Rectangle area) {
            int y = area.y;
            for (Row row : rows(area.width)) {
                int[] edges = edges(row, area.width);
                int[] widths = widths(edges);
                int[] heights = new int[widths.length];
                int highest = 0;
                for (int i = 0; i < widths.length; i++) {
                    heights[i] = heightAt(row.items.get(i), widths[i]);
                    highest = Math.max(highest, heights[i]);
                }
                for (int i = 0; i < widths.length; i++) {
                    Component child = row.items.get(i);
                    int height = align == Align.STRETCH ? Math.min(highest, child.getMaximumSize().height) : heights[i];
                    child.setBounds(area.x + edges[i], y + align.offset(highest, height), widths[i], height);
                }
                y += highest + rowGap;
            }
        }
    }
}
