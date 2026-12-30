package com.example.pms_java.Presentation.Components.Crud;

import com.example.pms_java.Presentation.Components.Core.UI;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class CrudContractsTest {

    @Test
    void fieldReadsWritesAndValidatesNoteValues() {
        Note note = new Note("n1", "Old", "Body");
        CrudField<Note> title = CrudField.<Note>text("Title", n -> n.title, (n, value) -> n.title = value)
                .required();

        assertThat(title.label()).isEqualTo("Title");
        assertThat(title.valueOf(note)).isEqualTo("Old");
        assertThat(title.validateValue("")).isEqualTo("Title is required.");
        assertThat(title.validateValue("New")).isNull();

        title.writeTo(note, "New");
        assertThat(note.title).isEqualTo("New");
    }

    @Test
    void dropFieldExposesSelectedValueAndWritesOptions() {
        Note note = new Note("n1", "Old", "Body");
        CrudField<Note> status = CrudField.<Note>drop("Status", java.util.List.of("draft", "published"),
                n -> n.status, (n, value) -> n.status = value);

        assertThat(status.valueOf(note)).isEqualTo("draft");
        status.writeTo(note, "published");
        assertThat(note.status).isEqualTo("published");
    }

    @Test
    void toggleAndCustomFieldsConvertTheirValues() throws Exception {
        Note note = new Note("n1", "Old", "Body");
        CrudField<Note> pinned = CrudField.<Note>toggle("Pinned", n -> n.pinned, (n, value) -> n.pinned = value);
        assertThat(pinned.valueOf(note)).as("null means off").isEqualTo("No");

        javax.swing.SwingUtilities.invokeAndWait(() -> {
            CrudField.Editor editor = pinned.editorFactory().apply(new UI());
            editor.write().accept("No");
            assertThat(editor.read().get()).isEqualTo("No");
            editor.write().accept("Yes");
            pinned.writeTo(note, editor.read().get());
        });
        assertThat(note.pinned).isTrue();
        assertThat(pinned.valueOf(note)).isEqualTo("Yes");

        CrudField<Note> body = CrudField.<Note>of("Body", ui -> {
            var area = ui.textfield().multiline(true);
            return new CrudField.Editor(area.peer(), area::text, area::text);
        }, n -> n.body, (n, value) -> n.body = value);
        assertThat(body.valueOf(note)).isEqualTo("Body");
        assertThat(body.editorFactory().apply(new UI()).error()).isNull();
        assertThatIllegalArgumentException().isThrownBy(() -> CrudField.<Note>toggle(" ", n -> true, (n, v) -> { }));
    }

    @Test
    void inMemoryCacheStoresReadsAndInvalidatesKeys() {
        CrudDataSourceCache cache = new InMemoryCrudDataSourceCache();

        assertThat(cache.get("/notes")).isEmpty();
        cache.put("/notes", java.util.List.of("a"));
        assertThat(cache.get("/notes")).contains(java.util.List.of("a"));
        cache.invalidate("/notes");
        assertThat(cache.get("/notes")).isEmpty();
        cache.invalidate("/unknown");
        assertThat(cache.get("/unknown")).isEmpty();
    }

    private static final class Note {
        String id;
        String title;
        String body;
        String status = "draft";
        Boolean pinned;

        Note(String id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }
    }
}
