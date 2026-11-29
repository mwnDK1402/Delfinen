package dk.ek.stud.group8.delfinen.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TsvWriterTest {

    @TempDir
    File tempDir;

    @Test
    @DisplayName("Celler skrives adskilt af tabulator, og rækker slutter med linjeskift")
    void write_separatesCellsWithTabs() throws Exception {
        File file = new File(tempDir, "test.tsv");

        TsvWriter.write(file.getPath(), List.of("a", "b"), List.of(List.of("1", "2")));

        assertEquals("a\tb\n1\t2\n", Files.readString(file.toPath()));
    }

    @Test
    @DisplayName("Celle med tabulator afvises, og ingen fil oprettes")
    void write_rejectsTabInCell() {
        File file = new File(tempDir, "test.tsv");
        List<List<String>> rows = List.of(List.of("ok", "ok"), List.of("har\ttab", "ok"));

        assertThrows(IllegalArgumentException.class,
                () -> TsvWriter.write(file.getPath(), List.of("a", "b"), rows));

        assertFalse(file.exists());
    }

    @ParameterizedTest(name = "Celle med linjeskift afvises: {0}")
    @ValueSource(strings = {"linje1\nlinje2", "linje1\rlinje2", "linje1\r\nlinje2"})
    @DisplayName("Celle med linjeskift afvises")
    void write_rejectsNewlineInCell(String badCell) {
        File file = new File(tempDir, "test.tsv");
        List<List<String>> rows = List.of(List.of(badCell, "ok"));

        assertThrows(IllegalArgumentException.class,
                () -> TsvWriter.write(file.getPath(), List.of("a", "b"), rows));

        assertFalse(file.exists());
    }
}