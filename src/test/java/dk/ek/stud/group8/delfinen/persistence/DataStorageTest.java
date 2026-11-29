package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("US14 - Filhåndtering af medlemmer")
final class DataStorageTest {
    private static final LocalDate now = LocalDate.of(2026, 1, 1);

    @TempDir
    private Path tempDir;

    @DisplayName("Indlæsning uden eksisterende filer virker")
    @Test
    void shouldLoad_withoutExistingFiles() {
        // Arrange
        Path dataDir = tempDir.resolve("first_load");
        var storage = new DataStorage(new MemberRegistry(new Random()), dataDir);

        // Act
        assertDoesNotThrow(() -> storage.loadAll(now));
    }

    @DisplayName("Gemte medlemmer bliver indlæst")
    @Test
    void shouldLoadSameMembers_afterSavingFile() throws IOException {
        // Arrange
        var members = List.of(
                new Member(
                        now,
                        new MemberId(1),
                        "Mathias",
                        LocalDate.of(1999, 2, 14),
                        new MembershipType.Active(
                                new ActivityType.Competitive(
                                        Map.ofEntries(
                                                Map.entry(Discipline.BUTTERFLY, TrainingResult.NONE),
                                                Map.entry(Discipline.BACKCRAWL, TrainingResult.NONE)
                                        )
                                )),
                        now),
                new Member(
                        now,
                        new MemberId(2),
                        "Isabella",
                        LocalDate.of(2002, 5, 6),
                        new MembershipType.Passive(),
                        now)
        );
        Path dataDir = tempDir.resolve("save_then_load");
        Path membersFile = dataDir.resolve("medlemmer.tsv");
        Path resultsFile = dataDir.resolve("resultater.tsv");
        Files.createDirectories(dataDir);

        MemberRegistry firstRegistry = new MemberRegistry(new Random());
        MemberRegistry secondRegistry = new MemberRegistry(new Random());

        var firstStorage = new DataStorage(firstRegistry, dataDir);
        var secondStorage = new DataStorage(secondRegistry, dataDir);

        // Act
        firstRegistry.load(members);
        firstStorage.saveAll();
        System.out.println(membersFile.getFileName());
        System.out.println(Files.readString(membersFile));
        System.out.println(resultsFile.getFileName());
        System.out.println(Files.readString(resultsFile));
        secondStorage.loadAll(now);
        var loadedMembers = secondRegistry.getMembers();

        // Assert
        assertEquals(new HashSet<>(members), new HashSet<>(loadedMembers), secondStorage.getWarnings());
        assertEquals(members.size(), loadedMembers.size());
    }
}