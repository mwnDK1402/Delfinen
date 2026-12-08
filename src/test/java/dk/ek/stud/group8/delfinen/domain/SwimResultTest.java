package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.fixture.TestDates;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US7 + US10 - Svømmeresultater")
final class SwimResultTest {
    @DisplayName("Bedre tider er mindre end værre tider")
    @Test
    void shoulderBeLessThanOther_whenTimeIsBetter() {
        // Arrange
        var pb = new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofMillis(12_340));
        var worse = Duration.ofMillis(23_450);

        // Act
        var comparison = pb.compareTo(worse);

        // Assert
        assertTrue(comparison < 0);
    }

    @DisplayName("Ens tider er ens")
    @Test
    void shoulderBeEqual_whenTimeIsEqual() {
        // Arrange
        var pb = new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofMillis(12_340));
        var equal = Duration.ofMillis(12_340);

        // Act
        var comparison = pb.compareTo(equal);

        // Assert
        assertEquals(0, comparison);
    }

    @DisplayName("Værre tider er større end bedre tider")
    @Test
    void shoulderBeGreaterThanOther_whenTimeIsWorse() {
        // Arrange
        var pb = new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofMillis(12_340));
        var better = Duration.ofMillis(10_000);

        // Act
        var comparison = pb.compareTo(better);

        // assert
        assertTrue(comparison > 0);
    }
}