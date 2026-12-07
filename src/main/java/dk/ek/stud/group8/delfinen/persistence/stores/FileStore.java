package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.DsvConfig;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public abstract class FileStore<R> {
    protected final Path filePath;

    public FileStore(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    public void save(List<R> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(header());
            writer.newLine();
            for (R row : rows) {
                writer.write(encode(row));
                writer.newLine();
            }
        }
    }

    public LoadResult<R> load(LocalDate now) throws IOException {
        var result = new LoadResult<R>(new ArrayList<>(), new ArrayList<>());

        try (Stream<String> file = Files.lines(filePath).skip(1)) {
            var rows = file.toList();
            var lineNo = DsvConfig.FIRST_ROW_LINE;
            for (var row : rows) {
                decode(now, result, lineNo++, row);
            }
        } catch (NoSuchFileException _) {
            // Simply start with no members when no file exists
        }

        return result;
    }

    protected abstract String header();

    protected abstract String encode(R row);

    protected abstract void decode(LocalDate now, LoadResult<R> result, int lineNo, String row);

    public record LoadResult<R>(List<R> rows, List<CorruptRow> corrupt) {
    }
}
