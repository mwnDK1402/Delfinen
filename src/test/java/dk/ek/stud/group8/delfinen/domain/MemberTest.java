package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.domain.Activity.Competitive;
import dk.ek.stud.group8.delfinen.domain.Activity.Competitive.ResultInInactiveDisciplineException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"UnnecessaryLocalVariable", "ConstantValue"})
@DisplayName("US1 - Tilføj medlemmer")
final class MemberTest {
    private static final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    private static final MemberId VALID_ID = new MemberId(1);
    private static final LocalDate NOW = LocalDate.of(2026, 12, 4);
    private static final String VALID_NAME = "TestName";
    private static final Membership PASSIVE = new Membership.Passive();

    private static MembershipFee validFee(LocalDate birthDate, Membership membership) {
        return new MembershipFee(NOW, MembershipFee.calculateFee(NOW, birthDate, membership), false);
    }

    private Member create(String name, LocalDate birthDate, Membership membership) {
        return new Member(NOW, new MemberId(1001), name, birthDate, membership, validFee(birthDate, membership), VALID_DATE);
    }

    @DisplayName("Gyldig")
    @Nested
    class Valid {
        @ParameterizedTest(name = "{0} accepteres")
        @DisplayName("Navne")
        @ValueSource(strings = {
                "-",
                ",",
                "æøæaåæåøæø",
                "Isabella",
                "Mathias",
                "Simon",
                "smimon"
        })
        void shouldConstruct_whenNameIsNotBlank(String name) {
            // Arrange
            final var birthDate = VALID_DATE;
            final Membership membership = PASSIVE;

            // Act + Assert
            assertDoesNotThrow(() -> new Member(
                    NOW,
                    VALID_ID,
                    name,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE)
            );
        }

        @DisplayName("Fødselsdag i dag accepteres")
        @Test
        void shouldConstruct_whenBirthDateToday() {
            // Arrange
            final var birthDate = NOW;
            final Membership membership = PASSIVE;

            // Act + Assert
            assertDoesNotThrow(() -> new Member(
                    NOW,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE)
            );
        }

        @DisplayName("Konkurrencesvømmer med disciplin accepteres")
        @Test
        void competitiveSwimmerWithDisciplineIsAccepted() {
            // Arrange
            var membership = new Membership.Active(new Competitive(
                    Set.of(Discipline.CRAWL), Map.of(), List.of()));

            // Act + Assert
            assertDoesNotThrow(() -> create("Flemming", VALID_DATE, membership));
        }

        @DisplayName("Skifter fra junior til senior ved 18 års fødselsdag")
        @Test
        void seniorityChangesOnEighteenBirthday() {
            // Arrange
            LocalDate birth = LocalDate.of(2008, 11, 27);
            Member m = create("Torben", birth, new Membership.Passive());
            LocalDate before18 = LocalDate.of(2026, 11, 26);
            LocalDate after18 = LocalDate.of(2026, 11, 27);

            // Act + Assert
            assertEquals(17, m.getAgeInYears(before18));
            assertEquals(18, m.getAgeInYears(after18));
            assertEquals(Seniority.JUNIOR, m.getSeniority(before18));
            assertEquals(Seniority.SENIOR, m.getSeniority(after18));
        }

        @DisplayName("Medlemmet gemmer navn, fødselsdato og medlemskab, som de blev indtastet")
        @Test
        void memberKeepsEnteredValues() {
            // Arrange
            var type = new Membership.Active(new Competitive(
                    Set.of(Discipline.CRAWL), Map.of(), List.of()));
            LocalDate birth = LocalDate.of(2005, 3, 14);
            Member m = create("Anna Hansen", birth, type);

            // Act + Assert
            assertEquals("Anna Hansen", m.getName());
            assertEquals(birth, m.getBirthDate());
            assertEquals(type, m.getMembership());
        }

        @DisplayName("Konkurrencesvømmerens discipliner er dem, der blev valgt")
        @Test
        void competitiveSwimmerKeepsChosenDisciplines() {
            // Arrange
            var type = new Membership.Active(
                    new Competitive(
                            Set.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                            Map.of(),
                            List.of()
                    )
            );

            // Act
            Member m = create("Anna Hansen", VALID_DATE, type);
            var disciplines = m.getMembership() instanceof Membership.Active(
                    Competitive(Set<Discipline> d, _, _)
            ) ? d : Set.of();

            // Assert
            assertEquals(Set.of(Discipline.CRAWL, Discipline.BUTTERFLY), disciplines);
        }

        @DisplayName("Passiv og motionist bevares som indtastet")
        @ParameterizedTest(name = "{0} bevares som aktivitetsform")
        @ValueSource(strings = {"PASSIVE", "RECREATIONAL"})
        void passiveAndRecreationalAreKept(String kind) {
            // Arrange
            Membership type = kind.equals("PASSIVE")
                    ? new Membership.Passive()
                    : new Membership.Active(new Activity.Recreational());

            // Act + Assert
            assertEquals(type, create("Flemming", VALID_DATE, type).getMembership());
        }

        @DisplayName("Passivt medlem er passivt, aktivt medlem er ikke")
        @Test
        void isPassive_matchesMembershipType() {
            // Arrange
            Member passive = create("Flemming", VALID_DATE, new Membership.Passive());
            Member active = create("Flemming", VALID_DATE,
                    new Membership.Active(new Activity.Recreational()));

            // Act + Assert
            assertTrue(passive.isPassive());
            assertFalse(active.isPassive());
        }

        @DisplayName("Junior/senior ud fra fødselsdato")
        @ParameterizedTest(name = "Født {0}, dags dato {1} giver {2}")
        @CsvSource({
                "2008-01-02, 2026-01-01, JUNIOR",   // 17 år, dagen før 18-års fødselsdagen
                "2008-01-01, 2026-01-01, SENIOR",   // præcis 18 år
                "2020-06-15, 2026-01-01, JUNIOR",   // barn
                "1960-03-02, 2026-01-01, SENIOR"    // voksen
        })
        void seniority_isDerivedFromBirthDate(LocalDate birth, LocalDate today, Seniority expected) {
            // Arrange
            Member m = create("Torben", birth, new Membership.Passive());

            // Act + Assert
            assertEquals(expected, m.getSeniority(today));
        }
    }

    @DisplayName("Ugyldig")
    @Nested
    class Invalid {
        @SuppressWarnings("DataFlowIssue")
        @DisplayName("null navn afvises")
        @Test
        void shouldThrow_whenNameIsNull() {
            // Arrange
            final String name = null;
            final LocalDate birthDate = VALID_DATE;
            final Membership membership = PASSIVE;

            // Act + Assert
            assertThrows(NullPointerException.class, () -> new Member(
                    NOW,
                    VALID_ID,
                    name,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE)
            );
        }

        @DisplayName("Tomt navn afvises")
        @ParameterizedTest(name = "{0} afvises")
        @ValueSource(strings = {
                "",
                " ",
        })
        void shouldThrow_whenNameIsBlank(String name) {
            // Arrange
            final LocalDate birthDate = VALID_DATE;
            final Membership membership = PASSIVE;

            // Act + Assert
            assertThrows(Member.BlankNameException.class, () -> new Member(
                    NOW,
                    VALID_ID,
                    name,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE)
            );
        }

        @DisplayName("Fødselsdag i morgen afvises")
        @Test
        void shouldThrow_whenBirthDateTomorrow() {
            // Arrange
            final var tomorrow = NOW.plusDays(1);
            final var birthDate = tomorrow;
            final Membership membership = PASSIVE;

            // Act + Assert
            assertThrows(Member.FutureBirthDateException.class, () -> new Member(
                    NOW,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE)
            );
        }

        @DisplayName("Registreringsdato i morgen afvises")
        @Test
        void shouldThrow_whenJoinDateTomorrow() {
            // Arrange
            final var tomorrow = NOW.plusDays(1);
            final var birthDate = VALID_DATE;
            final Membership membership = PASSIVE;
            final LocalDate joinDate = tomorrow;

            // Act + Assert
            assertThrows(Member.FutureJoinDateException.class, () -> new Member(
                    NOW,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    joinDate)
            );
        }

        @DisplayName("Konkurrencesvømmer uden disciplin afvises")
        @Test
        void competitiveSwimmerWithoutDisciplineIsRejected() {
            // Act + Assert
            assertThrows(Competitive.NoDisciplineException.class, () -> new Competitive(Set.of()));
        }
    }

    @DisplayName("Medlemmets alder")
    @Nested
    class Age {
        @DisplayName("Aldre passer med fødselsdagsdato")
        @ParameterizedTest(name = "Hvis dags dato er {2} og man er født {1}, så er man {0} år")
        @CsvSource(value = {
                "27,1999-02-14,2026-11-24",
                "26,1999-02-14,2026-01-01"
        })
        void shouldReturnAge_givenBirthDateAndCurrentDate(
                int expectedAgeInYears, LocalDate birthDate, LocalDate currentDate) {
            // Arrange
            final Membership membership = PASSIVE;
            Member member = new Member(
                    NOW,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    membership,
                    validFee(birthDate, membership),
                    VALID_DATE);

            // Act
            var age = member.getAgeInYears(currentDate);

            // Assert
            assertEquals(expectedAgeInYears, age);
        }
    }

    @DisplayName("Registrér træningstid")
    @Nested
    class TrainingTimes {
        private static final LocalDate TRAINING_DATE = LocalDate.of(2025, 11, 20);
        private static final Duration T_1_05_32 = Duration.ofMillis(65_320);
        private static final TrainingResult VALID_TRAINING_RESULT = new TrainingResult(
                NOW, TRAINING_DATE, T_1_05_32
        );

        private Competitive competitive(Discipline... disciplines) {
            return new Competitive(Set.of(disciplines));
        }

        @DisplayName("Svømmer aktiv i crawl og rygcrawl har kun de to discipliner")
        @Test
        void givenCrawlAndBackcrawl_whenGettingDisciplines_thenOnlyThoseTwo() {
            var competitive = competitive(Discipline.CRAWL, Discipline.BACKCRAWL);

            assertEquals(Set.of(Discipline.CRAWL, Discipline.BACKCRAWL), competitive.activeDisciplines());
        }

        @DisplayName("Tid i en disciplin svømmeren ikke er aktiv i afvises, og intet gemmes")
        @Test
        void givenInactiveDiscipline_whenRegisteringTime_thenExceptionAndNothingSaved() {
            // Arrange
            var activity = competitive(Discipline.CRAWL, Discipline.BACKCRAWL);

            // Act
            assertThrows(ResultInInactiveDisciplineException.class,
                    () -> activity.registerTrainingResult(Discipline.BUTTERFLY, VALID_TRAINING_RESULT));

            // Assert
            assertNull(activity.bestTrainingResultByDiscipline().get(Discipline.BUTTERFLY));
        }

        @DisplayName("Første tid i crawl bliver bedste tid")
        @Test
        void givenNoTimeInCrawl_whenRegistering_thenItBecomesBest() {
            // Arrange
            var activity = competitive(Discipline.CRAWL);

            // Act
            var maybeBestUnchanged = activity.registerTrainingResult(Discipline.CRAWL, VALID_TRAINING_RESULT);
            TrainingResult bestInCrawl = activity.bestTrainingResultByDiscipline().get(Discipline.CRAWL);

            // Assert
            assertAll(
                    () -> assertTrue(maybeBestUnchanged.isEmpty()),
                    () -> assertEquals(VALID_TRAINING_RESULT, bestInCrawl)
            );
        }

        @DisplayName("Hurtigere tid erstatter den gamle")
        @Test
        void givenExistingTime_whenFasterTime_thenNewBest() {
            // Arrange
            final TrainingResult EXPECTED = new TrainingResult(NOW, TRAINING_DATE.plusDays(1), Duration.ofMillis(64_000));
            var activity = competitive(Discipline.CRAWL);

            // Act
            activity.registerTrainingResult(Discipline.CRAWL, VALID_TRAINING_RESULT);
            var maybeBestUnchanged = activity.registerTrainingResult(Discipline.CRAWL, EXPECTED);
            TrainingResult bestInCrawl = activity.bestTrainingResultByDiscipline().get(Discipline.CRAWL);

            // Assert
            assertAll(
                    () -> assertTrue(maybeBestUnchanged.isEmpty()),
                    () -> assertEquals(EXPECTED, bestInCrawl)
            );
        }

        @DisplayName("Langsommere tid beholder den gamle")
        @Test
        void givenExistingTime_whenSlowerTime_thenOldIsKept() {
            // Arrange
            final TrainingResult EXPECTED = new TrainingResult(NOW, TRAINING_DATE.plusDays(1), Duration.ofMillis(70_000));
            var activity = competitive(Discipline.CRAWL);
            activity.registerTrainingResult(Discipline.CRAWL, VALID_TRAINING_RESULT);

            // Act
            var bestUnchanged = activity.registerTrainingResult(Discipline.CRAWL, EXPECTED).orElseThrow();
            TrainingResult bestInCrawl = activity.bestTrainingResultByDiscipline().get(Discipline.CRAWL);

            // Assert
            assertAll(
                    () -> assertEquals(VALID_TRAINING_RESULT, bestUnchanged),
                    () -> assertEquals(VALID_TRAINING_RESULT, bestInCrawl)
            );
        }

        @DisplayName("Samme tid er ikke en ny bedste tid")
        @Test
        void givenExistingTime_whenSameTime_thenOldIsKept() {
            // Arrange
            final TrainingResult SAME_BUT_OLDER = VALID_TRAINING_RESULT;
            final TrainingResult SAME_BUT_LATER = new TrainingResult(NOW, TRAINING_DATE.plusDays(1), T_1_05_32);
            var activity = competitive(Discipline.CRAWL);

            // Act
            var firstIsNewBest = activity.registerTrainingResult(Discipline.CRAWL, SAME_BUT_OLDER).isEmpty();
            var bestUnchanged = activity.registerTrainingResult(Discipline.CRAWL, SAME_BUT_LATER).orElseThrow();
            TrainingResult bestInCrawl = activity.bestTrainingResultByDiscipline().get(Discipline.CRAWL);

            // Assert
            assertAll(
                    () -> assertTrue(firstIsNewBest),
                    () -> assertEquals(SAME_BUT_OLDER, bestUnchanged),
                    () -> assertEquals(SAME_BUT_OLDER, bestInCrawl)
            );
        }

        @DisplayName("Dato i fremtiden afvises, og intet gemmes")
        @Test
        void givenFutureDate_whenRegistering_thenExceptionAndNothingSaved() {
            var activity = competitive(Discipline.CRAWL);

            // Act
            assertThrows(SwimResult.FutureDateException.class, () -> activity.registerTrainingResult(
                    Discipline.CRAWL, new TrainingResult(NOW, NOW.plusDays(1), T_1_05_32)));

            // Assert
            assertNull(activity.bestTrainingResultByDiscipline().get(Discipline.CRAWL));
        }
    }
}
