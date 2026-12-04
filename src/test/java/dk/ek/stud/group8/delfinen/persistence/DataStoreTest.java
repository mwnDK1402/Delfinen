package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.DataStore.LoadWarnings;
import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.assembly.UnloadableMember;
import dk.ek.stud.group8.delfinen.ui.WarningRenderer;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

import static dk.ek.stud.group8.delfinen.persistence.TestDates.YEAR_AGO;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US14 - Filhåndtering af medlemmer")
final class DataStoreTest {
    private static final LocalDate NOW = LocalDate.of(2026, 12, 4);

    @TempDir
    private Path dataDir;

    private LoadResult loadFiles(String members, String trainingResults, String tournamentResults) throws IOException {
        var paths = DataPaths.inDirectory(dataDir);
        if (members != null) Files.writeString(paths.members(), members);
        if (trainingResults != null) Files.writeString(paths.trainingResults(), trainingResults);
        if (tournamentResults != null) Files.writeString(paths.tournamentResults(), tournamentResults);

        var loadRegistry = new MemberRegistry(new Random());
        DataStore store = storageFor(loadRegistry);
        var warnings = store.loadAll(NOW);

        return new LoadResult(loadRegistry.getMembers(), warnings);
    }

    private LoadResult saveAndLoadMembersWithWarning(List<Member> members) throws IOException {
        var saveRegistry = new MemberRegistry(new Random());
        saveRegistry.load(members);
        storageFor(saveRegistry).saveAll();

        var loadRegistry = new MemberRegistry(new Random());
        DataStore storage = storageFor(loadRegistry);
        var warnings = storage.loadAll(NOW);

        return new LoadResult(loadRegistry.getMembers(), warnings);
    }

    private DataStore storageFor(MemberRegistry registry) {
        return new DataStore(registry, dataDir);
    }

    private record LoadResult(Collection<Member> members, LoadWarnings warnings) {
    }

    @DisplayName("Gyldig")
    @Nested
    class Valid {
        @DisplayName("Givet at filerne mangler, når programmet starter, så starter det uden data og går ikke ned.")
        @Test
        void givenNoExistingFiles_whenLaunching_thenNothingIsThrownAndRegistryIsEmpty() {
            // Arrange
            MemberRegistry memberRegistry = new MemberRegistry(new Random());
            var storage = new DataStore(memberRegistry, dataDir);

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
                var result = loadFiles(
                        TestFiles.Members.SAMPLE, TestFiles.TrainingResults.SAMPLE, TestFiles.TournamentResults.SAMPLE
                );

                // Assert
                assertEquals(10, result.members.size());
                assertTrue(result.warnings().isEmpty());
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
                String memberWarnings = WarningRenderer.renderMemberWarnings(result.warnings()).orElse("");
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
            var result = loadFiles(
                    TestFiles.Members.ALL_ROWS_CORRUPTED, TestFiles.TrainingResults.SAMPLE, TestFiles.TournamentResults.SAMPLE
            );
            var loadWarnings = result.warnings;
            var memberRowWarnings = loadWarnings.memberRows();
            var trainingRowWarnings = loadWarnings.trainingRows();
            var memberAssemblyWarnings = loadWarnings.members();

            // Assert
            //assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
            assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
            assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
            assertEquals(10, memberRowWarnings.size(), "All 10 rows should fail");
        }

        @DisplayName("Givet at et resultat hører til en disciplin, svømmeren ikke er aktiv i, når filen indlæses, så afvises rækken som beskadiget.")
        @Test
        void givenAResultInAnInactiveDiscipline_whenTheFileIsLoaded_thenTheMemberFailsToLoad() throws IOException {
            // Arrange
            final int memberId = 274;
            var trainingFile = TestFiles.replaceLine(
                    TestFiles.TrainingResults.SAMPLE, 4, "274\tBREASTSTROKE\t2026-10-05\t3231"
            );

            // Act
            var result = loadFiles(
                    TestFiles.Members.SAMPLE, trainingFile, TestFiles.TournamentResults.SAMPLE
            );
            var loadWarnings = result.warnings;
            var memberRowWarnings = loadWarnings.memberRows();
            var trainingRowWarnings = loadWarnings.trainingRows();
            var memberAssemblyWarnings = loadWarnings.members();
            UnloadableMember warning = memberAssemblyWarnings.getFirst();

            // Assert
            assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
            assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
            //assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
            assertEquals(Activity.Competitive.ResultInInactiveDisciplineException.class, warning.exception().getClass());
            assertEquals(new MemberId(memberId), warning.memberId(), "Member " + memberId + " did not fail");
            assertEquals(1, memberAssemblyWarnings.size(), "Only member " + memberId + " should fail");
        }

        @DisplayName("Givet at en række i filen er beskadiget, når programmet indlæser, " +
                "så springes rækken over, programmet går ikke ned, " +
                "og brugeren får at vide, hvor mange rækker der blev sprunget over.")
        @Nested
        class ReportWarnings {
            @DisplayName("Når én medlemsrække har en ekstra kolonne")
            @Test
            void shouldReportWarning_whenSingleMemberHasExtraColumn() throws IOException {
                // Arrange
                final int lineNo = 6;
                var memberFile = TestFiles.replaceLine(
                        TestFiles.Members.SAMPLE, lineNo, "1567\tSofie Larsen\t1979-09-12\tPASSIVE\t\t2009-01-15\t"
                );

                // Act
                var result = loadFiles(
                        memberFile, TestFiles.TrainingResults.SAMPLE, TestFiles.TournamentResults.SAMPLE
                );
                var loadWarnings = result.warnings;
                var memberRowWarnings = loadWarnings.memberRows();
                var trainingRowWarnings = loadWarnings.trainingRows();
                var memberAssemblyWarnings = loadWarnings.members();
                int warningLineNo = memberRowWarnings.getFirst().lineNo();

                // Assert
                //assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(lineNo, warningLineNo, "Line " + lineNo + " did not fail");
                assertEquals(1, memberRowWarnings.size(), "Only line " + lineNo + " should fail");
            }

            @DisplayName("Når ét medlem har en registreringsdato i fremtiden")
            @Test
            void shouldReportWarning_whenSingleMemberHasFutureBirthDate() throws IOException {
                // Arrange
                int memberId = 1567;
                var memberFile = TestFiles.replaceLine(
                        TestFiles.Members.SAMPLE, 6, "1567\tSofie Larsen\t1979-09-12\tPASSIVE\t\t2029-01-15"
                );

                // Act
                var result = loadFiles(
                        memberFile, TestFiles.TrainingResults.SAMPLE, TestFiles.TournamentResults.SAMPLE
                );
                var loadWarnings = result.warnings;
                var memberRowWarnings = loadWarnings.memberRows();
                var trainingRowWarnings = loadWarnings.trainingRows();
                var memberAssemblyWarnings = loadWarnings.members();
                MemberId warningMemberId = memberAssemblyWarnings.getFirst().memberId();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
                //assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(new MemberId(memberId), warningMemberId, "Member " + memberId + " did not fail");
                assertEquals(1, memberAssemblyWarnings.size(), "Only member " + memberId + " should fail");
            }

            @DisplayName("Når ét resultat har en ugyldig disciplin")
            @Test
            void shouldReportWarning_whenSingleResultHasInvalidDiscipline() throws IOException {
                // Arrange
                final int lineNo = 3;
                var trainingFile = TestFiles.replaceLine(
                        TestFiles.TrainingResults.SAMPLE, lineNo, "274\tCRAUL\t2026-10-05\t3231"
                );

                // Act
                var result = loadFiles(
                        TestFiles.Members.SAMPLE, trainingFile, TestFiles.TournamentResults.SAMPLE
                );
                var loadWarnings = result.warnings;
                var memberRowWarnings = loadWarnings.memberRows();
                var trainingRowWarnings = loadWarnings.trainingRows();
                var memberAssemblyWarnings = loadWarnings.members();
                int warningLineNo = trainingRowWarnings.getFirst().lineNo();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(lineNo, warningLineNo, "Line " + lineNo + " did not fail");
                assertEquals(1, trainingRowWarnings.size(), "Only line " + lineNo + " should fail");
            }

            @Disabled(value = "Vi understøtter ikke at identificere dubletter endnu")
            @DisplayName("Når ét resultat er duplikeret")
            @Test
            void shouldReportWarning_whenSingleResultIsDuplicated() throws IOException {
                // Arrange
                final int lineNo = 4;
                var trainingFile = TestFiles.replaceLine(
                        TestFiles.TrainingResults.SAMPLE, lineNo, """
                                1042\tBACKCRAWL\t2026-11-02\t2834
                                1042\tBACKCRAWL\t2026-11-02\t2834"""
                );

                // Act
                var result = loadFiles(
                        TestFiles.Members.SAMPLE, trainingFile, TestFiles.TournamentResults.SAMPLE
                );
                var loadWarnings = result.warnings;
                var memberRowWarnings = loadWarnings.memberRows();
                var trainingRowWarnings = loadWarnings.trainingRows();
                var memberAssemblyWarnings = loadWarnings.members();
                int warningLineNo = trainingRowWarnings.getFirst().lineNo();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(lineNo, warningLineNo, "Line " + lineNo + " did not fail");
                assertEquals(1, trainingRowWarnings.size(), "Only line " + lineNo + " should fail");
            }

            @DisplayName("Når ét resultat er ufuldstændig")
            @ParameterizedTest(name = "Row {0} - {1}")
            @CsvSource(value = {
                    "5,2019\tCRAWL\t\t3377",
                    "6,2019\tBREASTSTROKE\t2026-09-28\t"
            })
            void shouldReportWarning_whenSingleResultIsIncomplete(int lineNo, String newLine) throws IOException {
                // Arrange
                var trainingFile = TestFiles.replaceLine(TestFiles.TrainingResults.SAMPLE, lineNo, newLine);

                // Act
                var result = loadFiles(
                        TestFiles.Members.SAMPLE, trainingFile, TestFiles.TournamentResults.SAMPLE
                );
                var loadWarnings = result.warnings;
                var memberRowWarnings = loadWarnings.memberRows();
                var trainingRowWarnings = loadWarnings.trainingRows();
                var memberAssemblyWarnings = loadWarnings.members();
                var warningLineNo = trainingRowWarnings.getFirst().lineNo();

                // Assert
                assertTrue(memberRowWarnings.isEmpty(), () -> WarningRenderer.renderMemberRowWarnings(loadWarnings).orElse(""));
                //assertTrue(trainingRowWarnings.isEmpty(), () -> WarningRenderer.renderTrainingRowWarnings(loadWarnings).orElse(""));
                assertTrue(memberAssemblyWarnings.isEmpty(), () -> WarningRenderer.renderMemberWarnings(loadWarnings).orElse(""));
                assertEquals(lineNo, warningLineNo, "Line " + lineNo + " did not fail");
                assertEquals(1, trainingRowWarnings.size(), "Only lines " + lineNo + " should fail");
            }
        }
    }

    @DisplayName("Stævneresultater")
    @Nested
    class TournamentResults {
        @DisplayName("Givet at jeg har registreret et stævneresultat, " +
                "når jeg lukker (eller det crasher) og genstarter programmet, " +
                "så er stævnenavn, dato, disciplin, placering og tid der stadig.")
        @Nested
        class US10bCriterion1 {
            @DisplayName("Gem og indlæs med stævneresultater")
            @Test
            void shouldLoadUnchanged_givenCompetitiveMemberAndTwoTournamentResults() throws IOException {
                // Arrange
                var members = List.of(
                        TestMembers.competitive(1, "Mathias", List.of(
                                TestTournamentResults.of(YEAR_AGO, 89_12, Discipline.CRAWL, TestTournamentResults.TOURNAMENT_1, 1),
                                TestTournamentResults.of(YEAR_AGO, 98_54, Discipline.BREASTSTROKE, TestTournamentResults.TOURNAMENT_1, 2),
                                TestTournamentResults.of(NOW, 94_85, Discipline.CRAWL, TestTournamentResults.TOURNAMENT_2, 4)
                        ))
                );

                // Act
                var load = saveAndLoadMembersWithWarning(members);

                // Assert
                assertEquals(members, load.members());
            }
        }

        @DisplayName("Givet at en række i filen er beskadiget (f.eks. placering abc eller manglende kolonne), " +
                "når programmet indlæser, så springes rækken over, programmet går ikke ned, og brugeren får at vide, " +
                "hvor mange rækker der blev sprunget over.")
        @Nested
        class US10bCriterion2 {
            @DisplayName("Manglende kolonne")
            @ParameterizedTest(name = "Placement {0} afvises")
            @ValueSource(strings = {
                    "abc",
                    "0"
            })
            void shouldReportWarning_givenInvalidPlacement(String placement) throws IOException {
                // Arrange
                final int lineNo = 2;
                var tournamentFile = TestFiles.replaceLine(
                        TestFiles.TournamentResults.SAMPLE, lineNo, "274	CRAWL	2024-03-16	3412	Københavns Forårsstævne	" + placement
                );

                // Act
                var load = loadFiles(TestFiles.Members.SAMPLE, TestFiles.TrainingResults.SAMPLE, tournamentFile);
                List<CorruptRow> warnings = load.warnings().tournamentRows();

                // Assert
                assertLineNoWarning(lineNo, warnings);
            }

            @DisplayName("Ugyldig disciplin")
            @ParameterizedTest(name = "Disciplin {0} afvises")
            @ValueSource(strings = {
                    "",
                    "CRAUL",
                    " BREASTSTROKE"
            })
            void shouldReportWarning_givenInvalidDiscipline(String discipline) throws IOException {
                // Arrange
                final int lineNo = 2;
                var tournamentFile = TestFiles.replaceLine(
                        TestFiles.TournamentResults.SAMPLE, lineNo, "274	" + discipline + "	2024-03-16	3412	Københavns Forårsstævne	3"
                );

                // Act
                var load = loadFiles(TestFiles.Members.SAMPLE, TestFiles.TrainingResults.SAMPLE, tournamentFile);
                List<CorruptRow> warnings = load.warnings().tournamentRows();

                // Assert
                assertLineNoWarning(lineNo, warnings);
            }

            @DisplayName("Ugyldigt medlemsnummer")
            @ParameterizedTest(name = "Medlemsnummer {0} afvises")
            @ValueSource(strings = {
                    "",
                    "   ",
                    "abc",
                    "\t",
                    "0",
                    "-1"
            })
            void shouldReportWarning_givenInvalidMemberId(String memberId) throws IOException {
                // Arrange
                final int lineNo = 2;
                var tournamentFile = TestFiles.replaceLine(
                        TestFiles.TournamentResults.SAMPLE, lineNo, memberId + "	CRAWL	2024-03-16	3412	Københavns Forårsstævne	3"
                );

                // Act
                var load = loadFiles(TestFiles.Members.SAMPLE, TestFiles.TrainingResults.SAMPLE, tournamentFile);
                List<CorruptRow> warnings = load.warnings().tournamentRows();

                // Assert
                assertLineNoWarning(lineNo, warnings);
            }

            @DisplayName("Ugyldig dato")
            @ParameterizedTest(name = "Dato {0} afvises")
            @ValueSource(strings = {
                    "",
                    "   ",
                    "abc",
                    "\t",
                    "2126-01-01",
                    "01-01-2024"
            })
            void shouldReportWarning_givenInvalidDate(String date) throws IOException {
                // Arrange
                final int lineNo = 2;
                var tournamentFile = TestFiles.replaceLine(
                        TestFiles.TournamentResults.SAMPLE, lineNo, "274	CRAWL	" + date + "	3412	Københavns Forårsstævne	3"
                );

                // Act
                var load = loadFiles(TestFiles.Members.SAMPLE, TestFiles.TrainingResults.SAMPLE, tournamentFile);
                List<CorruptRow> warnings = load.warnings().tournamentRows();

                // Assert
                assertLineNoWarning(lineNo, warnings);
            }

            private static void assertLineNoWarning(int lineNo, List<CorruptRow> warnings) {
                CorruptRow warning = warnings.getFirst();
                assertEquals(lineNo, warning.lineNo());
                assertEquals(1, warnings.size());
            }
        }
    }
}
