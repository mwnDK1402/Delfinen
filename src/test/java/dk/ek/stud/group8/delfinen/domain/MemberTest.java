package dk.ek.stud.group8.delfinen.domain;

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
            var membership = new Membership.Active(new Activity.Competitive(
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
            var type = new Membership.Active(new Activity.Competitive(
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
                    new Activity.Competitive(
                            Set.of(Discipline.CRAWL, Discipline.BUTTERFLY),
                            Map.of(),
                            List.of()
                    )
            );

            // Act
            Member m = create("Anna Hansen", VALID_DATE, type);
            var disciplines = m.getMembership() instanceof Membership.Active(
                    Activity.Competitive(Set<Discipline> d, _, _)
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
            assertThrows(Activity.Competitive.NoDisciplineException.class, () -> new Activity.Competitive(Set.of()));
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

    @Nested
    @DisplayName("Registrér træningstid")
    class TrainingTimes {
        private static final LocalDate TRAINING_DATE = LocalDate.of(2025, 11, 20);
        private static final Duration T_1_05_32 = Duration.ofMillis(65_320);

        private Member competitive(Discipline... disciplines) {
            return create("Svømmer", VALID_DATE,
                    new Membership.Active(new Activity.Competitive(Set.of(disciplines))));
        }

        @Test
        @DisplayName("Motionist kan ikke få registreret en træningstid")
        void givenRecreational_whenRegisteringTime_thenIllegalArgumentException() {
            Member m = create("Motionist", VALID_DATE,
                    new Membership.Active(new Activity.Recreational()));

            assertThrows(IllegalArgumentException.class,
                    () -> m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32));
        }

        @Test
        @DisplayName("Passivt medlem kan ikke få registreret en træningstid")
        void givenPassive_whenRegisteringTime_thenIllegalArgumentException() {
            Member m = create("Passiv", VALID_DATE, new Membership.Passive());

            assertThrows(IllegalArgumentException.class,
                    () -> m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32));
        }

        @Test
        @DisplayName("Svømmer aktiv i crawl og rygcrawl har kun de to discipliner")
        void givenCrawlAndBackcrawl_whenGettingDisciplines_thenOnlyThoseTwo() {
            Member m = competitive(Discipline.CRAWL, Discipline.BACKCRAWL);

            assertEquals(Set.of(Discipline.CRAWL, Discipline.BACKCRAWL), m.getDisciplines());
        }

        @Test
        @DisplayName("Tid i en disciplin svømmeren ikke er aktiv i afvises, og intet gemmes")
        void givenInactiveDiscipline_whenRegisteringTime_thenExceptionAndNothingSaved() {
            Member m = competitive(Discipline.CRAWL, Discipline.BACKCRAWL);

            assertThrows(Activity.Competitive.ResultInInactiveDisciplineException.class,
                    () -> m.registerTrainingResult(NOW, Discipline.BUTTERFLY, TRAINING_DATE, T_1_05_32));
            assertNull(m.getBestTrainingResult(Discipline.BUTTERFLY));
        }

        @Test
        @DisplayName("Første tid i crawl bliver bedste tid")
        void givenNoTimeInCrawl_whenRegistering_thenItBecomesBest() {
            Member m = competitive(Discipline.CRAWL);

            boolean newBest = m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32);

            assertTrue(newBest);
            assertEquals(T_1_05_32, m.getBestTrainingResult(Discipline.CRAWL).time());
            assertEquals(TRAINING_DATE, m.getBestTrainingResult(Discipline.CRAWL).date());
        }

        @Test
        @DisplayName("Hurtigere tid erstatter den gamle")
        void givenExistingTime_whenFasterTime_thenNewBest() {
            Member m = competitive(Discipline.CRAWL);
            m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32);

            boolean newBest = m.registerTrainingResult(
                    NOW, Discipline.CRAWL, TRAINING_DATE.plusDays(1), Duration.ofMillis(64_000));

            assertTrue(newBest);
            assertEquals(Duration.ofMillis(64_000), m.getBestTrainingResult(Discipline.CRAWL).time());
        }

        @Test
        @DisplayName("Langsommere tid beholder den gamle")
        void givenExistingTime_whenSlowerTime_thenOldIsKept() {
            Member m = competitive(Discipline.CRAWL);
            m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32);

            boolean newBest = m.registerTrainingResult(
                    NOW, Discipline.CRAWL, TRAINING_DATE.plusDays(1), Duration.ofMillis(70_000));

            assertFalse(newBest);
            assertEquals(T_1_05_32, m.getBestTrainingResult(Discipline.CRAWL).time());
            assertEquals(TRAINING_DATE, m.getBestTrainingResult(Discipline.CRAWL).date());
        }

        @Test
        @DisplayName("Samme tid er ikke en ny bedste tid")
        void givenExistingTime_whenSameTime_thenOldIsKept() {
            Member m = competitive(Discipline.CRAWL);
            m.registerTrainingResult(NOW, Discipline.CRAWL, TRAINING_DATE, T_1_05_32);

            boolean newBest = m.registerTrainingResult(
                    NOW, Discipline.CRAWL, TRAINING_DATE.plusDays(1), T_1_05_32);

            assertFalse(newBest);
            assertEquals(TRAINING_DATE, m.getBestTrainingResult(Discipline.CRAWL).date());
        }

        @Test
        @DisplayName("Dato i fremtiden afvises, og intet gemmes")
        void givenFutureDate_whenRegistering_thenExceptionAndNothingSaved() {
            Member m = competitive(Discipline.CRAWL);

            assertThrows(SwimResult.FutureDateException.class,
                    () -> m.registerTrainingResult(NOW, Discipline.CRAWL, NOW.plusDays(1), T_1_05_32));
            assertNull(m.getBestTrainingResult(Discipline.CRAWL));
        }
    }
}
