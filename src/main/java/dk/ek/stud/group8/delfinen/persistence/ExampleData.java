package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.Main;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public final class ExampleData {
    static final List<String> SEED_FILES = List.of("medlemmer.tsv", "resultater.tsv");
    private final Path dataDirectory;
    private final DataPaths paths;

    public ExampleData(Path dataDirectory) {
        this.dataDirectory = Objects.requireNonNull(dataDirectory);
        paths = DataPaths.inDirectory(dataDirectory);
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
        for (Path path : List.of(paths.members(), paths.trainingResults())) {
            var fileName = path.getFileName().toString();
            try (InputStream in = ExampleData.class.getResourceAsStream("/seed/" + fileName)) {
                if (in == null) {
                    throw new IOException("Missing seed file: " + fileName);
                }
                Files.copy(in, path);
            }
        }
    }
}
