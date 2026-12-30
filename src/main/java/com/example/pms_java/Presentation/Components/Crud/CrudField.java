package com.example.pms_java.Presentation.Components.Crud;

import com.example.pms_java.Presentation.Components.Core.UI;
import com.example.pms_java.Presentation.Components.Select.SwingSelect;
import com.example.pms_java.Presentation.Components.Switch.SwingSwitch;
import com.example.pms_java.Presentation.Components.TextField.SwingTextField;

import javax.swing.JComponent;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * @brief Describes one editable field of a CRUD form.
 * @param <T> item type
 */
public final class CrudField<T> {

    /**
     * @brief Swing editor plus string read/write operations.
     * @param component editor component shown in the form
     * @param read reads the current text from the editor
     * @param write writes text into the editor
     * @param error shows a message at the editor, or removes it for `null`; when this is `null` itself, the form
     * shows the message above its buttons
     * @raise NullPointerException when another argument is `null`
     */
    public record Editor(JComponent component, Supplier<String> read, Consumer<String> write,
                         Consumer<String> error) {
        public Editor {
            Objects.requireNonNull(component, "component");
            Objects.requireNonNull(read, "read");
            Objects.requireNonNull(write, "write");
        }

        /**
         * @brief Creates an editor that cannot show an error itself.
         */
        public Editor(JComponent component, Supplier<String> read, Consumer<String> write) {
            this(component, read, write, null);
        }
    }

    private static final String YES = "Yes";
    private static final String NO = "No";

    private final String label;
    private final Function<UI, Editor> editorFactory;
    private final Function<T, String> getter;
    private final BiConsumer<T, String> setter;
    private Function<String, String> validator;

    private CrudField(String label,
                      Function<UI, Editor> editorFactory,
                      Function<T, String> getter,
                      BiConsumer<T, String> setter) {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        this.label = label;
        this.editorFactory = Objects.requireNonNull(editorFactory, "editorFactory");
        this.getter = Objects.requireNonNull(getter, "getter");
        this.setter = Objects.requireNonNull(setter, "setter");
    }

    /**
     * @brief Creates a text field.
     * @param label field label
     * @param getter reads the value from an item
     * @param setter writes the edited value back to an item
     * @raise IllegalArgumentException when the label is blank
     */
    public static <T> CrudField<T> text(String label, Function<T, String> getter, BiConsumer<T, String> setter) {
        return new CrudField<>(label, ui -> {
            SwingTextField field = ui.textfield().label(label).fullWidth(true);
            return new Editor(field.peer(), field::text, field::text, field::setError);
        }, getter, setter);
    }

    /**
     * @brief Creates a drop-down field.
     * @param label field label
     * @param options selectable values; `null` means none
     * @param getter reads the value from an item
     * @param setter writes the selected value back, or an empty string when nothing is selected
     * @raise IllegalArgumentException when the label is blank
     */
    public static <T> CrudField<T> drop(String label,
                                        List<String> options,
                                        Function<T, String> getter,
                                        BiConsumer<T, String> setter) {
        List<String> safeOptions = options == null ? List.of() : List.copyOf(options);
        return new CrudField<>(label, ui -> {
            SwingSelect menu = ui.select(safeOptions.toArray(String[]::new));
            menu.label(label);
            return new Editor(menu.peer(),
                    () -> menu.selected() == null ? "" : menu.selected(),
                    value -> menu.value(value != null && safeOptions.contains(value) ? value : null),
                    menu::setError);
        }, getter, setter);
    }

    /**
     * @brief Creates a switch, shown as "Yes" or "No" on the show page.
     * @param label field label
     * @param getter reads the value from an item; `null` means off
     * @param setter writes the new value back to an item
     * @raise IllegalArgumentException when the label is blank
     */
    public static <T> CrudField<T> toggle(String label, Function<T, Boolean> getter, BiConsumer<T, Boolean> setter) {
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(setter, "setter");
        return new CrudField<>(label, ui -> {
            SwingSwitch toggle = ui.switchInput(label);
            return new Editor(toggle.peer(), () -> toggle.checked() ? YES : NO,
                    value -> toggle.checked(YES.equals(value)));
        }, item -> Boolean.TRUE.equals(getter.apply(item)) ? YES : NO,
                (item, value) -> setter.accept(item, YES.equals(value)));
    }

    /**
     * @brief Creates a field with any other component, such as a slider or a multi-line text field.
     * @param label field label, used for the show page and for messages; the editor shows its own
     * @param editorFactory creates the editor of the form
     * @param getter reads the value from an item as text
     * @param setter writes the edited text back to an item
     * @raise IllegalArgumentException when the label is blank
     */
    public static <T> CrudField<T> of(String label, Function<UI, Editor> editorFactory,
                                      Function<T, String> getter, BiConsumer<T, String> setter) {
        return new CrudField<>(label, editorFactory, getter, setter);
    }

    /**
     * @brief Sets the validator, replacing any earlier one including `required()`.
     * @param validator returns an error message, or `null` when the value is valid
     */
    public CrudField<T> validate(Function<String, String> validator) {
        this.validator = validator;
        return this;
    }

    /**
     * @brief Rejects blank values; replaces any earlier validator.
     */
    public CrudField<T> required() {
        return validate(value -> value == null || value.isBlank() ? label + " is required." : null);
    }

    /**
     * @brief Returns the field label.
     */
    public String label() {
        return label;
    }

    /**
     * @brief Returns the factory that creates this field's editor.
     */
    public Function<UI, Editor> editorFactory() {
        return editorFactory;
    }

    /**
     * @brief Reads the field from an item; `null` items and values become empty.
     */
    public String valueOf(T item) {
        return item == null ? "" : nullToEmpty(getter.apply(item));
    }

    /**
     * @brief Writes an edited value to an item.
     */
    public void writeTo(T item, String value) {
        setter.accept(item, value);
    }

    String validateValue(String value) {
        return validator == null ? null : validator.apply(value);
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
