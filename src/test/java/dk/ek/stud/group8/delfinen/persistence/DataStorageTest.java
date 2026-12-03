package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.MemberRegistry;
import dk.ek.stud.group8.delfinen.persistence.DataStorage.LoadWarnings;
import dk.ek.stud.group8.delfinen.persistence.assembly.UnloadableMember;
import dk.ek.stud.group8.delfinen.ui.WarningRenderer;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US14 - Filhåndtering af medlemmer")
final class DataStorageTest {
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);

    @TempDir
    private Path dataDir;

    private LoadResult loadFiles(String members, String results) throws IOException {
        var paths = DataPaths.inDirectory(dataDir);
        if (members != null) Files.writeString(paths.members(), members);
        if (results != null) Files.writeString(paths.trainingResults(), results);

        var loadRegistry = new MemberRegistry(new Random());
        DataStorage storage = storageFor(loadRegistry);
        storage.loadAll(NOW);

        return new LoadResult(loadRegistry.getMembers(), storage.getLoadWarnings());
    }

    private LoadResult saveAndLoadMembersWithWarning(List<Member> members) throws IOException {
        var saveRegistry = new MemberRegistry(new Random());
        saveRegistry.load(members);
        storageFor(saveRegistry).saveAll();

        var loadRegistry = new MemberRegistry(new Random());
        DataStorage storage = storageFor(loadRegistry);
        storage.loadAll(NOW);

        return new LoadResult(loadRegistry.getMembers(), storage.getLoadWarnings());
    }

    private DataStorage storageFor(MemberRegistry registry) {
        return new DataStorage(registry, dataDir);
    }

    private record LoadResult(Collection<Member> members, Optional<LoadWarnings> warnings) {
    }

    @DisplayName("Gyldig")
    @Nested
    class Valid {
        @DisplayName("Givet at filerne mangler, når programmet starter, så starter det uden data og går ikke ned.")
        @Test
        void givenNoExistingFiles_whenLaunching_thenNothingIsThrownAndRegistryIsEmpty() {
            // Arrange
            MemberRegistry memberRegistry = new MemberRegistry(new Random());
            var storage = new DataStorage(memberRegistry, dataDir);

            // Act + Assert
            assertDoesNotThrow(() -> storage.loadAll(NOW));
            assertTrue(memberRegistry.getMembers().isEmpty());
        }

        @DisplayName("Givet at jeg har registreret data, når jeg lukker og genstarter programmet, så er den der stadig.")
        @Nested
        class HappyPath {
            @DisplayName("Eksempeldata bliver indlæst")
            @Test
            void givenExampleData_whenLoading_theNumberOfMembersMatches() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.SAMPLE, TestFiles.Results.SAMPLE);

                // Assert
                assertEquals(10, result.members.size());
            }

            @DisplayName("Gemte medlemmer bliver indlæst")
            @Test
            void shouldLoadSameMembers_afterSavingFile() throws IOException {
                // Arrange
                var members = List.of(
                        TestMembers.competitive(1, "Mathias", Set.of(Discipline.CRAWL, Discipline.BREASTSTROKE)),
                        TestMembers.passive(2, "Isabella")
                );

                // Act
                var result = saveAndLoadMembersWithWarning(members);

                // Assert
                String memberWarnings = result.warnings
                        .flatMap(WarningRenderer::renderMemberWarnings)
                        .orElse("");
                assertEquals(new HashSet<>(members), new HashSet<>(result.members), memberWarnings);
                assertEquals(members.size(), result.members.size());
            }

            @DisplayName("Gyldige medlemmer har ingen advarsler")
            @Test
            void shouldHaveNoErrors_givenValidMembers() throws IOException {
                // Arrange
                var members = List.of(
                        TestMembers.competitive(1, "Mathias", Set.of(Discipline.CRAWL, Discipline.BREASTSTROKE)),
                        TestMembers.passive(2, "Isabella")
                );

                // Act
                var result = saveAndLoadMembersWithWarning(members);

                // Assert
                assertTrue(result.warnings.isEmpty());
            }
        }
    }

    @DisplayName("Ugyldig")
    @Nested
    class Invalid {
        @DisplayName("Når alle medlemsrækker er korrupte")
        @Test
        void shouldReturnNoMembers_whenAllMembersAreCorrupt() throws IOException {
            // Act
            var result = loadFiles(TestFiles.Members.ALL_ROWS_CORRUPTED, TestFiles.Results.SAMPLE);
            var loadWarnings = result.warnings.orElseThrow();
            var memberRowWarnings = loadWarnings.memberRows();
            var resultRowWarnings = loadWarnings.resultRows();
            var memberAssemblyWarnings = loadWarnings.members();

            // Assert
            //assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
            assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
            assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
            assertEquals(10, memberRowWarnings.size(), "All 10 lines should fail");
        }

        @DisplayName("Givet at et resultat hører til en disciplin, svømmeren ikke er aktiv i, når filen indlæses, så afvises rækken som beskadiget.")
        @Test
        void givenAResultInAnInactiveDiscipline_whenTheFileIsLoaded_thenTheMemberFailsToLoad() throws IOException {
            // Act
            var result = loadFiles(TestFiles.Members.SAMPLE, TestFiles.Results.ROW_THREE_INACTIVE_DISCIPLINE);
            var loadWarnings = result.warnings.orElseThrow();
            var memberRowWarnings = loadWarnings.memberRows();
            var resultRowWarnings = loadWarnings.resultRows();
            var memberAssemblyWarnings = loadWarnings.members();
            UnloadableMember warning = memberAssemblyWarnings.getFirst();

            // Assert
            assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
            assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
            //assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
            assertEquals(Member.ResultInInactiveDisciplineException.class, warning.exception().getClass());
            assertEquals(new MemberId(274), warning.memberId(), "Member 274 did not fail");
            assertEquals(1, memberAssemblyWarnings.size(), "Only member 274 should fail");
        }

        @DisplayName("Givet at en række i filen er beskadiget, når programmet indlæser, " +
                "så springes rækken over, programmet går ikke ned, " +
                "og brugeren får at vide, hvor mange rækker der blev sprunget over.")
        @Nested
        class ReportWarnings {
            @DisplayName("Når én medlemsrække har en ekstra kolonne")
            @Test
            void shouldReportWarning_whenSingleMemberHasExtraColumn() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.ROW_SIX_EXTRA_TAB, TestFiles.Results.SAMPLE);
                var loadWarnings = result.warnings.orElseThrow();
                var memberRowWarnings = loadWarnings.memberRows();
                var resultRowWarnings = loadWarnings.resultRows();
                var memberAssemblyWarnings = loadWarnings.members();

                // Assert
                //assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(6, memberRowWarnings.getFirst().lineNo(), "Line 6 did not fail");
                assertEquals(1, memberRowWarnings.size(), "Only line 6 should fail");
            }

            @DisplayName("Når ét medlem har en registreringsdato i fremtiden")
            @Test
            void shouldReportWarning_whenSingleMemberHasFutureBirthDate() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.ROW_SIX_FUTURE_JOIN_DATE, TestFiles.Results.SAMPLE);
                var loadWarnings = result.warnings.orElseThrow();
                var memberRowWarnings = loadWarnings.memberRows();
                var resultRowWarnings = loadWarnings.resultRows();
                var memberAssemblyWarnings = loadWarnings.members();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
                //assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(new MemberId(1567), memberAssemblyWarnings.getFirst().memberId(), "Member 1567 did not fail");
                assertEquals(1, memberAssemblyWarnings.size(), "Only member 1567 should fail");
            }

            @DisplayName("Når ét resultat har en ugyldig disciplin")
            @Test
            void shouldReportWarning_whenSingleResultHasInvalidDiscipline() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.SAMPLE, TestFiles.Results.ROW_TWO_INVALID_DISCIPLINE);
                var loadWarnings = result.warnings.orElseThrow();
                var memberRowWarnings = loadWarnings.memberRows();
                var resultRowWarnings = loadWarnings.resultRows();
                var memberAssemblyWarnings = loadWarnings.members();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(2, resultRowWarnings.getFirst().lineNo(), "Line 2 did not fail");
                assertEquals(1, resultRowWarnings.size(), "Only line 2 should fail");
            }

            @Disabled(value = "Vi understøtter ikke at identificere dubletter endnu")
            @DisplayName("Når ét resultat er duplikeret")
            @Test
            void shouldReportWarning_whenSingleResultIsDuplicated() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.SAMPLE, TestFiles.Results.ROW_THREE_DUPE);
                var loadWarnings = result.warnings.orElseThrow();
                var memberRowWarnings = loadWarnings.memberRows();
                var resultRowWarnings = loadWarnings.resultRows();
                var memberAssemblyWarnings = loadWarnings.members();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(3, resultRowWarnings.getFirst().lineNo(), "Line 3 did not fail");
                assertEquals(1, resultRowWarnings.size(), "Only line 3 should fail");
            }

            @DisplayName("Når ét resultat er ufuldstændig")
            @Test
            void shouldReportWarning_whenSingleResultIsIncomplete() throws IOException {
                // Act
                var result = loadFiles(TestFiles.Members.SAMPLE, TestFiles.Results.ROW_FOUR_INCOMPLETE_RESULT);
                var loadWarnings = result.warnings.orElseThrow();
                var memberRowWarnings = loadWarnings.memberRows();
                var resultRowWarnings = loadWarnings.resultRows();
                var memberAssemblyWarnings = loadWarnings.members();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(resultRowWarnings.isEmpty(), () -> WarningRenderer.renderResultRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(4, resultRowWarnings.getFirst().lineNo(), "Line 4 did not fail");
                assertEquals(1, resultRowWarnings.size(), "Only line 4 should fail");
            }
        }
    }
}
