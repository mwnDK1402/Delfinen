package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public final class TrainingResultsFileHandler {
    private final Path filePath;
    private final SequencedCollection<CorruptRow> corruptRows;

    public TrainingResultsFileHandler(Path filePath) {
        this.filePath = filePath;
        this.corruptRows = new ArrayList<>();
    }

    public void save(List<TrainingResultRow> rows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(TrainingResultCodec.header());
            writer.newLine();
            for (TrainingResultRow row : rows) {
                writer.write(TrainingResultCodec.encode(row));
                writer.newLine();
            }
        }
    }

    public List<TrainingResultRow> load(LocalDate now) throws IOException {
        List<TrainingResultRow> results = new ArrayList<>();

        AtomicInteger rowNumber = new AtomicInteger(1);
        try (Stream<String> rows = Files.lines(filePath).skip(1)) {
            rows.forEach(row -> {
                int rowNo = rowNumber.incrementAndGet();
                try {
                    results.add(TrainingResultCodec.decode(now, row));
                } catch (IllegalArgumentException | DateTimeParseException _) {
                    corruptRows.add(new CorruptRow(rowNo));
                }
            });
        } catch (NoSuchFileException _) {
            // Simply start with no members when no file exists
        }

        return results;
    }

    public SequencedCollection<CorruptRow> getWarnings() {
        return corruptRows;
    }
}
