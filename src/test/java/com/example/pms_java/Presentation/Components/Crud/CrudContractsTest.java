package com.example.pms_java.Presentation.Components.Crud;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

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

        Note(String id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }
    }
}
