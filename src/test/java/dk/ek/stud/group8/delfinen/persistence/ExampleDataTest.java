package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.Main;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Eksempeldata")
class ExampleDataTest {
    @TempDir
    private Path tempDir;

    @DisplayName("Eksempelfiler skal kopieres hvis datamappen ikke eksisterer")
    @Test
    void shouldSeed_whenNoDataDirectoryExists() {
        // Arrange
        var dataDir = tempDir.resolve("data/");
        var exampleData = new ExampleData(dataDir);

        // Act
        var shouldSeed = exampleData.shouldSeed();

        // Assert
        assertTrue(shouldSeed);
    }

    @DisplayName("Eksempelfiler skal kopieres hvis datamappen ikke eksisterer")
    @Test
    void shouldNotSeed_whenDataDirectoryExists() throws IOException {
        // Arrange
        var dataDir = tempDir.resolve("data/");
        var exampleData = new ExampleData(dataDir);
        Files.createDirectory(dataDir);

        // Act
        var shouldSeed = exampleData.shouldSeed();

        // Assert
        assertFalse(shouldSeed);
    }

    private static List<String> seedFiles() {
        return DataPaths.inDirectory(Main.DATA_DIR).all().stream().map(p -> p.getFileName().toString()).toList();
    }

    @DisplayName("Kopierede eksempelfiler er identiske med de originale")
    @ParameterizedTest(name = "{0} kopieres")
    @MethodSource("seedFiles")
    void shouldCopySeedFile_whenSeeding(String seedFileName) throws IOException {
        // Arrange
        var dataDir = tempDir.resolve("data/");
        var exampleData = new ExampleData(dataDir);

        // Act
        exampleData.seedIfFirstRun();

        // Assert
        try (InputStream in = ExampleData.class.getResourceAsStream("/seed/" + seedFileName)) {
            assertNotNull(in);
            byte[] expected = in.readAllBytes();
            var actual = Files.readAllBytes(dataDir.resolve(seedFileName));
            assertArrayEquals(expected, actual);
        }
    }
}