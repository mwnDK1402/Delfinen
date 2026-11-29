package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

final class MemberFileHandler {
    private final Path filePath;
    private int skippedLineCount;

    public MemberFileHandler(Path filePath) {
        this.filePath = Objects.requireNonNull(filePath);
    }

    public void save(List<Member> members) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(MemberCodec.header());
            writer.newLine();
            for (Member m : members) {
                writer.write(MemberCodec.encode(m));
                writer.newLine();
            }
        }
    }

    public List<MemberRow> load() throws IOException {
        ArrayList<MemberRow> members = new ArrayList<>();
        skippedLineCount = 0;

        try (Stream<String> lines = Files.lines(filePath).skip(1)) {
            lines.forEach(row -> {
                try {
                    members.add(MemberCodec.decode(row));
                } catch (IllegalArgumentException | DateTimeParseException _) {
                    skippedLineCount++;
                }
            });
        } catch (NoSuchFileException _) {
            // Simply start with no members when no file exists
        }

        return members;
    }

    public int getSkippedLineCount() {
        return skippedLineCount;
    }

    public String getWarnings() {
        return switch (skippedLineCount) {
            case 0 -> "";
            case 1 -> "Data for ét medlem var korrupt og kunne ikke indlæses";
            default -> "Data for " + skippedLineCount + " medlemmer var korrupt og kunne ikke indlæses";
        };
    }
}
