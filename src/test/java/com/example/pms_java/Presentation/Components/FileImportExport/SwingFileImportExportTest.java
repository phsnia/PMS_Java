package com.example.pms_java.Presentation.Components.FileImportExport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static javax.swing.SwingUtilities.invokeAndWait;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SwingFileImportExportTest {

    @TempDir
    Path tempDir;

    @Test
    void exportsEverySuppliedItemInConfiguredColumnOrder() throws Exception {
        Path file = tempDir.resolve("people.csv");
        List<TabularColumn<Person>> columns = List.of(
                TabularColumn.of("Name", Person::name),
                TabularColumn.of("Age", Person::age),
                TabularColumn.of("Balance", Person::balance));
        SwingFileImportExport<Person> component = component(columns, row -> null, rows -> {
        });

        component.exportTo(file, List.of(
                new Person("Ada", 36, new BigDecimal("10.50")),
                new Person("Grace", 45, new BigDecimal("0"))));

        assertThat(Files.readAllLines(file))
                .containsExactly("Name,Age,Balance", "Ada,36,10.50", "Grace,45,0");
    }

    @Test
    void usesTheConfiguredFormatterForExport() throws Exception {
        Path file = tempDir.resolve("formatted.csv");
        List<TabularColumn<Person>> columns = List.of(
                TabularColumn.of("Name", Person::name)
                        .formatter(value -> value == null ? "" : value.toString().toUpperCase()));
        SwingFileImportExport<Person> component = component(columns, row -> null, rows -> {
        });

        component.exportTo(file, List.of(new Person("Ada", 36, BigDecimal.ONE)));

        assertThat(Files.readAllLines(file)).containsExactly("Name", "ADA");
    }

    @Test
    void importsByHeaderNameRegardlessOfFileOrder() throws Exception {
        Path file = tempDir.resolve("reordered.csv");
        Files.writeString(file, "Age,Name,Extra\n36,Ada,ignored\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });

        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.errors()).isEmpty();
        assertThat(result.validRows()).containsExactly(new Person("Ada", 36, null));
    }

    @Test
    void reportsMapperValidationErrorsByRowAndColumn() throws Exception {
        Path file = tempDir.resolve("invalid.csv");
        Files.writeString(file, "Name,Age\nAda,36\n,45\nGrace,-1\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });

        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.validCount()).isEqualTo(1);
        assertThat(result.invalidCount()).isEqualTo(2);
        assertThat(result.totalRows()).isEqualTo(3);
        assertThat(result.errors().get(0).rowNumber()).isEqualTo(3);
        assertThat(result.errors().get(0).column()).isEqualTo("Name");
        assertThat(result.errors().get(1).rowNumber()).isEqualTo(4);
        assertThat(result.errors().get(1).column()).isEqualTo("Age");
    }

    @Test
    void reportsStructuralFileErrorsAlongsideRowErrors() throws Exception {
        Path file = tempDir.resolve("structural.csv");
        Files.writeString(file, "Name,Age\nAda\nGrace,45\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });

        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.validRows()).containsExactly(new Person("Grace", 45, null));
        assertThat(result.errors()).hasSize(1);
        assertThat(result.errors().get(0).rowNumber()).isEqualTo(2);
    }

    @Test
    void rejectsMissingRequiredHeadersBeforeMapping() throws Exception {
        Path file = tempDir.resolve("missing.csv");
        Files.writeString(file, "Name\nAda\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });

        assertThatThrownBy(() -> component.importFrom(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("Missing required column: Age");
    }

    @Test
    void treatsMapperExceptionsAsRowErrors() throws Exception {
        Path file = tempDir.resolve("mapperexception.csv");
        Files.writeString(file, "Name,Age\nAda,36\nGrace,45\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), row -> {
            if (row.valueOrDefault("Name", "").equals("Grace")) {
                throw new IllegalStateException("boom");
            }
            return TabularRowResult.valid(new Person("Ada", 36, null));
        }, rows -> {
        });

        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.validCount()).isEqualTo(1);
        assertThat(result.invalidCount()).isEqualTo(1);
        assertThat(result.errors().get(0).message()).contains("mapper failed");
    }

    @Test
    void treatsNullMapperResultsAsRowErrors() throws Exception {
        Path file = tempDir.resolve("nullresult.csv");
        Files.writeString(file, "Name,Age\nAda,36\n");
        SwingFileImportExport<Person> component = component(defaultColumns(), row -> null, rows -> {
        });

        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.validRows()).isEmpty();
        assertThat(result.invalidCount()).isEqualTo(1);
        assertThat(result.errors().get(0).message()).contains("no result");
    }

    @Test
    void confirmedImportDeliversOnlyValidRowsExactlyOnce() throws Exception {
        Path file = tempDir.resolve("confirm.csv");
        Files.writeString(file, "Name,Age\nAda,36\n,45\nGrace,41\n");
        List<List<Person>> delivered = new ArrayList<>();
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, delivered::add);
        component.setImportConfirmation((path, result) -> true);

        component.importAndMaybeDeliver(file);

        assertThat(delivered).hasSize(1);
        assertThat(delivered.get(0)).containsExactly(
                new Person("Ada", 36, null), new Person("Grace", 41, null));
    }

    @Test
    void cancelledImportNeverCallsTheHandler() throws Exception {
        Path file = tempDir.resolve("cancel.csv");
        Files.writeString(file, "Name,Age\nAda,36\n");
        List<List<Person>> delivered = new ArrayList<>();
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, delivered::add);
        component.setImportConfirmation((path, result) -> false);

        component.importAndMaybeDeliver(file);

        assertThat(delivered).isEmpty();
    }

    @Test
    void anAllInvalidImportDeliversNothingEvenWhenConfirmed() throws Exception {
        Path file = tempDir.resolve("invalid-all.csv");
        Files.writeString(file, "Name,Age\n,36\nGrace,nope\n");
        List<List<Person>> delivered = new ArrayList<>();
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, delivered::add);
        component.setImportConfirmation((path, result) -> true);

        component.importAndMaybeDeliver(file);

        assertThat(delivered).isEmpty();
    }

    @Test
    void xlsxExportRoundTripsThroughImport() throws Exception {
        Path file = tempDir.resolve("people.xlsx");
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });
        List<Person> people = List.of(
                new Person("Ada", 36, null),
                new Person("Grace", 45, null));

        component.exportTo(file, people);
        TabularImportResult<Person> result = component.importFrom(file);

        assertThat(result.errors()).isEmpty();
        assertThat(result.validRows()).containsExactlyElementsOf(people);
    }

    @Test
    void failedExportLeavesAnExistingTargetUntouched() throws Exception {
        Path file = tempDir.resolve("keep.xlsx");
        byte[] original = "original".getBytes(StandardCharsets.UTF_8);
        Files.write(file, original);
        String tooLongForExcel = "H".repeat(40_000);
        SwingFileImportExport<Person> component = component(
                List.of(TabularColumn.of(tooLongForExcel, Person::name)),
                row -> null, rows -> {
                });

        assertThatThrownBy(() -> component.exportTo(file,
                List.of(new Person("Ada", 36, null))))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("too long");

        assertThat(Files.readAllBytes(file)).isEqualTo(original);
    }

    @Test
    void unsupportedExtensionsAreRejected() throws Exception {
        SwingFileImportExport<Person> component = component(defaultColumns(), this::mapPerson, rows -> {
        });

        assertThatThrownBy(() -> component.exportTo(tempDir.resolve("out.txt"), List.of()))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("Unsupported file type");
    }

    @Test
    void duplicateConfiguredHeadersAreRejected() throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        invokeAndWait(() -> {
            try {
                new SwingFileImportExport<Person>().setColumns(List.of(
                        TabularColumn.of("Name", Person::name),
                        TabularColumn.of("Name", Person::age)));
            } catch (Throwable ex) {
                failure.set(ex);
            }
        });

        assertThat(failure.get())
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Duplicate column header");
    }

    @Test
    void snapshotCopiesTheSupplierList() throws Exception {
        SwingFileImportExport<Person> component = new SwingFileImportExport<>();
        AtomicReference<List<Person>> snapshot = new AtomicReference<>();
        List<Person> mutable = new ArrayList<>(List.of(new Person("Ada", 36, null)));
        invokeAndWait(() -> component
                .setColumns(defaultColumns())
                .setItems(() -> mutable));

        snapshot.set(component.snapshotItems());
        mutable.add(new Person("Grace", 45, null));

        assertThat(snapshot.get()).containsExactly(new Person("Ada", 36, null));
    }

    @Test
    void tabularRowsAreHeaderKeyedAndDefensivelyCopied() {
        Map<String, String> source = new LinkedHashMap<>();
        source.put("Name", "Ada");
        source.put("Note", null);
        TabularRow row = TabularRow.of(4, source);

        source.put("Name", "Grace");

        assertThat(row.rowNumber()).isEqualTo(4);
        assertThat(row.value("Name")).contains("Ada");
        assertThat(row.value("Note")).contains("");
        assertThat(row.value("Missing")).isEmpty();
        assertThat(row.hasColumn("Note")).isTrue();
        assertThat(row.headers()).containsExactly("Name", "Note");
    }

    @Test
    void tabularFormatUsesTheFileExtension() throws Exception {
        assertThat(TabularFormat.fromPath(Path.of("a.csv"))).isEqualTo(TabularFormat.CSV);
        assertThat(TabularFormat.fromPath(Path.of("a.XLSX"))).isEqualTo(TabularFormat.XLSX);
        assertThatThrownBy(() -> TabularFormat.fromPath(Path.of("a.xls")))
                .isInstanceOf(TabularException.class);
    }

    private SwingFileImportExport<Person> component(
            List<TabularColumn<Person>> columns,
            TabularRowMapper<Person> mapper,
            Consumer<List<Person>> handler) throws Exception {
        AtomicReference<SwingFileImportExport<Person>> ref = new AtomicReference<>();
        invokeAndWait(() -> ref.set(new SwingFileImportExport<Person>()
                .setColumns(columns)
                .setItems(List::of)
                .setRowMapper(mapper)
                .setImportHandler(handler)));
        return ref.get();
    }

    private List<TabularColumn<Person>> defaultColumns() {
        return List.of(
                TabularColumn.of("Name", Person::name),
                TabularColumn.of("Age", Person::age));
    }

    private TabularRowResult<Person> mapPerson(TabularRow row) {
        String name = row.valueOrDefault("Name", "").trim();
        if (name.isEmpty()) {
            return TabularRowResult.invalid("Name", "Name is required.");
        }
        String ageText = row.valueOrDefault("Age", "").trim();
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            return TabularRowResult.invalid("Age", "Age must be a whole number.");
        }
        if (age < 0) {
            return TabularRowResult.invalid("Age", "Age must not be negative.");
        }
        return TabularRowResult.valid(new Person(name, age, null));
    }

    record Person(String name, int age, BigDecimal balance) {
    }
}
