package com.example.pms_java.Presentation.Components.FileImportExport;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvTabularCodecTest {

    @TempDir
    Path tempDir;

    private final CsvTabularCodec codec = new CsvTabularCodec();

    @Test
    void roundTripsQuotesCommasNewlinesUnicodeAndEmptyValues() throws IOException {
        Path file = tempDir.resolve("data.csv");
        List<String> headers = List.of("Name", "Note", "Empty");
        List<List<String>> rows = List.of(
                List.of("A, B", "He said \"hi\"", ""),
                List.of("Line\nbreak", "naïve ✓", ""));

        codec.write(file, headers, rows);
        TabularCodec.Result result = codec.read(file);

        assertThat(result.headers()).containsExactlyElementsOf(headers);
        assertThat(result.errors()).isEmpty();
        assertThat(result.rows()).hasSize(2);
        assertThat(result.rows().get(0).rowNumber()).isEqualTo(2);
        assertThat(result.rows().get(0).values()).containsExactlyElementsOf(rows.get(0));
        assertThat(result.rows().get(1).rowNumber()).isEqualTo(3);
        assertThat(result.rows().get(1).values()).containsExactlyElementsOf(rows.get(1));
    }

    @Test
    void readsUtf8WithBom() throws IOException {
        Path file = tempDir.resolve("bom.csv");
        Files.writeString(file, "\uFEFFName,Age\nZoë,31\n", StandardCharsets.UTF_8);

        TabularCodec.Result result = codec.read(file);

        assertThat(result.headers()).containsExactly("Name", "Age");
        assertThat(result.rows()).hasSize(1);
        assertThat(result.rows().get(0).values()).containsExactly("Zoë", "31");
    }

    @Test
    void rejectsAnEmptyFile() throws IOException {
        Path file = Files.writeString(tempDir.resolve("empty.csv"), "");

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void rejectsAHeaderOnlyFile() throws IOException {
        Path file = Files.writeString(tempDir.resolve("header.csv"), "Name,Age\n");

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("no data rows");
    }

    @Test
    void rejectsDuplicateHeaders() throws IOException {
        Path file = Files.writeString(tempDir.resolve("duplicate.csv"), "Name,Name\nA,B\n");

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("Duplicate CSV header");
    }

    @Test
    void rejectsBlankHeaders() throws IOException {
        Path file = Files.writeString(tempDir.resolve("blank.csv"), "Name,,Age\nA,B,C\n");

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("blank");
    }

    @Test
    void reportsMalformedRecordWithItsSourceRowNumber() throws IOException {
        Path file = Files.writeString(tempDir.resolve("short.csv"), "Name,Age\nAda\nGrace,45\n");

        TabularCodec.Result result = codec.read(file);

        assertThat(result.headers()).containsExactly("Name", "Age");
        assertThat(result.errors()).hasSize(1);
        TabularRowError error = result.errors().get(0);
        assertThat(error.rowNumber()).isEqualTo(2);
        assertThat(error.message()).contains("Expected 2");
        assertThat(result.rows()).hasSize(1);
        assertThat(result.rows().get(0).rowNumber()).isEqualTo(3);
    }

    @Test
    void skipsBlankRowsButKeepsSourceNumbers() throws IOException {
        Path file = Files.writeString(tempDir.resolve("blanks.csv"),
                "Name,Age\n\nAda,36\n\n");

        TabularCodec.Result result = codec.read(file);

        assertThat(result.rows()).hasSize(1);
        assertThat(result.rows().get(0).rowNumber()).isEqualTo(3);
    }

    @Test
    void rejectsMalformedUtf8InsteadOfReplacingBytes() throws IOException {
        Path file = tempDir.resolve("bad-utf8.csv");
        Files.write(file, new byte[] {'N', 'a', 'm', 'e', '\n', (byte) 0xC3, (byte) 0x28, '\n'});

        assertThatThrownBy(() -> codec.read(file))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("CSV");
    }

    @Test
    void reportsANonExistentFile() {
        assertThatThrownBy(() -> codec.read(tempDir.resolve("missing.csv")))
                .isInstanceOf(TabularException.class)
                .hasMessageContaining("does not exist");
    }
}
