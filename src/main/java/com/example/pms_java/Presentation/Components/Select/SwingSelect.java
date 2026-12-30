package com.example.pms_java.Presentation.Components.Select;

import com.example.pms_java.Presentation.Components.Core.PlainMenuItem;
import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Window;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.event.HierarchyBoundsAdapter;
import java.awt.event.HierarchyBoundsListener;
import java.awt.event.HierarchyEvent;
import java.awt.event.HierarchyListener;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;

/**
 * @brief Default `Select` implementation backed by a custom-painted `JButton` and a `JPopupMenu`.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingSelect implements Select<JButton> {

    private record Option(String value, String label) {
    }

    private final StyledSelect toggle;
    private final JPopupMenu popup = new JPopupMenu();
    private final List<Option> options = new ArrayList<>();
    private final Set<String> selected = new LinkedHashSet<>();

    private String label = "";
    private String placeholder = "";
    private boolean required;
    private SelectVariant variant = SelectVariant.OUTLINED;
    private SelectSize size = SelectSize.MEDIUM;
    private boolean autoWidth;
    private String error;
    private boolean enabled = true;
    private boolean open;
    private boolean multiple;
    private Runnable openHandler;
    private Runnable closeHandler;
    private Consumer<List<String>> changeHandler;
    private Window trackedWindow;
    private boolean geometryListenersAttached;

    private final ComponentListener geometryListener = new ComponentAdapter() {
        @Override
        public void componentResized(ComponentEvent e) {
            close();
        }

        @Override
        public void componentMoved(ComponentEvent e) {
            close();
        }

        @Override
        public void componentHidden(ComponentEvent e) {
            close();
        }
    };
    private final HierarchyBoundsListener hierarchyBoundsListener = new HierarchyBoundsAdapter() {
        @Override
        public void ancestorMoved(HierarchyEvent e) {
            close();
        }

        @Override
        public void ancestorResized(HierarchyEvent e) {
            close();
        }
    };
    private final HierarchyListener hierarchyListener = e -> {
        if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0
                && !e.getComponent().isShowing()) {
            close();
        }
    };

    /**
     * @brief Creates a select without options.
     */
    public SwingSelect() {
        this(new String[0]);
    }

    /**
     * @brief Creates a select whose option values are also the labels.
     */
    public SwingSelect(String... values) {
        toggle = new StyledSelect();
        toggle.setFont(fontFor(size));
        toggle.addActionListener(e -> {
            if (!enabled) {
                return;
            }
            if (open) {
                close();
            } else {
                showPopup();
            }
        });
        popup.addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {
            }

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                setOpenState(false);
            }

            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                setOpenState(false);
            }
        });
        options(values);
        sync();
    }

    @Override
    public SwingSelect options(String... values) {
        options.clear();
        if (values != null) {
            for (String value : values) {
                addOption(value, value);
            }
        }
        pruneSelection();
        rebuildPopup();
        sync();
        return this;
    }

    @Override
    public SwingSelect option(String value, String label) {
        Objects.requireNonNull(value, "value");
        String text = label == null ? value : label;
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).value().equals(value)) {
                options.set(i, new Option(value, text));
                rebuildPopup();
                sync();
                return this;
            }
        }
        options.add(new Option(value, text));
        rebuildPopup();
        sync();
        return this;
    }

    @Override
    public SwingSelect clearOptions() {
        if (open) {
            close();
        }
        options.clear();
        selected.clear();
        rebuildPopup();
        sync();
        return this;
    }

    @Override
    public int optionCount() {
        return options.size();
    }

    @Override
    public SwingSelect value(String value) {
        selected.clear();
        if (value != null && hasOption(value)) {
            selected.add(value);
        }
        afterProgrammaticSelection();
        return this;
    }

    @Override
    public String selected() {
        List<String> values = selectedValues();
        return values.isEmpty() ? null : values.get(0);
    }

    @Override
    public SwingSelect values(String... values) {
        selected.clear();
        if (values != null) {
            for (String value : values) {
                if (value != null && hasOption(value)) {
                    selected.add(value);
                    if (!multiple) {
                        break;
                    }
                }
            }
        }
        afterProgrammaticSelection();
        return this;
    }

    @Override
    public List<String> selectedValues() {
        List<String> result = new ArrayList<>();
        for (Option option : options) {
            if (selected.contains(option.value())) {
                result.add(option.value());
            }
        }
        return List.copyOf(result);
    }

    @Override
    public SwingSelect multiple(boolean multiple) {
        if (this.multiple == multiple) {
            return this;
        }
        if (open) {
            close();
        }
        this.multiple = multiple;
        if (!multiple && selected.size() > 1) {
            String keep = selectedValues().get(0);
            selected.clear();
            selected.add(keep);
        }
        rebuildPopup();
        sync();
        return this;
    }

    @Override
    public boolean isMultiple() {
        return multiple;
    }

    @Override
    public SwingSelect label(String label) {
        this.label = label == null ? "" : label;
        sync();
        return this;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public SwingSelect placeholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        sync();
        return this;
    }

    @Override
    public String placeholder() {
        return placeholder;
    }

    @Override
    public SwingSelect required(boolean required) {
        this.required = required;
        sync();
        return this;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Override
    public SwingSelect variant(SelectVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        sync();
        return this;
    }

    @Override
    public SelectVariant variant() {
        return variant;
    }

    @Override
    public SwingSelect size(SelectSize size) {
        this.size = Objects.requireNonNull(size, "size");
        toggle.setFont(fontFor(size));
        sync();
        return this;
    }

    @Override
    public SelectSize size() {
        return size;
    }

    @Override
    public SwingSelect autoWidth(boolean autoWidth) {
        this.autoWidth = autoWidth;
        sync();
        return this;
    }

    @Override
    public boolean isAutoWidth() {
        return autoWidth;
    }

    @Override
    public SwingSelect setError(String message) {
        this.error = message == null || message.isBlank() ? null : message;
        toggle.setToolTipText(error);
        sync();
        return this;
    }

    @Override
    public String error() {
        return error;
    }

    @Override
    public SwingSelect setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled && open) {
            close();
        }
        sync();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return toggle.isEnabled();
    }

    @Override
    public SwingSelect open(boolean open) {
        if (open) {
            if (enabled) {
                showPopup();
            }
        } else {
            close();
        }
        return this;
    }

    @Override
    public boolean isOpen() {
        return open;
    }

    @Override
    public SwingSelect onOpen(Runnable handler) {
        this.openHandler = handler;
        return this;
    }

    @Override
    public SwingSelect onClose(Runnable handler) {
        this.closeHandler = handler;
        return this;
    }

    @Override
    public SwingSelect onChange(Consumer<List<String>> handler) {
        this.changeHandler = handler;
        return this;
    }

    @Override
    public JButton peer() {
        return toggle;
    }

    /**
     * Package-private test seam exposing the built popup menu without showing it.
     */
    JPopupMenu popupMenu() {
        return popup;
    }

    private void addOption(String value, String label) {
        Objects.requireNonNull(value, "value");
        options.add(new Option(value, label == null ? value : label));
    }

    private boolean hasOption(String value) {
        for (Option option : options) {
            if (option.value().equals(value)) {
                return true;
            }
        }
        return false;
    }

    private void pruneSelection() {
        Set<String> valid = new LinkedHashSet<>();
        for (Option option : options) {
            valid.add(option.value());
        }
        selected.removeIf(value -> !valid.contains(value));
        if (!multiple && selected.size() > 1) {
            String keep = selectedValues().get(0);
            selected.clear();
            selected.add(keep);
        }
    }

    private void afterProgrammaticSelection() {
        syncPopupSelection();
        sync();
    }

    private String displayText() {
        List<String> labels = new ArrayList<>();
        for (Option option : options) {
            if (selected.contains(option.value())) {
                labels.add(option.label());
            }
        }
        if (labels.isEmpty()) {
            return placeholder;
        }
        return String.join(", ", labels);
    }

    private boolean hasSelection() {
        return !selected.isEmpty();
    }

    private void showPopup() {
        if (open) {
            return;
        }
        rebuildPopup();
        int anchorWidth = toggle.getWidth();
        if (anchorWidth > 0) {
            Dimension pref = popup.getPreferredSize();
            popup.setPreferredSize(new Dimension(Math.max(pref.width, anchorWidth), pref.height));
        }
        setOpenState(true);
        if (toggle.isShowing() && !GraphicsEnvironment.isHeadless()) {
            popup.show(toggle, 0, toggle.getHeight());
        }
        attachGeometryListeners();
    }

    private void close() {
        setOpenState(false);
        if (popup.isVisible()) {
            popup.setVisible(false);
        }
    }

    private void attachGeometryListeners() {
        if (geometryListenersAttached) {
            return;
        }
        toggle.addComponentListener(geometryListener);
        toggle.addHierarchyBoundsListener(hierarchyBoundsListener);
        toggle.addHierarchyListener(hierarchyListener);
        trackedWindow = SwingUtilities.getWindowAncestor(toggle);
        if (trackedWindow != null) {
            trackedWindow.addComponentListener(geometryListener);
        }
        geometryListenersAttached = true;
    }

    private void detachGeometryListeners() {
        if (!geometryListenersAttached) {
            return;
        }
        toggle.removeComponentListener(geometryListener);
        toggle.removeHierarchyBoundsListener(hierarchyBoundsListener);
        toggle.removeHierarchyListener(hierarchyListener);
        if (trackedWindow != null) {
            trackedWindow.removeComponentListener(geometryListener);
            trackedWindow = null;
        }
        geometryListenersAttached = false;
    }

    private void setOpenState(boolean value) {
        if (open == value) {
            return;
        }
        open = value;
        if (!open) {
            detachGeometryListeners();
        }
        if (open) {
            if (openHandler != null) {
                openHandler.run();
            }
        } else if (closeHandler != null) {
            closeHandler.run();
        }
        sync();
    }

    private void rebuildPopup() {
        popup.removeAll();
        popup.setPreferredSize(null);
        popup.setBackground(Theme.surface());
        popup.setBorder(BorderFactory.createLineBorder(Theme.border()));
        int pad = padFor(size);
        for (Option option : options) {
            JMenuItem item;
            if (multiple) {
                JCheckBoxMenuItem check = new JCheckBoxMenuItem(
                        option.label(), selected.contains(option.value()));
                check.setSelected(selected.contains(option.value()));
                check.addActionListener(e -> choose(option.value()));
                check.setBorder(BorderFactory.createEmptyBorder(8, pad, 8, pad));
                item = check;
            } else {
                JMenuItem entry = new PlainMenuItem(option.label(), pad);
                entry.addActionListener(e -> choose(option.value()));
                item = entry;
            }
            item.putClientProperty("selectValue", option.value());
            item.setFont(fontFor(size));
            item.setForeground(Theme.text());
            item.setBackground(Theme.surface());
            popup.add(item);
        }
    }

    private void syncPopupSelection() {
        for (java.awt.Component component : popup.getComponents()) {
            if (component instanceof JCheckBoxMenuItem item
                    && item.getClientProperty("selectValue") instanceof String value) {
                item.setSelected(selected.contains(value));
            }
        }
    }

    private void choose(String value) {
        if (!enabled) {
            return;
        }
        if (multiple) {
            boolean changed = selected.contains(value)
                    ? selected.remove(value)
                    : selected.add(value);
            if (!changed) {
                return;
            }
            syncPopupSelection();
            sync();
            notifyChange();
            return;
        }
        if (selected.size() == 1 && selected.contains(value)) {
            close();
            return;
        }
        selected.clear();
        selected.add(value);
        syncPopupSelection();
        sync();
        notifyChange();
        close();
    }

    private void notifyChange() {
        if (changeHandler != null) {
            changeHandler.accept(selectedValues());
        }
    }

    private int padFor(SelectSize size) {
        return size == SelectSize.SMALL ? 10 : 14;
    }

    private static int heightFor(SelectSize size) {
        return size == SelectSize.SMALL ? 40 : 56;
    }

    private static int baseWidthFor(SelectSize size) {
        return size == SelectSize.SMALL ? 180 : 220;
    }

    private static Font fontFor(SelectSize size) {
        return Theme.FONT.deriveFont(size == SelectSize.SMALL ? 12f : 13f);
    }

    private static Font labelFont() {
        return Theme.FONT.deriveFont(11f);
    }

    private Color labelColor(boolean active, boolean focused) {
        if (!active) {
            return Theme.mutedText();
        }
        if (error != null) {
            return Theme.danger();
        }
        return focused ? Theme.accent() : Theme.mutedText();
    }

    private Color lineColor(boolean active, boolean focused) {
        if (!active) {
            return Theme.border();
        }
        if (error != null) {
            return Theme.danger();
        }
        return focused ? Theme.accent() : Theme.border();
    }

    private Color arrowColor(boolean active, boolean focused) {
        if (!active) {
            return Theme.mutedText();
        }
        if (error != null) {
            return Theme.danger();
        }
        return focused ? Theme.accent() : Theme.mutedText();
    }

    private Color valueColor(boolean active) {
        if (!active) {
            return Theme.mutedText();
        }
        return hasSelection() ? Theme.text() : Theme.mutedText();
    }

    private void sync() {
        toggle.setEnabled(enabled);
        toggle.setCursor(Cursor.getPredefinedCursor(
                enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        toggle.setBackground(Theme.surface());
        toggle.setForeground(enabled ? Theme.text() : Theme.mutedText());
        toggle.getAccessibleContext().setAccessibleName(
                label.isBlank() ? "Select" : label);
        toggle.getAccessibleContext().setAccessibleDescription(displayText());
        toggle.revalidate();
        toggle.repaint();
    }

    private final class StyledSelect extends JButton {

        private StyledSelect() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            FontMetrics valueMetrics = getFontMetrics(getFont());
            FontMetrics labelMetrics = getFontMetrics(labelFont());
            int pad = padFor(size);
            int arrowArea = 28;
            int labelWidth = label.isEmpty() ? 0
                    : labelMetrics.stringWidth(label + (required ? "*" : "")) + 4;
            int displayWidth = valueMetrics.stringWidth(displayText());
            int placeholderWidth = valueMetrics.stringWidth(placeholder);
            int width;
            if (autoWidth) {
                int widest = Math.max(displayWidth, placeholderWidth);
                for (Option option : options) {
                    widest = Math.max(widest, valueMetrics.stringWidth(option.label()));
                }
                width = Math.max(widest, labelWidth) + pad * 2 + arrowArea;
            } else {
                width = Math.max(baseWidthFor(size), labelWidth + pad * 2 + arrowArea);
                width = Math.max(width, placeholderWidth + pad * 2 + arrowArea);
            }
            return new Dimension(Math.max(width, 80), heightFor(size));
        }

        @Override
        public Dimension getMinimumSize() {
            if (isMinimumSizeSet()) {
                return super.getMinimumSize();
            }
            Dimension preferred = getPreferredSize();
            return new Dimension(Math.min(80, preferred.width), preferred.height);
        }

        @Override
        public Dimension getMaximumSize() {
            if (isMaximumSizeSet()) {
                return super.getMaximumSize();
            }
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int width = getWidth();
                int height = getHeight();
                boolean active = enabled;
                boolean focused = isFocusOwner() || open;
                boolean hasLabel = !label.isEmpty();
                int pad = padFor(size);

                switch (variant) {
                    case OUTLINED -> paintOutlined(g2, width, height, active, focused, hasLabel, pad);
                    case FILLED -> paintFilled(g2, width, height, active, focused, hasLabel, pad);
                    case STANDARD -> paintStandard(g2, width, height, active, focused, hasLabel, pad);
                }
                paintArrow(g2, width, height, active, focused, hasLabel, pad);
            } finally {
                g2.dispose();
            }
        }

        private void paintOutlined(Graphics2D g2, int width, int height, boolean active,
                                   boolean focused, boolean hasLabel, int pad) {
            int top = hasLabel ? 8 : 0;
            int radius = 6;
            g2.setColor(Theme.surface());
            g2.fillRoundRect(0, top, width, height - top, radius, radius);

            float thickness = focused || error != null ? 2f : 1f;
            int inset = thickness == 2f ? 1 : 0;
            g2.setColor(lineColor(active, focused));
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(inset, top + inset,
                    width - 1 - inset * 2, height - 1 - top - inset * 2, radius, radius);

            int valueBaseline;
            if (hasLabel) {
                FontMetrics lm = g2.getFontMetrics(labelFont());
                int labelWidth = lm.stringWidth(label + (required ? "*" : ""));
                int labelX = pad;
                int labelBaseline = top + (lm.getAscent() - lm.getDescent()) / 2 + 1;
                g2.setColor(Theme.surface());
                g2.fillRect(labelX - 4, 0, labelWidth + 8, top + lm.getAscent() / 2 + 1);
                paintLabel(g2, labelX, labelBaseline, active);
                valueBaseline = centeredBaseline(g2, top + 2, height - 2);
            } else {
                valueBaseline = centeredBaseline(g2, 0, height);
            }
            int arrowReserve = pad + 18;
            paintValue(g2, pad, valueBaseline, width - pad - arrowReserve, active);
        }

        private void paintFilled(Graphics2D g2, int width, int height, boolean active,
                                 boolean focused, boolean hasLabel, int pad) {
            g2.setColor(active ? Theme.tableHeader() : Theme.background());
            g2.fillRoundRect(0, 0, width, height, 6, 6);
            paintUnderline(g2, width, height, active, focused);
            paintTextBlock(g2, width, height, active, hasLabel, pad);
        }

        private void paintStandard(Graphics2D g2, int width, int height, boolean active,
                                   boolean focused, boolean hasLabel, int pad) {
            paintUnderline(g2, width, height, active, focused);
            paintTextBlock(g2, width, height, active, hasLabel, pad);
        }

        private void paintUnderline(Graphics2D g2, int width, int height,
                                    boolean active, boolean focused) {
            int thickness = focused || error != null ? 2 : 1;
            g2.setColor(lineColor(active, focused));
            g2.fillRect(0, height - thickness, width, thickness);
        }

        private void paintTextBlock(Graphics2D g2, int width, int height,
                                    boolean active, boolean hasLabel, int pad) {
            int arrowReserve = pad + 18;
            if (hasLabel) {
                int labelBaseline = size == SelectSize.SMALL ? 14 : 17;
                paintLabel(g2, pad, labelBaseline, active);
                int valueBaseline = size == SelectSize.SMALL
                        ? centeredBaseline(g2, 14, height - 4)
                        : centeredBaseline(g2, 18, height - 4);
                paintValue(g2, pad, valueBaseline, width - pad - arrowReserve, active);
            } else {
                paintValue(g2, pad, centeredBaseline(g2, 0, height), width - pad - arrowReserve, active);
            }
        }

        private int centeredBaseline(Graphics2D g2, int top, int bottom) {
            FontMetrics metrics = g2.getFontMetrics(getFont());
            return top + (bottom - top - metrics.getHeight()) / 2 + metrics.getAscent();
        }

        private void paintLabel(Graphics2D g2, int x, int baseline, boolean active) {
            g2.setFont(labelFont());
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(labelColor(active, isFocusOwner() || open));
            g2.drawString(label, x, baseline);
            if (required) {
                g2.setColor(active ? Theme.danger() : Theme.mutedText());
                g2.drawString("*", x + metrics.stringWidth(label) + 2, baseline);
            }
        }

        private void paintValue(Graphics2D g2, int x, int baseline, int maxWidth, boolean active) {
            g2.setFont(getFont());
            Shape oldClip = g2.getClip();
            g2.clipRect(x, 0, Math.max(0, maxWidth), getHeight());
            g2.setColor(valueColor(active));
            g2.drawString(displayText(), x, baseline);
            g2.setClip(oldClip);
        }

        private void paintArrow(Graphics2D g2, int width, int height, boolean active,
                                boolean focused, boolean hasLabel, int pad) {
            int cx = width - pad - 7;
            int top = (variant == SelectVariant.OUTLINED && hasLabel) ? 8 : 0;
            int cy = top + (height - top) / 2;
            int half = 4;
            int rise = 2;
            g2.setColor(arrowColor(active, focused));
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (open) {
                g2.drawLine(cx - half, cy + rise, cx, cy - rise);
                g2.drawLine(cx, cy - rise, cx + half, cy + rise);
            } else {
                g2.drawLine(cx - half, cy - rise, cx, cy + rise);
                g2.drawLine(cx, cy + rise, cx + half, cy - rise);
            }
        }
    }
}
