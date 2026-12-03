package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SuppressWarnings({"UnnecessaryLocalVariable", "ConstantValue"})
@DisplayName("US1 - Tilføj medlemmer")
class MemberTest {
    private static final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    private static final MemberId VALID_ID = new MemberId(1);
    private static final LocalDate now = LocalDate.of(2026, 1, 1);
    private static final String VALID_NAME = "TestName";
    private static final MembershipType PASSIVE = new MembershipType.Passive();

    private Member create(String name, LocalDate birth, MembershipType type) {
        return new Member(now, new MemberId(1001), name, birth, type, VALID_DATE);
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
            // Act + Assert
            assertDoesNotThrow(() -> new Member(
                    now,
                    VALID_ID,
                    name,
                    VALID_DATE,
                    PASSIVE,
                    VALID_DATE)
            );
        }

        @DisplayName("Fødselsdag i dag accepteres")
        @Test
        void shouldConstruct_whenBirthDateToday() {
            // Arrange
            final var birthDate = now;

            // Act + Assert
            assertDoesNotThrow(() -> new Member(
                    now,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    PASSIVE,
                    VALID_DATE)
            );
        }

        @DisplayName("Konkurrencesvømmer med disciplin accepteres")
        @Test
        void competitiveSwimmerWithDisciplineIsAccepted() {
            // Arrange
            Map<Discipline, TrainingResult> bestByDiscipline = Map.ofEntries(Map.entry(Discipline.CRAWL, TrainingResult.NONE));
            var type = new MembershipType.Active(new ActivityType.Competitive(
                    bestByDiscipline, new HashMap<>()));

            // Act + Assert
            assertDoesNotThrow(() -> create("Flemming", VALID_DATE, type));
        }

        @DisplayName("Skifter fra junior til senior ved 18 års fødselsdag")
        @Test
        void seniorityChangesOnEighteenBirthday() {
            // Arrange
            LocalDate birth = LocalDate.of(2008, 11, 27);
            Member m = create("Torben", birth, new MembershipType.Passive());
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
            var type = new MembershipType.Active(new ActivityType.Competitive(
                    Map.ofEntries(Map.entry(Discipline.CRAWL, TrainingResult.NONE)), new HashMap<>()));
            LocalDate birth = LocalDate.of(2005, 3, 14);
            Member m = create("Anna Hansen", birth, type);

            // Act + Assert
            assertEquals("Anna Hansen", m.getName());
            assertEquals(birth, m.getBirthDate());
            assertEquals(type, m.getMembershipType());
        }

        @DisplayName("Konkurrencesvømmerens discipliner er dem, der blev valgt")
        @Test
        void competitiveSwimmerKeepsChosenDisciplines() {
            // Arrange
            var type = new MembershipType.Active(
                    new ActivityType.Competitive(Map.ofEntries(
                            Map.entry(Discipline.CRAWL, TrainingResult.NONE),
                            Map.entry(Discipline.BUTTERFLY, TrainingResult.NONE)),
                            new HashMap<>()));

            // Act
            Member m = create("Anna Hansen", VALID_DATE, type);

            // Assert
            assertEquals(Set.of(Discipline.CRAWL, Discipline.BUTTERFLY), m.getDisciplines());
        }

        @DisplayName("Passiv og motionist bevares som indtastet")
        @ParameterizedTest(name = "{0} bevares som aktivitetsform")
        @ValueSource(strings = {"PASSIVE", "RECREATIONAL"})
        void passiveAndRecreationalAreKept(String kind) {
            // Arrange
            MembershipType type = kind.equals("PASSIVE")
                    ? new MembershipType.Passive()
                    : new MembershipType.Active(new ActivityType.Recreational());

            // Act + Assert
            assertEquals(type, create("Flemming", VALID_DATE, type).getMembershipType());
        }

        @DisplayName("Passivt medlem er passivt, aktivt medlem er ikke")
        @Test
        void isPassive_matchesMembershipType() {
            // Arrange
            Member passive = create("Flemming", VALID_DATE, new MembershipType.Passive());
            Member active = create("Flemming", VALID_DATE,
                    new MembershipType.Active(new ActivityType.Recreational()));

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
            Member m = create("Torben", birth, new MembershipType.Passive());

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
            String name = null;

            // Act + Assert
            assertThrows(NullPointerException.class, () -> new Member(
                    now,
                    VALID_ID,
                    name,
                    VALID_DATE,
                    PASSIVE,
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
            // Act + Assert
            assertThrows(Member.BlankNameException.class, () -> new Member(
                    now,
                    VALID_ID,
                    name,
                    VALID_DATE,
                    PASSIVE,
                    VALID_DATE)
            );
        }

        @DisplayName("Fødselsdag i morgen afvises")
        @Test
        void shouldThrow_whenBirthDateTomorrow() {
            // Arrange
            final var tomorrow = now.plusDays(1);

            // Act + Assert
            assertThrows(Member.FutureBirthDateException.class, () -> new Member(
                    now,
                    VALID_ID,
                    VALID_NAME,
                    tomorrow,
                    PASSIVE,
                    VALID_DATE)
            );
        }

        @DisplayName("Registreringsdato i morgen afvises")
        @Test
        void shouldThrow_whenJoinDateTomorrow() {
            // Arrange
            final var tomorrow = now.plusDays(1);

            // Act + Assert
            assertThrows(Member.FutureJoinDateException.class, () -> new Member(
                    now,
                    VALID_ID,
                    VALID_NAME,
                    VALID_DATE,
                    PASSIVE,
                    tomorrow)
            );
        }

        @DisplayName("Konkurrencesvømmer uden disciplin afvises")
        @Test
        void competitiveSwimmerWithoutDisciplineIsRejected() {
            // Arrange
            var type = new MembershipType.Active(new ActivityType.Competitive(
                    new HashMap<>(), new HashMap<>()));

            // Assert
            assertThrows(Member.NoDisciplineException.class, () -> create("Flemming", VALID_DATE, type));
        }

        @DisplayName("Passive/motionister får ingen discipliner")
        @Test
        void passiveAndRecreationalHaveNoDisciplines() {
            // Arrange
            Member passive = create("Flemming", VALID_DATE, new MembershipType.Passive());
            Member recreational = create("Flemming", VALID_DATE, new MembershipType.Active(new ActivityType.Recreational()));

            // Act + Assert
            assertTrue(passive.getDisciplines().isEmpty());
            assertTrue(recreational.getDisciplines().isEmpty());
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
            Member member = new Member(
                    now,
                    VALID_ID,
                    VALID_NAME,
                    birthDate,
                    PASSIVE,
                    VALID_DATE);

            // Act
            var age = member.getAgeInYears(currentDate);

            // Assert
            assertEquals(expectedAgeInYears, age);
        }
    }
}
