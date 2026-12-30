package com.example.pms_java.Presentation.Components.TextField;

import com.example.pms_java.Presentation.Components.Core.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.function.Consumer;
import java.awt.Container;
import javax.swing.text.View;

/**
 * @brief Default `TextField` implementation.
 * A custom-painted root draws the label, outline/underline and helper text around a
 * transparent inner Swing text component: a `JPasswordField` for single-line input (and
 * password masking) or a `JTextArea` when multiline is enabled.
 */
public class SwingTextField implements TextField<JPanel> {

    private static final int HELPER_HEIGHT = 20;
    private static final int ICON_GAP = 8;

    private final FieldRoot root;
    private final InputField input;
    private final MultilineField multilineInput;
    private JTextComponent active;

    private String label = "";
    private String placeholder = "";
    private String helperText = "";
    private boolean required;
    private TextFieldVariant variant = TextFieldVariant.OUTLINED;
    private TextFieldSize size = TextFieldSize.MEDIUM;
    private boolean fullWidth;
    private boolean error;
    private boolean enabled = true;
    private boolean readOnly;
    private boolean password;
    private boolean multiline;
    private int rows = 3;
    private int minRows;
    private int maxRows;
    private boolean suppressChange;
    private boolean inputEdited;
    private Consumer<String> changeHandler;
    private Consumer<String> submitHandler;

    /**
     * @brief Creates an empty text field.
     */
    public SwingTextField() {
        this("");
    }

    /**
     * @brief Creates a text field with initial text; `null` becomes empty.
     */
    public SwingTextField(String text) {
        root = new FieldRoot();
        input = new InputField();
        multilineInput = new MultilineField();
        configure(input);
        configure(multilineInput);
        input.setEchoChar((char) 0);
        String initial = text == null ? "" : text;
        input.setText(initial);
        // JPasswordField drops newlines; keep the raw value for multiline mode.
        multilineInput.setText(initial);
        multilineInput.setVisible(false);
        active = input;
        root.add(input);
        root.add(multilineInput);
        attachListeners(input);
        attachListeners(multilineInput);
        input.addActionListener(e -> {
            if (submitHandler != null) {
                submitHandler.accept(text());
            }
        });
        root.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (enabled && !active.isFocusOwner()) {
                    active.requestFocusInWindow();
                }
            }
        });
        sync();
    }

    private static void configure(JTextComponent field) {
        field.setOpaque(false);
        field.setBorder(BorderFactory.createEmptyBorder());
    }

    private void attachListeners(JTextComponent field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                root.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                root.repaint();
            }
        });
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                edited(field);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                edited(field);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                edited(field);
            }
        });
    }

    private void edited(JTextComponent field) {
        if (field == input) {
            inputEdited = true;
        }
        fireChange();
    }

    @Override
    public SwingTextField text(String text) {
        boolean wasSuppressed = suppressChange;
        suppressChange = true;
        try {
            active.setText(text == null ? "" : text);
        } finally {
            suppressChange = wasSuppressed;
        }
        root.repaint();
        if (!wasSuppressed) {
            fireChange();
        }
        return this;
    }

    @Override
    public String text() {
        return active == input
                ? new String(input.getPassword())
                : multilineInput.getText();
    }

    @Override
    public SwingTextField clear() {
        return text("");
    }

    @Override
    public SwingTextField label(String label) {
        this.label = label == null ? "" : label;
        sync();
        return this;
    }

    @Override
    public String label() {
        return label;
    }

    @Override
    public SwingTextField placeholder(String placeholder) {
        this.placeholder = placeholder == null ? "" : placeholder;
        root.repaint();
        input.repaint();
        multilineInput.repaint();
        return this;
    }

    @Override
    public String placeholder() {
        return placeholder;
    }

    @Override
    public SwingTextField helperText(String helperText) {
        this.helperText = helperText == null ? "" : helperText;
        sync();
        return this;
    }

    @Override
    public String helperText() {
        return helperText;
    }

    @Override
    public SwingTextField required(boolean required) {
        this.required = required;
        sync();
        return this;
    }

    @Override
    public boolean isRequired() {
        return required;
    }

    @Override
    public SwingTextField variant(TextFieldVariant variant) {
        this.variant = Objects.requireNonNull(variant, "variant");
        sync();
        return this;
    }

    @Override
    public TextFieldVariant variant() {
        return variant;
    }

    @Override
    public SwingTextField size(TextFieldSize size) {
        this.size = Objects.requireNonNull(size, "size");
        sync();
        return this;
    }

    @Override
    public TextFieldSize size() {
        return size;
    }

    @Override
    public SwingTextField fullWidth(boolean fullWidth) {
        this.fullWidth = fullWidth;
        sync();
        return this;
    }

    @Override
    public boolean isFullWidth() {
        return fullWidth;
    }

    @Override
    public SwingTextField error(boolean error) {
        this.error = error;
        sync();
        return this;
    }

    @Override
    public boolean isError() {
        return error;
    }

    @Override
    public SwingTextField setError(String message) {
        if (message == null || message.isBlank()) {
            error = false;
            helperText = "";
        } else {
            error = true;
            helperText = message;
        }
        sync();
        return this;
    }

    @Override
    public SwingTextField readOnly(boolean readOnly) {
        this.readOnly = readOnly;
        sync();
        return this;
    }

    @Override
    public boolean isReadOnly() {
        return readOnly;
    }

    @Override
    public SwingTextField setEnabled(boolean enabled) {
        this.enabled = enabled;
        sync();
        return this;
    }

    @Override
    public boolean isEnabled() {
        return active.isEnabled();
    }

    @Override
    public SwingTextField password(boolean password) {
        this.password = password;
        input.setEchoChar(password ? '\u2022' : (char) 0);
        input.repaint();
        return this;
    }

    @Override
    public boolean isPassword() {
        return password;
    }

    @Override
    public SwingTextField maxLength(int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength cannot be negative");
        }
        DocumentFilter filter = maxLength == 0 ? null : new MaxLengthFilter(maxLength);
        if (input.getDocument() instanceof AbstractDocument document) {
            document.setDocumentFilter(filter);
        }
        if (multilineInput.getDocument() instanceof AbstractDocument document) {
            document.setDocumentFilter(filter);
        }
        return this;
    }

    @Override
    public SwingTextField multiline(boolean multiline) {
        if (this.multiline == multiline) {
            return this;
        }
        suppressChange = true;
        try {
            if (multiline) {
                if (inputEdited) {
                    multilineInput.setText(new String(input.getPassword()));
                }
                multilineInput.setVisible(true);
                input.setVisible(false);
                active = multilineInput;
            } else {
                input.setText(multilineInput.getText());
                input.setVisible(true);
                multilineInput.setVisible(false);
                active = input;
            }
        } finally {
            suppressChange = false;
        }
        this.multiline = multiline;
        sync();
        return this;
    }

    @Override
    public boolean isMultiline() {
        return multiline;
    }

    @Override
    public SwingTextField rows(int rows) {
        if (rows < 1) {
            throw new IllegalArgumentException("rows must be at least 1");
        }
        this.rows = rows;
        sync();
        return this;
    }

    @Override
    public int rows() {
        return rows;
    }

    @Override
    public SwingTextField minRows(int minRows) {
        if (minRows < 0) {
            throw new IllegalArgumentException("minRows cannot be negative");
        }
        if (minRows > 0 && maxRows > 0 && minRows > maxRows) {
            throw new IllegalArgumentException("minRows cannot exceed maxRows");
        }
        this.minRows = minRows;
        sync();
        return this;
    }

    @Override
    public int minRows() {
        return minRows;
    }

    @Override
    public SwingTextField maxRows(int maxRows) {
        if (maxRows < 0) {
            throw new IllegalArgumentException("maxRows cannot be negative");
        }
        if (maxRows > 0 && minRows > 0 && minRows > maxRows) {
            throw new IllegalArgumentException("minRows cannot exceed maxRows");
        }
        this.maxRows = maxRows;
        sync();
        return this;
    }

    @Override
    public int maxRows() {
        return maxRows;
    }

    @Override
    public SwingTextField onChange(Consumer<String> handler) {
        this.changeHandler = handler;
        return this;
    }

    @Override
    public SwingTextField onSubmit(Consumer<String> handler) {
        this.submitHandler = handler;
        return this;
    }

    @Override
    public void focus() {
        active.requestFocusInWindow();
    }

    @Override
    public JPanel peer() {
        return root;
    }

    /**
     * Package-private test seam for inspecting the single-line field.
     */
    JPasswordField inputField() {
        return input;
    }

    /**
     * Package-private test seam for inspecting the multiline field.
     */
    JTextArea textArea() {
        return multilineInput;
    }

    /**
     * True when the label sits on the top border instead of centered inside.
     */
    boolean isLabelFloating() {
        return multiline || !text().isEmpty() || input.isFocusOwner();
    }

    private void fireChange() {
        if (suppressChange) {
            return;
        }
        root.repaint();
        if (multiline && autoRows()) {
            root.revalidate();
            Container parent = root.getParent();
            if (parent != null) {
                parent.revalidate();
            }
        }
        if (changeHandler != null) {
            changeHandler.accept(text());
        }
    }

    private void sync() {
        Font font = fontFor(size);
        for (JTextComponent field : new JTextComponent[] {input, multilineInput}) {
            field.setFont(font);
            field.setEnabled(enabled);
            field.setEditable(!readOnly);
            field.setCursor(Cursor.getPredefinedCursor(
                    enabled && !readOnly ? Cursor.TEXT_CURSOR : Cursor.DEFAULT_CURSOR));
            field.setForeground(enabled ? Theme.text() : Theme.mutedText());
            field.setCaretColor(enabled ? Theme.text() : Theme.mutedText());
            field.setSelectionColor(Theme.accent());
            field.setSelectedTextColor(Theme.surface());
            String tip = error && !helperText.isBlank() ? helperText : null;
            field.setToolTipText(tip);
            String name = label.isBlank() ? "Text field" : label;
            field.getAccessibleContext().setAccessibleName(name);
            field.repaint();
        }
        root.setEnabled(enabled);
        root.setBackground(Theme.surface());
        root.setForeground(enabled ? Theme.text() : Theme.mutedText());
        root.setCursor(Cursor.getPredefinedCursor(
                enabled && !readOnly ? Cursor.TEXT_CURSOR : Cursor.DEFAULT_CURSOR));
        String tip = error && !helperText.isBlank() ? helperText : null;
        root.setToolTipText(tip);
        String name = label.isBlank() ? "Text field" : label;
        root.getAccessibleContext().setAccessibleName(name);
        root.revalidate();
        root.repaint();
    }

    private static Font fontFor(TextFieldSize size) {
        return Theme.FONT.deriveFont(size == TextFieldSize.SMALL ? 12f : 13f);
    }

    private static Font labelFont() {
        return Theme.FONT.deriveFont(11f);
    }

    private static Font normalLabelFont() {
        return Theme.FONT;
    }

    private static int controlHeightFor(TextFieldSize size) {
        return size == TextFieldSize.SMALL ? 40 : 56;
    }

    private int padFor(TextFieldSize size) {
        return size == TextFieldSize.SMALL ? 10 : 14;
    }

    private static int baseWidthFor(TextFieldSize size) {
        return 320;
    }

    private boolean autoRows() {
        return minRows > 0 || maxRows > 0;
    }

    private int resolvedRows(int contentWidth) {
        if (!autoRows()) {
            return rows;
        }
        int natural = wrappedLineCount(contentWidth);
        int min = minRows > 0 ? minRows : 1;
        int max = maxRows > 0 ? maxRows : Integer.MAX_VALUE;
        return Math.max(min, Math.min(max, natural));
    }

    private int wrappedLineCount(int contentWidth) {
        View view = multilineInput.getUI()
                .getRootView(multilineInput);

        view.setSize(contentWidth, Integer.MAX_VALUE);

        return Math.max(1, (int) Math.ceil(
                view.getPreferredSpan(View.Y_AXIS)
                        / multilineInput.getFontMetrics(
                        multilineInput.getFont()
                ).getHeight()
        ));
    }

    private int contentWidthFor(int width) {
        int usedWidth = width > 0 ? width : baseWidthFor(size);
        return Math.max(1, usedWidth - padFor(size) * 2);
    }

    private int controlHeight() {
        if (!multiline) {
            return controlHeightFor(size);
        }
        int top = inputTop();
        int bottom = variant == TextFieldVariant.OUTLINED ? 10 : 8;
        int lineHeight = root.getFontMetrics(fontFor(size)).getHeight();
        int visibleRows = resolvedRows(contentWidthFor(root.getWidth()));
        return top + visibleRows * lineHeight + bottom;
    }

    private int inputTop() {
        if (variant == TextFieldVariant.OUTLINED) {
            return label.isEmpty() ? 4 : 14;
        }
        if (label.isEmpty()) {
            return 4;
        }
        return size == TextFieldSize.SMALL ? 14 : 20;
    }

    private void paintPlaceholder(JTextComponent field, Graphics g) {
        if (placeholder.isEmpty() || !field.getText().isEmpty()) {
            return;
        }
        if (field == input && !label.isEmpty() && !isLabelFloating()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setFont(field.getFont());
            g2.setColor(enabled ? Theme.mutedText() : Theme.border());
            FontMetrics metrics = g2.getFontMetrics();
            Insets insets = field.getInsets();
            int y = field instanceof JTextArea
                    ? insets.top + metrics.getAscent()
                    : (field.getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(placeholder, insets.left, y);
        } finally {
            g2.dispose();
        }
    }

    private Color labelColor(boolean active, boolean focused) {
        if (!active) {
            return Theme.mutedText();
        }
        if (error) {
            return Theme.danger();
        }
        return focused ? Theme.accent() : Theme.mutedText();
    }

    private Color lineColor(boolean active, boolean focused) {
        if (!active) {
            return Theme.border();
        }
        if (error) {
            return Theme.danger();
        }
        return focused ? Theme.accent() : Theme.border();
    }

    private final class FieldRoot extends JPanel {

        private FieldRoot() {
            super(null);
            setOpaque(true);
            setBackground(Theme.surface());
            setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            if (isPreferredSizeSet()) {
                return super.getPreferredSize();
            }
            int pad = padFor(size);
            int labelWidth = label.isEmpty() ? 0
                    : getFontMetrics(labelFont()).stringWidth(label + (required ? "*" : ""))
                    + pad * 2 + ICON_GAP;
            int width = Math.max(baseWidthFor(size), labelWidth);
            int height = controlHeight() + (helperText.isEmpty() ? 0 : HELPER_HEIGHT);
            return new Dimension(width, height);
        }

        @Override
        public void setBounds(int x, int y, int width, int height) {
            boolean widthChanged = width != getWidth();
            super.setBounds(x, y, width, height);
            if (multiline && autoRows() && widthChanged) {
                revalidate();
            }
        }

        @Override
        public Dimension getMinimumSize() {
            if (isMinimumSizeSet()) {
                return super.getMinimumSize();
            }
            // Without a layout, Swing answers with the current size and the field could never shrink.
            Dimension preferred = getPreferredSize();
            return new Dimension(Math.min(80, preferred.width), preferred.height);
        }

        @Override
        public Dimension getMaximumSize() {
            if (isMaximumSizeSet()) {
                return super.getMaximumSize();
            }
            Dimension preferred = getPreferredSize();
            return fullWidth
                    ? new Dimension(Integer.MAX_VALUE, preferred.height)
                    : preferred;
        }

        @Override
        public void doLayout() {
            Rectangle bounds = inputBounds();
            input.setBounds(bounds);
            multilineInput.setBounds(bounds);
        }

        private Rectangle inputBounds() {
            int width = getWidth();
            int height = controlHeight();
            int pad = padFor(size);
            int y;
            int fieldHeight;
            if (multiline) {
                y = inputTop();
                int bottom = variant == TextFieldVariant.OUTLINED ? 10 : 8;
                fieldHeight = height - y - bottom;
            } else {
                if (variant == TextFieldVariant.OUTLINED) {
                    y = 4;
                    fieldHeight = height - 8;
                } else if (label.isEmpty()) {
                    y = 4;
                    fieldHeight = height - 8;
                } else {
                    y = size == TextFieldSize.SMALL ? 14 : 20;
                    fieldHeight = height - y - 4;
                }
            }
            return new Rectangle(pad, y, Math.max(0, width - pad * 2), Math.max(0, fieldHeight));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int width = getWidth();
                int height = controlHeight();
                boolean active = enabled;
                boolean focused = active().isFocusOwner();
                boolean hasLabel = !label.isEmpty();
                boolean floating = isLabelFloating();
                int pad = padFor(size);

                switch (variant) {
                    case OUTLINED -> paintOutlined(g2, width, height, active, focused,
                            hasLabel, floating, pad);
                    case FILLED -> paintFilled(g2, width, height, active, focused,
                            hasLabel, floating, pad);
                    case STANDARD -> paintStandard(g2, width, height, active, focused,
                            hasLabel, floating, pad);
                }
                if (!helperText.isEmpty()) {
                    paintHelper(g2, width, height, pad);
                }
            } finally {
                g2.dispose();
            }
        }

        private JTextComponent active() {
            return active;
        }

        private void paintOutlined(Graphics2D g2, int width, int height, boolean active,
                                   boolean focused, boolean hasLabel, boolean floating, int pad) {
            int radius = 6;
            g2.setColor(Theme.surface());
            g2.fillRoundRect(0, 0, width, height, radius, radius);

            float thickness = focused || error ? 2f : 1f;
            int inset = thickness == 2f ? 1 : 0;
            g2.setColor(lineColor(active, focused));
            g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(inset, inset,
                    width - 1 - inset * 2, height - 1 - inset * 2, radius, radius);

            if (hasLabel && floating) {
                FontMetrics metrics = g2.getFontMetrics(labelFont());
                int labelWidth = metrics.stringWidth(label + (required ? "*" : ""));
                int baseline = metrics.getAscent() + 1;
                g2.setColor(Theme.surface());
                g2.fillRect(pad - 4, 0, labelWidth + 8,
                        baseline + metrics.getDescent() + 2);
                paintLabel(g2, pad, baseline, active, focused);
            } else if (hasLabel) {
                FontMetrics metrics = g2.getFontMetrics(normalLabelFont());
                int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();
                paintCenteredLabel(g2, pad, baseline, active, focused);
            }
        }

        private void paintFilled(Graphics2D g2, int width, int height, boolean active,
                                 boolean focused, boolean hasLabel, boolean floating, int pad) {
            g2.setColor(active ? Theme.tableHeader() : Theme.background());
            g2.fillRoundRect(0, 0, width, height, 6, 6);
            paintUnderline(g2, width, height, active, focused);
            if (hasLabel && floating) {
                int baseline = size == TextFieldSize.SMALL ? 14 : 17;
                paintLabel(g2, pad, baseline, active, focused);
            } else if (hasLabel) {
                FontMetrics metrics = g2.getFontMetrics(normalLabelFont());
                int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();
                paintCenteredLabel(g2, pad, baseline, active, focused);
            }
        }

        private void paintStandard(Graphics2D g2, int width, int height, boolean active,
                                   boolean focused, boolean hasLabel, boolean floating, int pad) {
            paintUnderline(g2, width, height, active, focused);
            if (hasLabel && floating) {
                int baseline = size == TextFieldSize.SMALL ? 14 : 17;
                paintLabel(g2, pad, baseline, active, focused);
            } else if (hasLabel) {
                FontMetrics metrics = g2.getFontMetrics(normalLabelFont());
                int baseline = (height - metrics.getHeight()) / 2 + metrics.getAscent();
                paintCenteredLabel(g2, pad, baseline, active, focused);
            }
        }

        private void paintUnderline(Graphics2D g2, int width, int height,
                                    boolean active, boolean focused) {
            int thickness = focused || error ? 2 : 1;
            g2.setColor(lineColor(active, focused));
            g2.fillRect(0, height - thickness, width, thickness);
        }

        private void paintLabel(Graphics2D g2, int x, int baseline,
                                boolean active, boolean focused) {
            paintLabelText(g2, labelFont(), x, baseline, active, focused);
        }

        private void paintCenteredLabel(Graphics2D g2, int x, int baseline,
                                        boolean active, boolean focused) {
            paintLabelText(g2, normalLabelFont(), x, baseline, active, focused);
        }

        private void paintLabelText(Graphics2D g2, Font font, int x, int baseline,
                                    boolean active, boolean focused) {
            g2.setFont(font);
            FontMetrics metrics = g2.getFontMetrics();
            g2.setColor(labelColor(active, focused));
            g2.drawString(label, x, baseline);
            if (required) {
                g2.setColor(active ? Theme.danger() : Theme.mutedText());
                g2.drawString("*", x + metrics.stringWidth(label) + 2, baseline);
            }
        }

        private void paintHelper(Graphics2D g2, int width, int controlHeight, int pad) {
            g2.setFont(labelFont());
            g2.setColor(error ? Theme.danger() : Theme.mutedText());
            g2.clipRect(0, controlHeight, width, HELPER_HEIGHT);
            g2.drawString(helperText, pad, controlHeight + 14);
        }
    }

    private final class InputField extends JPasswordField {

        private InputField() {
            super();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintPlaceholder(this, g);
        }
    }

    private final class MultilineField extends JTextArea {

        private MultilineField() {
            super();
            setLineWrap(true);
            setWrapStyleWord(true);
            setMargin(new Insets(0, 0, 0, 0));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            paintPlaceholder(this, g);
        }
    }

    private static final class MaxLengthFilter extends DocumentFilter {
        private final int maxLength;

        private MaxLengthFilter(int maxLength) {
            this.maxLength = maxLength;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String text, AttributeSet attributes)
                throws BadLocationException {
            replace(fb, offset, 0, text, attributes);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attributes)
                throws BadLocationException {
            if (text == null) {
                return;
            }
            int currentLength = fb.getDocument().getLength();
            int newLength = currentLength - length + text.length();
            if (newLength <= maxLength) {
                super.replace(fb, offset, length, text, attributes);
                return;
            }
            int allowed = maxLength - (currentLength - length);
            if (allowed > 0) {
                super.replace(fb, offset, length, text.substring(0, allowed), attributes);
            }
        }
    }
}
