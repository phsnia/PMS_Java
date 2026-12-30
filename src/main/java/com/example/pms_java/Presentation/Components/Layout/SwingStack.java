package com.example.pms_java.Presentation.Components.Layout;

import com.example.pms_java.Presentation.Components.Core.Theme;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * @brief Swing implementation of `Stack`.
 */
public final class SwingStack implements Stack<JPanel> {
    private static final Object GROW = new Object();

    private final boolean row;
    private final Panel peer = new Panel();
    private int gap;
    private Align align = Align.STRETCH;
    private Justify justify = Justify.START;
    private boolean dividers;

    private SwingStack(boolean row) {
        this.row = row;
    }

    /**
     * @brief Creates an empty stack that places its children below each other.
     */
    public static SwingStack column() {
        return new SwingStack(false);
    }

    /**
     * @brief Creates an empty stack that places its children beside each other.
     */
    public static SwingStack row() {
        return new SwingStack(true);
    }

    @Override
    public SwingStack add(JComponent... children) {
        for (JComponent child : children) {
            peer.add(child);
        }
        return this;
    }

    @Override
    public SwingStack grow(JComponent child) {
        peer.add(child, GROW);
        return this;
    }

    @Override
    public SwingStack gap(int pixels) {
        gap = LayoutPanel.requireNotNegative(pixels, "gap");
        peer.changed();
        return this;
    }

    @Override
    public int gap() {
        return gap;
    }

    @Override
    public SwingStack align(Align align) {
        this.align = Objects.requireNonNull(align, "align");
        peer.changed();
        return this;
    }

    @Override
    public Align align() {
        return align;
    }

    @Override
    public SwingStack justify(Justify justify) {
        this.justify = Objects.requireNonNull(justify, "justify");
        peer.changed();
        return this;
    }

    @Override
    public Justify justify() {
        return justify;
    }

    @Override
    public SwingStack dividers(boolean dividers) {
        this.dividers = dividers;
        peer.changed();
        return this;
    }

    @Override
    public boolean dividers() {
        return dividers;
    }

    @Override
    public JPanel peer() {
        return peer;
    }

    private final class Panel extends LayoutPanel {
        private final Set<Component> growing = new HashSet<>();

        /**
         * Space between two children; a line needs at least its own pixel.
         */
        private int spacing() {
            return dividers ? Math.max(1, gap) : gap;
        }

        private int spacings(List<Component> children) {
            return spacing() * Math.max(0, children.size() - 1);
        }

        @Override
        public void addLayoutComponent(Component child, Object constraints) {
            if (constraints == GROW) {
                growing.add(child);
            }
            super.addLayoutComponent(child, constraints);
        }

        @Override
        public void removeLayoutComponent(Component child) {
            growing.remove(child);
            super.removeLayoutComponent(child);
        }

        @Override
        Dimension measure(int width) {
            List<Component> children = visibleChildren();
            int[] widths = row && width > 0 ? lengths(children, width) : null;
            int along = spacings(children);
            int naturalWidth = 0;
            int height = 0;
            for (int i = 0; i < children.size(); i++) {
                Component child = children.get(i);
                Dimension natural = child.getPreferredSize();
                int childWidth = width <= 0 ? natural.width : row ? widths[i] : widthInColumn(child, natural, width);
                int childHeight = childWidth == child.getWidth() || width <= 0 ? natural.height
                        : heightAt(child, childWidth);
                naturalWidth = row ? naturalWidth + natural.width : Math.max(naturalWidth, natural.width);
                height = row ? Math.max(height, childHeight) : height + childHeight;
            }
            return row ? new Dimension(naturalWidth + along, height) : new Dimension(naturalWidth, height + along);
        }

        @Override
        Dimension minimum(int width) {
            List<Component> children = visibleChildren();
            int along = spacings(children);
            int across = 0;
            for (Component child : children) {
                Dimension size = child.getMinimumSize();
                along += row ? size.width : size.height;
                across = Math.max(across, row ? size.height : size.width);
            }
            return row ? new Dimension(along, across) : new Dimension(across, along);
        }

        private int widthInColumn(Component child, Dimension natural, int width) {
            return Math.min(width, align == Align.STRETCH ? child.getMaximumSize().width : natural.width);
        }

        /**
         * Divides the space along the stack: growing children share what remains, and all give up space when it is short.
         */
        private int[] lengths(List<Component> children, int available) {
            int[] lengths = new int[children.size()];
            int[] weights = new int[children.size()];
            int free = available - spacings(children);
            for (int i = 0; i < lengths.length; i++) {
                Dimension size = children.get(i).getPreferredSize();
                lengths[i] = row ? size.width : size.height;
                free -= lengths[i];
            }
            for (int i = 0; i < lengths.length; i++) {
                Component child = children.get(i);
                if (free > 0) {
                    weights[i] = growing.contains(child) ? 1 : 0;
                } else if (free < 0) {
                    Dimension least = child.getMinimumSize();
                    weights[i] = Math.max(0, lengths[i] - (row ? least.width : least.height));
                }
            }
            long total = 0;
            for (int weight : weights) {
                total += weight;
            }
            if (total == 0) {
                return lengths;
            }
            long change = Math.max(free, free < 0 ? -total : free);
            long seen = 0;
            for (int i = 0; i < lengths.length; i++) {
                // Differences of rounded sums, so that no pixel is lost.
                long before = change * seen / total;
                seen += weights[i];
                lengths[i] += (int) (change * seen / total - before);
            }
            return lengths;
        }

        @Override
        void arrange(Rectangle area) {
            List<Component> children = visibleChildren();
            int[] across = new int[children.size()];
            if (!row) {
                // The width decides the height of wrapped text, so it comes first.
                for (int i = 0; i < across.length; i++) {
                    Component child = children.get(i);
                    across[i] = widthInColumn(child, child.getPreferredSize(), area.width);
                    heightAt(child, across[i]);
                }
            }
            int[] lengths = lengths(children, row ? area.width : area.height);
            int free = (row ? area.width : area.height) - spacings(children);
            for (int length : lengths) {
                free -= length;
            }
            free = Math.max(0, free);
            int position = switch (justify) {
                case START, SPACE_BETWEEN -> 0;
                case CENTER -> free / 2;
                case END -> free;
            };
            int spread = justify == Justify.SPACE_BETWEEN ? free : 0;
            int gaps = Math.max(1, children.size() - 1);
            for (int i = 0; i < children.size(); i++) {
                Component child = children.get(i);
                int offset = position + (int) ((long) spread * i / gaps);
                if (row) {
                    int natural = heightAt(child, lengths[i]);
                    int height = Math.min(area.height,
                            align == Align.STRETCH ? child.getMaximumSize().height : natural);
                    child.setBounds(area.x + offset, area.y + align.offset(area.height, height), lengths[i], height);
                } else {
                    child.setBounds(area.x + align.offset(area.width, across[i]), area.y + offset,
                            across[i], lengths[i]);
                }
                position += lengths[i] + spacing();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (!dividers) {
                return;
            }
            g.setColor(Theme.border());
            List<Component> children = visibleChildren();
            Rectangle inside = new Rectangle(getInsets().left, getInsets().top,
                    getWidth() - getInsets().left - getInsets().right,
                    getHeight() - getInsets().top - getInsets().bottom);
            for (int i = 1; i < children.size(); i++) {
                Rectangle before = children.get(i - 1).getBounds();
                Rectangle after = children.get(i).getBounds();
                if (row) {
                    g.fillRect((before.x + before.width + after.x) / 2, inside.y, 1, inside.height);
                } else {
                    g.fillRect(inside.x, (before.y + before.height + after.y) / 2, inside.width, 1);
                }
            }
        }
    }
}
