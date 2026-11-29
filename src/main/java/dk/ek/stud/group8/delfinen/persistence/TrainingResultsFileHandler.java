package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.ActivityType;
import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MembershipType;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

final class TrainingResultsFileHandler {
    private final Path filePath;
    private final List<String> corruptRows;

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

        try (Stream<String> rows = Files.lines(filePath).skip(1)) {
            rows.forEach(row -> {
                try {
                    results.add(TrainingResultCodec.decode(now, row));
                } catch (IllegalArgumentException | DateTimeParseException _) {
                    corruptRows.add(row);
                }
            });
        } catch (NoSuchFileException _) {
            // Simply start with no members when no file exists
        }

        return results;
    }
}
