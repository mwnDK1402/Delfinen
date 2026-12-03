package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.SwimResult;
import dk.ek.stud.group8.delfinen.domain.TrainingResult;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US7 + US14 - Extra TSV-rækker for konkurrencesvømmere")
final class TrainingResultCodecTest {
    private static final LocalDate now = LocalDate.of(2026, 1, 1);
    private static final TrainingResultRow testRow = new TrainingResultRow(
            new MemberId(1),
            Discipline.BREASTSTROKE,
            new TrainingResult(
                    now,
                    LocalDate.of(2025, 11, 15),
                    Duration.ofSeconds(123)));

    @Nested
    @DisplayName("Gyldig")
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
            var member = TrainingResultCodec.decode(now, row);

            // Assert
            assertEquals(testRow, member);
        }

        @DisplayName("Række uden træningsresultat accepteres")
        @Test
        void shouldReturnMember_whenResultIsNull() {
            // Arrange
            var row = "1\tBREASTSTROKE\t\t";

            // Act
            var decoded = TrainingResultCodec.decode(now, row);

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
            assertThrows(NumberFormatException.class, () -> TrainingResultCodec.decode(now, row));
        }

        @DisplayName("Række uden disciplin afvises")
        @Test
        void shouldThrow_whenDisciplineIsBlank() {
            // Arrange
            var row = "1\t\t2025-11-15\t12300";

            // Act + Assert
            assertThrows(IllegalArgumentException.class, () -> TrainingResultCodec.decode(now, row));
        }

        @DisplayName("Række med registreringsdato i fremtiden afvises")
        @Test
        void shouldThrow_whenResultDateInFuture() {
            // Arrange
            var row = "1\tBREASTSTROKE\t2027-01-01\t12300";

            // Act + Assert
            assertThrows(SwimResult.FutureDateException.class, () -> TrainingResultCodec.decode(now, row));
        }

        @DisplayName("Række med ufuldstændigt træningsresultat afvises")
        @Test
        void shouldThrow_whenResultIsIncomplete() {
            // Arrange
            var row = "1\tBREASTSTROKE\t\t1278";

            // Act + Assert
            assertThrows(IllegalArgumentException.class, () -> TrainingResultCodec.decode(now, row));
        }
    }
}
