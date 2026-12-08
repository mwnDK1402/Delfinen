package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US11 - Vis konkurrencesvømmers resultater")
class ResultsRulesTest {
    private static final LocalDate NOW = LocalDate.of(2026, 12, 8);
    private static final LocalDate RESULT_DATE = LocalDate.of(2026, 1, 8);
    private static final LocalDate JUNIOR_BIRTH_DATE = NOW.minusYears(17);
    private static final LocalDate SENIOR_BIRTH_DATE = NOW.minusYears(18);
    private static final Membership COMPETITIVE =
            new Membership.Active(new Activity.Competitive(Set.of(Discipline.CRAWL), Map.of(), List.of()));
    private static final Membership RECREATIONAL = new Membership.Active(new Activity.Recreational());
    private static final Membership PASSIVE = new Membership.Passive();
    private ResultsRules resultsRules;

    @BeforeEach
    void setUp() {
        resultsRules = new ResultsRules();
    }

    @DisplayName("Bedste træningsresultater")
    @Nested
    class BestTrainingResults {

        @Test
        @DisplayName("Returnerer bedste træningsresultater fordelt på disciplin")
        void shouldReturnBestTrainingResultForEachDiscipline_whenGettingBestTrainingResults() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            TrainingResult crawResult =
                    new TrainingResult(NOW, RESULT_DATE, Duration.ofSeconds(90));

            TrainingResult butterflyResult =
                    new TrainingResult(NOW, RESULT_DATE, Duration.ofSeconds(94));

            Map<Discipline, TrainingResult> expected = Map.of(
                    Discipline.CRAWL, crawResult,
                    Discipline.BUTTERFLY, butterflyResult
            );

            Activity.Competitive competitive = new Activity.Competitive(
                    Set.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                    expected,
                    new ArrayList<>()
            );

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    JUNIOR_BIRTH_DATE,
                    new Membership.Active(competitive));

            // Act
            Map<Discipline, TrainingResult> actual =
                    resultsRules.getBestTrainingResultsByDiscipline(member);

            // Assert
            assertEquals(expected, actual);
        }

        @Test
        @DisplayName("Returnerer et tomt map, hvis der ikke er træningsresultater")
        void shouldReturnEmptyMap_whenMembersDoNotHaveAnyTrainingResults() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    JUNIOR_BIRTH_DATE,
                    COMPETITIVE);

            // Act
            Map<Discipline, TrainingResult> actual =
                    resultsRules.getBestTrainingResultsByDiscipline(member);

            // Assert
            assertTrue(actual.isEmpty());
        }

        @Test
        @DisplayName("Kaster exception, hvis medlemmet ikke er konkurrencesvømmer")
        void shouldThrowException_whenMemberIsNotCompetitive() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    SENIOR_BIRTH_DATE,
                    RECREATIONAL);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> resultsRules.getBestTrainingResultsByDiscipline(member));
        }
    }

    @Nested
    @DisplayName("Stævneresultater")
    class TournamentResults {

        @Test
        @DisplayName("Returnerer stævneresultater fordelt på disciplin")
        void shouldReturnAllTournamentResultsForEachDiscipline_whenGettingTournamentResults() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            TournamentResult crawResult =
                    new TournamentResult(NOW, RESULT_DATE, Duration.ofSeconds(90),
                            Discipline.CRAWL, "testTournament 2", new Placement(1));

            TournamentResult butterflyResult =
                    new TournamentResult(NOW, RESULT_DATE, Duration.ofSeconds(94),
                            Discipline.BUTTERFLY, "testTournament 1", new Placement(1));


            Activity.Competitive competitive = new Activity.Competitive(
                    Set.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                    new EnumMap<>(Discipline.class),
                    new ArrayList<>(List.of(crawResult, butterflyResult))
            );

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    JUNIOR_BIRTH_DATE,
                    new Membership.Active(competitive));

            // Act
            Map<Discipline, List<TournamentResult>> actual =
                    resultsRules.getTournamentResultsByDiscipline(member);

            // Assert
            assertEquals(Map.of(Discipline.CRAWL, List.of(crawResult),
                    Discipline.BUTTERFLY, List.of(butterflyResult)), actual);
        }

        @Test
        @DisplayName("Returnerer flere stævneresultater i samme disciplin")
        void shouldReturnAllTournamentResultsInADiscipline_whenGettingTournamentResults() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());

            TournamentResult firstResult =
                    new TournamentResult(NOW, RESULT_DATE, Duration.ofSeconds(45),
                            Discipline.CRAWL, "testTournament 1", new Placement(1));

            TournamentResult secondResult =
                    new TournamentResult(NOW, RESULT_DATE, Duration.ofSeconds(50),
                            Discipline.CRAWL, "testTournament 2", new Placement(2));

            Activity.Competitive competitive = new Activity.Competitive(
                    Set.of(Discipline.CRAWL),
                    new EnumMap<>(Discipline.class),
                    new ArrayList<>(List.of(firstResult, secondResult))
            );

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    JUNIOR_BIRTH_DATE,
                    new Membership.Active(competitive));

            // Act
            Map<Discipline, List<TournamentResult>> actual =
                    resultsRules.getTournamentResultsByDiscipline(member);

            // Assert
            assertEquals(List.of(firstResult, secondResult), actual.get(Discipline.CRAWL));
        }

        @Test
        @DisplayName("Returnerer tom map, hvis der ikke er stævneresultater")
        void shouldReturnEmptyMap_whenMembersDoNotHaveAnyTournamentResults() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    JUNIOR_BIRTH_DATE,
                    COMPETITIVE);

            // Act
            Map<Discipline, List<TournamentResult>> actual =
                    resultsRules.getTournamentResultsByDiscipline(member);

            // Assert
            assertTrue(actual.isEmpty());
        }

        @Test
        @DisplayName("Kaster exceptioon, hvis medlemmet ikke er konkurrencesvømmer")
        void shouldThrowException_whenMemberIsNotCompetitive() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());

            Member member = registry.register(
                    NOW,
                    NOW,
                    "testName",
                    SENIOR_BIRTH_DATE,
                    RECREATIONAL);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> resultsRules.getTournamentResultsByDiscipline(member));
        }
    }
}
