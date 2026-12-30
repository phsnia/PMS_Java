package com.example.pms_java.Presentation.Components.Slider;

import com.example.pms_java.Presentation.Components.Core.Theme;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.accessibility.AccessibleState;
import javax.accessibility.AccessibleStateSet;
import javax.accessibility.AccessibleValue;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * @brief Default `Slider` implementation: a custom-painted component with one focusable child per thumb.
 * Colors are read from the active `Theme` at paint time so runtime theme switching works.
 */
public class SwingSlider implements Slider<JComponent> {
    private static final int LENGTH = 200;
    private static final int MIN_LENGTH = 80;
    /**
     * Room around a thumb for the hover halo and focus ring.
     */
    private static final int PAD = 5;
    private static final int GAP = 4;
    private static final int LABEL_PAD = 6;
    private static final int MIN_MARK_DISTANCE = 4;

    private final Track root = new Track();
    private final List<Thumb> thumbs = new ArrayList<>();

    private double min = 0;
    private double max = 100;
    private double step = 1;
    private double shiftStep = 10;
    private double[] values = {0};
    private boolean markEveryStep;
    private List<SliderMark> marks = List.of();
    private boolean marksOnly;
    private SliderValueLabel valueLabel = SliderValueLabel.OFF;
    private DoubleFunction<String> format;
    private SliderOrientation orientation = SliderOrientation.HORIZONTAL;
    private SliderColor color = SliderColor.PRIMARY;
    private SliderSize size = SliderSize.MEDIUM;
    private String accessibleName = "";
    private Consumer<List<Double>> changeHandler;
    private Consumer<List<Double>> commitHandler;

    /**
     * Thumb that is being moved; it changes when two thumbs cross.
     */
    private int active;
    private int hovered = -1;
    /**
     * Values when the drag began, or `null` when nothing is dragged.
     */
    private double[] dragStart;
    private double grabOffset;

    /**
     * @brief Creates a slider from `0` to `100` with the value `0`.
     */
    public SwingSlider() {
        select(0);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (root.isEnabled() && SwingUtilities.isLeftMouseButton(e)) {
                    press(e);
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragStart != null) {
                    move(active, nearestAllowed(valueAt(along(e) - grabOffset)));
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (dragStart != null && SwingUtilities.isLeftMouseButton(e)) {
                    double[] before = dragStart;
                    dragStart = null;
                    hover(e);
                    commit(before);
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                hover(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = -1;
                root.repaint();
            }
        };
        root.addMouseListener(mouse);
        root.addMouseMotionListener(mouse);
        setEnabled(true);
    }

    @Override
    public SwingSlider value(double value) {
        requireFinite(value);
        select(value);
        return this;
    }

    @Override
    public double value() {
        return values[0];
    }

    @Override
    public SwingSlider values(double first, double second) {
        requireFinite(first);
        requireFinite(second);
        select(Math.min(first, second), Math.max(first, second));
        return this;
    }

    @Override
    public List<Double> values() {
        return Arrays.stream(values).boxed().toList();
    }

    @Override
    public boolean isRange() {
        return values.length == 2;
    }

    @Override
    public SwingSlider bounds(double min, double max) {
        requireFinite(min);
        requireFinite(max);
        if (min >= max) {
            throw new IllegalArgumentException("min must be below max");
        }
        this.min = min;
        this.max = max;
        select(values);
        return this;
    }

    @Override
    public double min() {
        return min;
    }

    @Override
    public double max() {
        return max;
    }

    @Override
    public SwingSlider step(double step) {
        requirePositive(step);
        this.step = step;
        root.repaint();
        return this;
    }

    @Override
    public SwingSlider shiftStep(double step) {
        requirePositive(step);
        this.shiftStep = step;
        return this;
    }

    @Override
    public SwingSlider marks(boolean everyStep) {
        markEveryStep = everyStep;
        marks = List.of();
        resized();
        return this;
    }

    @Override
    public SwingSlider marks(SliderMark... marks) {
        markEveryStep = false;
        this.marks = List.of(marks);
        resized();
        return this;
    }

    @Override
    public SwingSlider marksOnly(boolean marksOnly) {
        this.marksOnly = marksOnly;
        return this;
    }

    @Override
    public SwingSlider valueLabel(SliderValueLabel mode) {
        this.valueLabel = Objects.requireNonNull(mode, "mode");
        resized();
        return this;
    }

    @Override
    public SwingSlider valueLabelFormat(DoubleFunction<String> format) {
        this.format = format;
        resized();
        return this;
    }

    @Override
    public SwingSlider orientation(SliderOrientation orientation) {
        this.orientation = Objects.requireNonNull(orientation, "orientation");
        resized();
        return this;
    }

    @Override
    public SwingSlider color(SliderColor color) {
        this.color = Objects.requireNonNull(color, "color");
        root.repaint();
        return this;
    }

    @Override
    public SwingSlider size(SliderSize size) {
        this.size = Objects.requireNonNull(size, "size");
        resized();
        return this;
    }

    @Override
    public SwingSlider accessibleName(String name) {
        this.accessibleName = name == null ? "" : name;
        return this;
    }

    @Override
    public SwingSlider setEnabled(boolean enabled) {
        root.setEnabled(enabled);
        root.setCursor(Cursor.getPredefinedCursor(enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        thumbs.forEach(thumb -> thumb.setEnabled(enabled));
        if (!enabled) {
            dragStart = null;
        }
        root.repaint();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return root.isEnabled();
    }

    @Override
    public SwingSlider onChange(Consumer<List<Double>> handler) {
        this.changeHandler = handler;
        return this;
    }

    @Override
    public SwingSlider onChangeCommitted(Consumer<List<Double>> handler) {
        this.commitHandler = handler;
        return this;
    }

    @Override
    public JComponent peer() {
        return root;
    }

    // ---- values ----

    private void select(double... next) {
        values = Arrays.stream(next).map(this::clamp).toArray();
        if (thumbs.size() != values.length) {
            root.removeAll();
            thumbs.clear();
            for (int i = 0; i < values.length; i++) {
                Thumb thumb = new Thumb(i);
                thumb.setEnabled(root.isEnabled());
                thumbs.add(thumb);
                root.add(thumb);
            }
            active = 0;
            dragStart = null;
        }
        resized();
    }

    private double clamp(double value) {
        return Math.max(min, Math.min(max, value));
    }

    private boolean restricted() {
        return marksOnly && !allowedMarks().isEmpty();
    }

    private List<Double> allowedMarks() {
        return visibleMarks().stream().map(SliderMark::value).sorted().toList();
    }

    private List<SliderMark> visibleMarks() {
        return marks.stream().filter(mark -> mark.value() >= min && mark.value() <= max).toList();
    }

    /**
     * Counts steps in decimal, because `0.1 * 3` is not `0.3` in binary.
     */
    private double stepped(BigDecimal steps) {
        return BigDecimal.valueOf(min).add(steps.multiply(BigDecimal.valueOf(step))).doubleValue();
    }

    private BigDecimal stepsTo(double value, RoundingMode rounding) {
        return BigDecimal.valueOf(value).subtract(BigDecimal.valueOf(min))
                .divide(BigDecimal.valueOf(step), 0, rounding);
    }

    private double nearestAllowed(double raw) {
        double value = clamp(raw);
        if (restricted()) {
            return allowedMarks().stream()
                    .min(Comparator.comparingDouble(mark -> Math.abs(mark - value))).orElseThrow();
        }
        double onStep = stepped(stepsTo(value, RoundingMode.HALF_UP).min(stepsTo(max, RoundingMode.FLOOR)));
        return Math.abs(onStep - value) <= Math.abs(max - value) ? onStep : max;
    }

    private double nextAllowed(double value, int direction) {
        if (restricted()) {
            List<Double> allowed = allowedMarks();
            return direction > 0
                    ? allowed.stream().filter(mark -> mark > value).findFirst().orElse(value)
                    : allowed.stream().filter(mark -> mark < value).reduce((a, b) -> b).orElse(value);
        }
        return clamp(direction > 0
                ? stepped(stepsTo(value, RoundingMode.FLOOR).add(BigDecimal.ONE))
                : stepped(stepsTo(value, RoundingMode.CEILING).subtract(BigDecimal.ONE)));
    }

    /**
     * The only way user input changes a value.
     */
    private void move(int index, double target) {
        active = index;
        double[] next = values.clone();
        next[index] = target;
        if (next.length == 2 && next[0] > next[1]) {
            next = new double[]{next[1], next[0]};
            active = 1 - index;
            thumbs.get(active).requestFocusInWindow();
        }
        if (Arrays.equals(next, values)) {
            return;
        }
        double[] before = values;
        values = next;
        for (int i = 0; i < next.length; i++) {
            if (before[i] != next[i]) {
                thumbs.get(i).getAccessibleContext().firePropertyChange(
                        AccessibleContext.ACCESSIBLE_VALUE_PROPERTY, before[i], next[i]);
            }
        }
        root.doLayout();
        root.repaint();
        if (changeHandler != null) {
            changeHandler.accept(values());
        }
    }

    private void commit(double[] before) {
        if (commitHandler != null && !Arrays.equals(before, values)) {
            commitHandler.accept(values());
        }
    }

    private void moveAndCommit(int index, double target) {
        double[] before = values;
        move(index, target);
        commit(before);
    }

    // ---- pointer ----

    private void press(MouseEvent e) {
        double position = along(e);
        int hit = thumbAt(e);
        if (hit >= 0) {
            active = hit;
            grabOffset = position - positionOf(values[hit]);
        } else {
            active = nearestThumb(valueAt(position));
            grabOffset = 0;
        }
        dragStart = values;
        thumbs.get(active).requestFocusInWindow();
        if (hit < 0) {
            move(active, nearestAllowed(valueAt(position)));
        }
        root.repaint();
    }

    private int nearestThumb(double value) {
        if (values.length == 1) {
            return 0;
        }
        double toStart = Math.abs(value - values[0]);
        double toEnd = Math.abs(value - values[1]);
        return toEnd < toStart || toEnd == toStart && value > values[1] ? 1 : 0;
    }

    private int thumbAt(MouseEvent e) {
        double radius = thumbSize() / 2.0;
        for (int i = values.length - 1; i >= 0; i--) {
            double across = (vertical() ? e.getX() : e.getY()) - root.center();
            if (Math.hypot(along(e) - positionOf(values[i]), across) <= radius) {
                return i;
            }
        }
        return -1;
    }

    private void hover(MouseEvent e) {
        int now = root.isEnabled() ? thumbAt(e) : -1;
        if (now != hovered) {
            hovered = now;
            root.repaint();
        }
    }

    // ---- geometry: `along` is the axis of the track, `across` the other one ----

    private boolean vertical() {
        return orientation == SliderOrientation.VERTICAL;
    }

    private double along(MouseEvent e) {
        return vertical() ? e.getY() : e.getX();
    }

    private double trackLength() {
        return Math.max(1, (vertical() ? root.getHeight() : root.getWidth()) - 2.0 * root.inset());
    }

    double positionOf(double value) {
        double distance = (value - min) / (max - min) * trackLength();
        return vertical() ? root.getHeight() - root.inset() - distance : root.inset() + distance;
    }

    private double valueAt(double position) {
        double distance = vertical() ? root.getHeight() - root.inset() - position : position - root.inset();
        return min + distance / trackLength() * (max - min);
    }

    private int thumbSize() {
        return size == SliderSize.SMALL ? 12 : 20;
    }

    private int thumbArea() {
        return thumbSize() + PAD * 2;
    }

    private void resized() {
        root.doLayout();
        root.revalidate();
        root.repaint();
    }

    private String text(double value) {
        String text = format == null
                ? BigDecimal.valueOf(value).stripTrailingZeros().toPlainString() : format.apply(value);
        return text == null ? "" : text;
    }

    private boolean showsValue(int index) {
        return switch (valueLabel) {
            case OFF -> false;
            case ON -> true;
            case AUTO -> index == hovered || thumbs.get(index).isFocusOwner()
                    || dragStart != null && index == active;
        };
    }

    private Color tone() {
        if (!root.isEnabled()) {
            return Theme.border();
        }
        return switch (color) {
            case PRIMARY -> Theme.accent();
            case SECONDARY -> Theme.mutedText();
            case ERROR -> Theme.danger();
        };
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private static void requireFinite(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be finite");
        }
    }

    private static void requirePositive(double step) {
        if (!Double.isFinite(step) || step <= 0) {
            throw new IllegalArgumentException("step must be positive");
        }
    }

    private final class Track extends JComponent {
        private final Font labelFont = Theme.FONT.deriveFont(12f);

        private int textWidth(String text) {
            return getFontMetrics(labelFont).stringWidth(text);
        }

        private int textHeight() {
            return getFontMetrics(labelFont).getHeight();
        }

        private int markLabelWidth() {
            return visibleMarks().stream().mapToInt(mark -> textWidth(mark.label())).max().orElse(0);
        }

        private int valueLabelWidth() {
            return valueLabel == SliderValueLabel.OFF ? 0
                    : Math.max(textWidth(text(min)), textWidth(text(max))) + LABEL_PAD * 2;
        }

        /**
         * Distance from each end to the track, so that neither thumbs nor end labels are clipped.
         */
        private int inset() {
            int labels = vertical() ? textHeight() : Math.max(markLabelWidth(), valueLabelWidth());
            return Math.max(thumbArea(), labels) / 2 + 1;
        }

        /**
         * Reserved before the track even when hidden, so that the value label never changes the layout.
         */
        private int valueLabelSpace() {
            if (valueLabel == SliderValueLabel.OFF) {
                return 0;
            }
            return GAP + (vertical() ? valueLabelWidth() : textHeight() + GAP);
        }

        private int markLabelSpace() {
            int width = markLabelWidth();
            return width == 0 ? 0 : vertical() ? width + GAP * 2 : textHeight();
        }

        private int thickness() {
            return valueLabelSpace() + thumbArea() + markLabelSpace();
        }

        private int center() {
            return ((vertical() ? getWidth() : getHeight()) - thickness()) / 2 + valueLabelSpace() + thumbArea() / 2;
        }

        private Dimension oriented(int length) {
            return vertical() ? new Dimension(thickness(), length) : new Dimension(length, thickness());
        }

        @Override
        public Dimension getPreferredSize() {
            return isPreferredSizeSet() ? super.getPreferredSize() : oriented(LENGTH);
        }

        @Override
        public Dimension getMinimumSize() {
            return isMinimumSizeSet() ? super.getMinimumSize() : oriented(MIN_LENGTH);
        }

        @Override
        public Dimension getMaximumSize() {
            return isMaximumSizeSet() ? super.getMaximumSize() : oriented(Short.MAX_VALUE);
        }

        @Override
        public void doLayout() {
            int area = thumbArea();
            for (int i = 0; i < thumbs.size(); i++) {
                int along = (int) Math.round(positionOf(values[i])) - area / 2;
                int across = center() - area / 2;
                thumbs.get(i).setBounds(vertical() ? across : along, vertical() ? along : across, area, area);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            try {
                double from = values.length == 2 ? values[0] : min;
                double to = values[values.length - 1];
                g2.setColor(isEnabled() ? withAlpha(tone(), 97) : tone());
                fillBar(g2, min, max);
                g2.setColor(tone());
                fillBar(g2, from, to);
                paintMarks(g2, from, to);
            } finally {
                g2.dispose();
            }
        }

        private void fillBar(Graphics2D g2, double from, double to) {
            int bar = size == SliderSize.SMALL ? 2 : 4;
            double start = Math.min(positionOf(from), positionOf(to));
            double length = Math.abs(positionOf(to) - positionOf(from));
            double across = center() - bar / 2.0;
            g2.fill(vertical() ? new RoundRectangle2D.Double(across, start, bar, length, bar, bar)
                    : new RoundRectangle2D.Double(start, across, length, bar, bar, bar));
        }

        private void paintMarks(Graphics2D g2, double from, double to) {
            if (markEveryStep && trackLength() * step / (max - min) >= MIN_MARK_DISTANCE) {
                int count = stepsTo(max, RoundingMode.FLOOR).intValue();
                for (int i = 0; i <= count; i++) {
                    paintMark(g2, stepped(BigDecimal.valueOf(i)), from, to);
                }
            }
            g2.setFont(labelFont);
            FontMetrics metrics = g2.getFontMetrics();
            for (SliderMark mark : visibleMarks()) {
                paintMark(g2, mark.value(), from, to);
                double along = positionOf(mark.value());
                int edge = center() + thumbArea() / 2;
                g2.setColor(isEnabled() ? Theme.text() : Theme.mutedText());
                if (vertical()) {
                    g2.drawString(mark.label(), edge + GAP,
                            (float) (along - metrics.getHeight() / 2.0 + metrics.getAscent()));
                } else {
                    g2.drawString(mark.label(), (float) (along - metrics.stringWidth(mark.label()) / 2.0),
                            edge + metrics.getAscent());
                }
            }
        }

        private void paintMark(Graphics2D g2, double value, double from, double to) {
            double along = positionOf(value) - 1;
            double across = center() - 1;
            g2.setColor(value >= from && value <= to ? Theme.surface() : isEnabled() ? tone() : Theme.mutedText());
            g2.fill(vertical() ? new Ellipse2D.Double(across, along, 2, 2) : new Ellipse2D.Double(along, across, 2, 2));
        }

        @Override
        protected void paintChildren(Graphics g) {
            super.paintChildren(g);
            Graphics2D g2 = smooth(g);
            try {
                for (int i = 0; i < values.length; i++) {
                    if (i != active && showsValue(i)) {
                        paintValueLabel(g2, values[i]);
                    }
                }
                if (showsValue(active)) {
                    paintValueLabel(g2, values[active]);
                }
            } finally {
                g2.dispose();
            }
        }

        private void paintValueLabel(Graphics2D g2, double value) {
            String text = text(value);
            g2.setFont(labelFont);
            FontMetrics metrics = g2.getFontMetrics();
            int width = metrics.stringWidth(text) + LABEL_PAD * 2;
            int height = metrics.getHeight() + GAP;
            int edge = center() - thumbArea() / 2;
            double x = vertical() ? edge - width : positionOf(value) - width / 2.0;
            double y = vertical() ? positionOf(value) - height / 2.0 : edge - height;
            x = Math.max(0, Math.min(x, getWidth() - width));
            y = Math.max(0, Math.min(y, getHeight() - height));
            g2.setColor(isEnabled() ? Theme.text() : Theme.mutedText());
            g2.fill(new RoundRectangle2D.Double(x, y, width, height, 6, 6));
            g2.setColor(Theme.surface());
            g2.drawString(text, (float) x + LABEL_PAD, (float) y + GAP / 2f + metrics.getAscent());
        }

        private static Graphics2D smooth(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            return g2;
        }
    }

    /**
     * Has no mouse listeners, so pointer events reach the track behind it.
     */
    private final class Thumb extends JComponent {
        private final int index;

        private Thumb(int index) {
            this.index = index;
            setFocusable(true);
            bind("RIGHT", () -> nextAllowed(values[index], 1));
            bind("UP", () -> nextAllowed(values[index], 1));
            bind("LEFT", () -> nextAllowed(values[index], -1));
            bind("DOWN", () -> nextAllowed(values[index], -1));
            for (String key : List.of("shift RIGHT", "shift UP", "PAGE_UP")) {
                bind(key, () -> far(1));
            }
            for (String key : List.of("shift LEFT", "shift DOWN", "PAGE_DOWN")) {
                bind(key, () -> far(-1));
            }
            bind("HOME", () -> nearestAllowed(min));
            bind("END", () -> nearestAllowed(max));
            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    root.repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    root.repaint();
                }
            });
        }

        private double far(int direction) {
            double target = nearestAllowed(values[index] + direction * shiftStep);
            boolean moved = direction > 0 ? target > values[index] : target < values[index];
            return moved ? target : nextAllowed(values[index], direction);
        }

        private void bind(String key, DoubleSupplier target) {
            getInputMap().put(KeyStroke.getKeyStroke(key), key);
            getActionMap().put(key, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (Thumb.this.isEnabled()) {
                        moveAndCommit(index, target.getAsDouble());
                    }
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Track.smooth(g);
            try {
                if (isEnabled() && (isFocusOwner() || index == hovered || dragStart != null && index == active)) {
                    g2.setColor(withAlpha(tone(), isFocusOwner() ? 90 : 40));
                    g2.fillOval(0, 0, getWidth(), getHeight());
                }
                g2.setColor(tone());
                g2.fillOval(PAD, PAD, thumbSize(), thumbSize());
            } finally {
                g2.dispose();
            }
        }

        @Override
        public AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleThumb();
            }
            return accessibleContext;
        }

        private final class AccessibleThumb extends AccessibleJComponent implements AccessibleValue {
            @Override
            public String getAccessibleName() {
                String own = SwingSlider.this.accessibleName;
                String name = own.isBlank() ? "Slider" : own;
                return !isRange() ? name : name + (index == 0 ? ", start" : ", end");
            }

            @Override
            public AccessibleRole getAccessibleRole() {
                return AccessibleRole.SLIDER;
            }

            @Override
            public AccessibleStateSet getAccessibleStateSet() {
                AccessibleStateSet states = super.getAccessibleStateSet();
                states.add(vertical() ? AccessibleState.VERTICAL : AccessibleState.HORIZONTAL);
                return states;
            }

            @Override
            public AccessibleValue getAccessibleValue() {
                return this;
            }

            @Override
            public Number getCurrentAccessibleValue() {
                return values[index];
            }

            @Override
            public boolean setCurrentAccessibleValue(Number value) {
                if (value == null || !Thumb.this.isEnabled()) {
                    return false;
                }
                moveAndCommit(index, nearestAllowed(value.doubleValue()));
                return true;
            }

            @Override
            public Number getMinimumAccessibleValue() {
                return min;
            }

            @Override
            public Number getMaximumAccessibleValue() {
                return max;
            }
        }
    }
}
