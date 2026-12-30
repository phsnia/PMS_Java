package com.example.pms_java.Presentation.Components.Crud;

import com.example.pms_java.Presentation.Components.Core.Theme;
import com.example.pms_java.Presentation.Components.Core.ThemeManager;
import com.example.pms_java.Presentation.Components.Core.TokyoNightTheme;
import com.example.pms_java.Presentation.Components.DataGrid.Column;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SwingCrudTest {

    @AfterEach
    void resetTheme() throws Exception {
        onEdt(ThemeManager::reset);
    }

    @Test
    void builderFailsFastForMissingOrInvalidConfiguration() {
        onEdt(() -> {
            NoteDataSource ds = new NoteDataSource();

            assertThatThrownBy(() -> new SwingCrud<Note>().build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("dataSource");

            assertThatThrownBy(() -> baseBuilder(ds).columns(null).build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("columns");

            assertThatThrownBy(() -> baseBuilder(ds).fields(null).build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("fields");

            assertThatThrownBy(() -> baseBuilder(ds).idOf(null).build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("idOf");

            assertThatThrownBy(() -> baseBuilder(ds).defaultValues(null).build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("defaultValues");

            assertThatThrownBy(() -> baseBuilder(ds).rootPath("notes").build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("rootPath");

            assertThatThrownBy(() -> baseBuilder(ds).initialPageSize(0).build())
                    .isInstanceOf(IllegalStateException.class).hasMessageContaining("initialPageSize");
        });
    }

    @Test
    void listsItemsWithConfiguredColumnsPageSizeAndCacheHit() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "One", "Body 1");
        ds.seed("n2", "Two", "Body 2");
        InMemoryCrudDataSourceCache cache = new InMemoryCrudDataSourceCache();

        SwingCrud<Note> crud = build(ds, cache);

        assertThat(crud.currentPage()).isEqualTo(CrudPage.LIST);
        assertThat(crud.pageTitle()).isEqualTo("Notes");
        assertThat(crud.listTable().rowCount()).isEqualTo(2);
        assertThat(crud.listTable().peer().getComponentCount()).isGreaterThanOrEqualTo(2);
        assertThat(crud.statusText()).isEqualTo("2 items");
        assertThat(ds.listCalls).isEqualTo(1);
        assertThat(cache.get("/notes")).isPresent();

        onEdt(() -> crud.navigate(CrudPage.LIST));
        assertThat(ds.listCalls).isEqualTo(1);
        assertThat(crud.listTable().rowCount()).isEqualTo(2);
    }

    @Test
    void emptyAndFailedListLoadsAreReportedAndRetryable() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        SwingCrud<Note> crud = build(ds, null);
        assertThat(crud.statusText()).isEqualTo("No items yet");

        ds.failList = true;
        onEdt(() -> crud.refresh());
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.statusText()).contains("Could not load").contains("list failed");
        assertThat(crud.listTable().rowCount()).isZero();

        ds.failList = false;
        ds.seed("n1", "Recovered", "Body");
        onEdt(() -> crud.refresh());
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.listTable().rowCount()).isEqualTo(1);
    }

    @Test
    void createUsesDefaultsValidatesAndRefreshesList() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        InMemoryCrudDataSourceCache cache = new InMemoryCrudDataSourceCache();
        SwingCrud<Note> crud = build(ds, cache);

        onEdt(() -> crud.navigate(CrudPage.CREATE));
        assertThat(crud.currentPage()).isEqualTo(CrudPage.CREATE);
        assertThat(crud.pageTitle()).isEqualTo("New Note");
        assertThat(crud.fieldValue("Title")).isEqualTo("New note");

        onEdt(() -> assertThat(crud.saveForm()).isTrue());
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.currentPage()).isEqualTo(CrudPage.LIST);
        assertThat(ds.createCalls).isEqualTo(1);
        assertThat(crud.listTable().rowCount()).isEqualTo(1);
        assertThat(ds.listCalls).isEqualTo(2);
        assertThat(cache.get("/notes")).isPresent();
    }

    @Test
    void invalidCreateStaysOnFormAndDoesNotCallDataSource() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        SwingCrud<Note> crud = build(ds, null);

        onEdt(() -> crud.navigate(CrudPage.CREATE));
        onEdt(() -> {
            crud.setField("Title", " ");
            assertThat(crud.saveForm()).isFalse();
        });

        assertThat(crud.currentPage()).isEqualTo(CrudPage.CREATE);
        assertThat(crud.formErrorText()).isEqualTo("Title is required.");
        assertThat(ds.createCalls).isZero();
    }

    @Test
    void editLoadsByIdUsesIdDependentTitleAndUpdates() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "Old", "Body");
        SwingCrud<Note> crud = build(ds, null);

        onEdt(() -> crud.navigate(CrudPage.EDIT, "n1"));
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.currentPage()).isEqualTo(CrudPage.EDIT);
        assertThat(crud.pageTitle()).isEqualTo("Note n1 - Edit");
        assertThat(crud.fieldValue("Title")).isEqualTo("Old");

        onEdt(() -> {
            crud.setField("Title", "New");
            assertThat(crud.saveForm()).isTrue();
        });
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(ds.updateCalls).isEqualTo(1);
        assertThat(ds.note("n1").title).isEqualTo("New");
        assertThat(crud.currentPage()).isEqualTo(CrudPage.LIST);
        assertThat(crud.listTable().rowAt(0).title).isEqualTo("New");
    }

    @Test
    void showDisplaysValuesAndCanNavigateToEdit() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "Visible", "Body");
        SwingCrud<Note> crud = build(ds, null);

        onEdt(() -> crud.navigate(CrudPage.SHOW, "n1"));
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.currentPage()).isEqualTo(CrudPage.SHOW);
        assertThat(crud.pageTitle()).isEqualTo("Note n1");
        assertThat(crud.showText()).contains("Visible").contains("Body");

        onEdt(() -> crud.navigate(CrudPage.EDIT, "n1"));
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.currentPage()).isEqualTo(CrudPage.EDIT);
        assertThat(crud.pageTitle()).isEqualTo("Note n1 - Edit");
    }

    @Test
    void deleteHonorsConfirmationAndReportsFailuresWithoutDroppingRows() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "One", "Body");
        SwingCrud<Note> crud = build(ds, null);

        onEdt(() -> {
            crud.setConfirmHandler(message -> false);
            crud.requestDelete("n1");
        });
        assertThat(ds.deleteCalls).isZero();
        assertThat(crud.listTable().rowCount()).isEqualTo(1);

        ds.failDelete = true;
        onEdt(() -> {
            crud.setConfirmHandler(message -> true);
            crud.requestDelete("n1");
        });
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(ds.deleteCalls).isEqualTo(1);
        assertThat(crud.statusText()).contains("Could not delete").contains("delete failed");
        assertThat(crud.listTable().rowCount()).isEqualTo(1);

        ds.failDelete = false;
        onEdt(() -> crud.requestDelete("n1"));
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(ds.deleteCalls).isEqualTo(2);
        assertThat(crud.listTable().rowCount()).isZero();
    }

    @Test
    void rowActionIconsTriggerEditAndDelete() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "One", "Body");
        SwingCrud<Note> crud = build(ds, null);
        javax.swing.JTable table = crud.listTable().tableComponent();
        int actionViewColumn = table.getColumnCount() - 1;

        onEdt(() -> crud.setConfirmHandler(message -> true));
        onEdt(() -> {
            java.awt.Rectangle cell = table.getCellRect(0, actionViewColumn, true);
            table.dispatchEvent(new java.awt.event.MouseEvent(table,
                    java.awt.event.MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0,
                    cell.x + cell.width / 4, cell.y + cell.height / 2, 1, false,
                    java.awt.event.MouseEvent.BUTTON1));
        });
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.currentPage()).isEqualTo(CrudPage.EDIT);
        assertThat(crud.pageTitle()).isEqualTo("Note n1 - Edit");

        onEdt(() -> crud.navigate(CrudPage.LIST));
        assertThat(crud.awaitIdle(5000)).isTrue();
        onEdt(() -> {
            java.awt.Rectangle cell = table.getCellRect(0, actionViewColumn, true);
            table.dispatchEvent(new java.awt.event.MouseEvent(table,
                    java.awt.event.MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0,
                    cell.x + cell.width * 3 / 4, cell.y + cell.height / 2, 1, false,
                    java.awt.event.MouseEvent.BUTTON1));
        });
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(ds.deleteCalls).isEqualTo(1);
        assertThat(crud.listTable().rowCount()).isZero();
    }

    @Test
    void clickingRootPathReturnsToListFromSubPage() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        ds.seed("n1", "One", "Body");
        SwingCrud<Note> crud = build(ds, new InMemoryCrudDataSourceCache());

        assertThat(crud.rootPathButton().isVisible()).isTrue();
        assertThat(crud.rootPathButton().getText()).isEqualTo("Notes");
        onEdt(() -> crud.navigate(CrudPage.CREATE));
        assertThat(crud.rootPathButton().isVisible()).isTrue();

        onEdt(() -> crud.rootPathButton().doClick());
        assertThat(crud.currentPage()).isEqualTo(CrudPage.LIST);
        assertThat(crud.pageTitle()).isEqualTo("Notes");

        onEdt(() -> crud.navigate(CrudPage.EDIT, "n1"));
        assertThat(crud.awaitIdle(5000)).isTrue();
        assertThat(crud.rootPathButton().isVisible()).isTrue();
        onEdt(() -> crud.rootPathButton().doClick());
        assertThat(crud.currentPage()).isEqualTo(CrudPage.LIST);
    }

    @Test
    void crudUsesThemeTokensAndRefreshesAfterThemeSwitch() throws Exception {
        NoteDataSource ds = new NoteDataSource();
        SwingCrud<Note> crud = build(ds, null);
        assertThat(crud.peer().getBackground()).isEqualTo(Theme.background());

        onEdt(() -> {
            ThemeManager.setTheme("tokyo-night");
            Theme.refresh(crud.peer());
        });
        assertThat(crud.peer().getBackground()).isEqualTo(TokyoNightTheme.PALETTE.background());
    }

    private static SwingCrud<Note> build(NoteDataSource ds, CrudDataSourceCache cache) throws Exception {
        AtomicReference<SwingCrud<Note>> ref = new AtomicReference<>();
        onEdt(() -> ref.set(baseBuilder(ds).dataSourceCache(cache).build()));
        SwingCrud<Note> crud = ref.get();
        assertThat(crud.awaitIdle(5000)).isTrue();
        return crud;
    }

    private static SwingCrud<Note> baseBuilder(NoteDataSource ds) {
        return new SwingCrud<Note>()
                .dataSource(ds)
                .rootPath("/notes")
                .initialPageSize(10)
                .defaultValues(Note::new)
                .pageTitles(CrudPage.CREATE, "New Note")
                .pageTitles(CrudPage.EDIT, id -> "Note " + id + " - Edit")
                .pageTitles(CrudPage.SHOW, id -> "Note " + id)
                .columns(List.of(
                        Column.of("ID", String.class, n -> n.id),
                        Column.of("Title", String.class, n -> n.title)))
                .fields(List.of(
                        CrudField.<Note>text("Title", n -> n.title, (n, v) -> n.title = v).required(),
                        CrudField.<Note>text("Body", n -> n.body, (n, v) -> n.body = v)))
                .idOf(n -> n.id);
    }

    private static void onEdt(Runnable action) {
        try {
            invokeAndWait(action);
        } catch (InvocationTargetException ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new RuntimeException(cause);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(ex);
        }
    }

    private static final class Note {
        String id;
        String title = "New note";
        String body = "";

        Note() {
        }

        Note(String id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }

        Note copy() {
            return new Note(id, title, body);
        }
    }

    private static final class NoteDataSource implements CrudDataSource<Note> {
        private final List<Note> notes = new ArrayList<>();
        private int sequence;
        int listCalls;
        int getOneCalls;
        int createCalls;
        int updateCalls;
        int deleteCalls;
        boolean failList;
        boolean failDelete;

        void seed(String id, String title, String body) {
            notes.add(new Note(id, title, body));
        }

        Note note(String id) {
            return notes.stream().filter(n -> n.id.equals(id)).findFirst().orElse(null);
        }

        @Override
        public List<Note> list() {
            listCalls++;
            if (failList) {
                throw new RuntimeException("list failed");
            }
            return notes.stream().map(Note::copy).toList();
        }

        @Override
        public Note getOne(Object id) {
            getOneCalls++;
            Note found = note(String.valueOf(id));
            return found == null ? null : found.copy();
        }

        @Override
        public Note create(Note values) {
            createCalls++;
            Note stored = values.copy();
            stored.id = "n" + (++sequence);
            notes.add(stored);
            return stored.copy();
        }

        @Override
        public Note update(Object id, Note values) {
            updateCalls++;
            Note existing = note(String.valueOf(id));
            if (existing == null) {
                throw new RuntimeException("not found");
            }
            existing.title = values.title;
            existing.body = values.body;
            return existing.copy();
        }

        @Override
        public void delete(Object id) {
            deleteCalls++;
            if (failDelete) {
                throw new RuntimeException("delete failed");
            }
            notes.removeIf(n -> n.id.equals(String.valueOf(id)));
        }
    }
}
