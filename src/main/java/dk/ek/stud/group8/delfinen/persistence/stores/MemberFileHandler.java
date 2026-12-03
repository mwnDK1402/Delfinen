package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRowCodec;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

public final class MemberFileHandler {
    private final Path filePath;
    private final SequencedCollection<CorruptRow> corruptRows;

    public MemberFileHandler(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
        corruptRows = new ArrayList<>();
    }

    public void save(List<MemberRow> memberRows) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(MemberRowCodec.header());
            writer.newLine();
            for (MemberRow m : memberRows) {
                writer.write(MemberRowCodec.encode(m));
                writer.newLine();
            }
        }
    }

    public List<MemberRow> load() throws IOException {
        List<MemberRow> members = new ArrayList<>();
        corruptRows.clear();

        AtomicInteger rowNumber = new AtomicInteger(1);
        try (Stream<String> rows = Files.lines(filePath).skip(1)) {
            rows.forEach(row -> {
                var rowNo = rowNumber.incrementAndGet();
                try {
                    members.add(MemberRowCodec.decode(row));
                } catch (IllegalArgumentException | DateTimeParseException _) {
                    corruptRows.add(new CorruptRow(rowNo));
                }
            });
        } catch (NoSuchFileException _) {
            // Simply start with no members when no file exists
        }

        return members;
    }

    public SequencedCollection<CorruptRow> getWarnings() {
        return corruptRows;
    }
}
