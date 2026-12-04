package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("US7 + US10 + US14 - Extra TSV-rækker for konkurrencesvømmere")
final class SwimResultCodecTest {
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);
    private static final LocalDate YEAR_AGO = LocalDate.of(2025, 1, 1);
    private static final LocalDate TWENTY_YEARS_AGO = LocalDate.of(2006, 1, 1);
    private static final LocalDate NEXT_YEAR = LocalDate.of(2027, 1, 1);

    @DisplayName("Træningsresultater")
    @Nested
    class TrainingResultTest {
        private static final TrainingResultRow testRow = new TrainingResultRow(
                new MemberId(1),
                Discipline.BREASTSTROKE,
                new TrainingResult(
                        NOW,
                        LocalDate.of(2025, 11, 15),
                        Duration.ofSeconds(123)));

        @DisplayName("Gyldige")
        @Nested
        class Valid {
            @DisplayName("TSV-header har bestemte kolonnenavne")
            @Test
            void shouldReturnHeaders_inExactFormat() {
                // Arrange
                var expectedHeader = "memberId\tdiscipline\tbestResultDate\tbestResultTime";

                // Act
                var actualHeader = TrainingResultCodec.header();

                // Assert
                assertEquals(expectedHeader, actualHeader);
            }

            @DisplayName("Række bliver skrevet")
            @Test
            void shouldReturnRow_givenValidMember() {
                // Act
                var row = TrainingResultCodec.encode(testRow);

                // Assert
                assertEquals("1\tBREASTSTROKE\t2025-11-15\t12300", row);
            }

            @DisplayName("Række bliver indlæst")
            @Test
            void shouldReturnMember_givenValidRow() {
                // Arrange
                var row = "1\tBREASTSTROKE\t2025-11-15\t12300";

                // Act
                var member = TrainingResultCodec.decode(NOW, row);

                // Assert
                assertEquals(testRow, member);
            }

            @DisplayName("Række uden træningsresultat accepteres")
            @Test
            void shouldReturnMember_whenResultIsNull() {
                // Arrange
                var row = "1\tBREASTSTROKE\t\t";

                // Act
                var decoded = TrainingResultCodec.decode(NOW, row);

                // Assert
                assertEquals(TrainingResult.NONE, decoded.bestResult());
            }
        }

        @DisplayName("Ugyldige")
        @Nested
        class Invalid {
            @DisplayName("Række uden medlemsnummer afvises")
            @Test
            void shouldThrow_whenIdIsBlank() {
                // Arrange
                var row = "\tBREASTSTROKE\t2025-11-15\t12300";

                // Act + Assert
                assertThrows(NumberFormatException.class, () -> TrainingResultCodec.decode(NOW, row));
            }

            @DisplayName("Række uden disciplin afvises")
            @Test
            void shouldThrow_whenDisciplineIsBlank() {
                // Arrange
                var row = "1\t\t2025-11-15\t12300";

                // Act + Assert
                assertThrows(IllegalArgumentException.class, () -> TrainingResultCodec.decode(NOW, row));
            }

            @DisplayName("Række med registreringsdato i fremtiden afvises")
            @Test
            void shouldThrow_whenResultDateInFuture() {
                // Arrange
                var row = "1\tBREASTSTROKE\t2027-01-01\t12300";

                // Act + Assert
                assertThrows(SwimResult.FutureDateException.class, () -> TrainingResultCodec.decode(NOW, row));
            }

            @DisplayName("Række med ufuldstændigt træningsresultat afvises")
            @Test
            void shouldThrow_whenResultIsIncomplete() {
                // Arrange
                var row = "1\tBREASTSTROKE\t\t1278";

                // Act + Assert
                assertThrows(IllegalArgumentException.class, () -> TrainingResultCodec.decode(NOW, row));
            }
        }
    }

    @DisplayName("Stævneresultater")
    @Nested
    class TournamentResultTest {
        private static final String summerTournament = "Sommerstævne";
        private static final String winterTournament = "Vinterstævne";

        private static TournamentResultRow makeRow(
                int id,
                Discipline discipline,
                LocalDate date,
                long timeInCentiseconds,
                String tournamentName,
                int placement) {
            return new TournamentResultRow(
                    new MemberId(id),
                    discipline,
                    new TournamentResult(
                            NOW,
                            date,
                            Duration.ofMillis(timeInCentiseconds * 10L),
                            tournamentName,
                            new Placement(placement))
            );
        }

        @DisplayName("Gyldige")
        @Nested
        class Valid {
            private static Stream<Arguments> validRows() {
                return Stream.of(
                        Arguments.of(1, Discipline.CRAWL, YEAR_AGO, 100_00, summerTournament, 4),
                        Arguments.of(2, Discipline.BACKCRAWL, TWENTY_YEARS_AGO, 1, winterTournament, 1),
                        Arguments.of(3, Discipline.BREASTSTROKE, NOW, 60_12, winterTournament, 1),
                        Arguments.of(4, Discipline.BUTTERFLY, YEAR_AGO, 77_89, summerTournament, 7)
                );
            }

            @DisplayName("Rækker er uændrede efter at blive gemt og indlæst")
            @ParameterizedTest(name = "Medlem #{0}: {1} fra {2} - {3} cs til {4} (placering #{5})")
            @MethodSource("validRows")
            void shouldBeUnchanged_whenEncodingThenDecoding(int memberId, Discipline discipline, LocalDate date, long timeInCentiSeconds, String tournamentName, int placement) {
                // Arrange
                var row = makeRow(memberId, discipline, date, timeInCentiSeconds, tournamentName, placement);

                // Act
                var encoded = TournamentResultCodec.encode(row);
                var decoded = TournamentResultCodec.decode(NOW, encoded);

                // Assert
                assertEquals(row, decoded);
            }
        }
    }
}
