package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.Main;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ExampleData {
    static final List<String> SEED_FILES = List.of("medlemmer.tsv", "resultater.tsv");
    private final Path dataDirectory;

    public ExampleData(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    static void main() throws IOException {
        new ExampleData(Main.DATA_DIR).seedIfFirstRun();
    }

    public void seedIfFirstRun() throws IOException {
        if (shouldSeed()) {
            Files.createDirectories(dataDirectory);
            seed();
        }
    }

    boolean shouldSeed() {
        return !Files.exists(dataDirectory);
    }

    private void seed() throws IOException {
        for (String fileName : SEED_FILES) {
            try (InputStream in = ExampleData.class.getResourceAsStream("/seed/" + fileName)) {
                if (in == null) {
                    throw new IOException("Missing seed file: " + fileName);
                }
                Files.copy(in, dataDirectory.resolve(fileName));
            }
        }
    }
}
