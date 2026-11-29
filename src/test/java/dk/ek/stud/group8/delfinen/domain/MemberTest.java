package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.ArrayList;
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

    @Nested
    @DisplayName("Gyldig")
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

        @Test
        @DisplayName("Fødselsdag i dag accepteres")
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

        @Test
        @DisplayName("Konkurrencesvømmer med disciplin accepteres")
        void competitiveSwimmerWithDisciplineIsAccepted() {
            var type = new MembershipType.Active(new ActivityType.Competitive(Set.of(Discipline.CRAWL)));
            assertDoesNotThrow(() -> create("Flemming", VALID_DATE, type));
        }

        @Test
        @DisplayName("Skifter fra junior til senier ved 18 års fødselsdag")
        void seniorityChangesOnEighteenBirthday() {
            LocalDate birth = LocalDate.of(2008, 11, 27);
            Member m = create("Torben", birth, new MembershipType.Passive());
            assertEquals(Seniority.Junior, m.getSeniority(LocalDate.of(2026, 11, 26)));
            assertEquals(Seniority.Senior, m.getSeniority(LocalDate.of(2026, 11, 27)));
        }

        @Test
        @DisplayName("Medlemmet gemmer navn, fødselsdato og medlemskab, som de blev indtastet")
        void memberKeepsEnteredValues() {
            var type = new MembershipType.Active(new ActivityType.Competitive(Set.of(Discipline.CRAWL)));
            LocalDate birth = LocalDate.of(2005, 3, 14);

            Member m = create("Anna Hansen", birth, type);

            assertEquals("Anna Hansen", m.getName());
            assertEquals(birth, m.getBirthDate());
            assertEquals(type, m.getMembershipType());
        }

        @Test
        @DisplayName("Konkurrencesvømmerens discipliner er dem, der blev valgt")
        void competitiveSwimmerKeepsChosenDisciplines() {
            var type = new MembershipType.Active(
                    new ActivityType.Competitive(Set.of(Discipline.CRAWL, Discipline.BUTTERFLY)));

            Member m = create("Anna Hansen", VALID_DATE, type);

            assertEquals(Set.of(Discipline.CRAWL, Discipline.BUTTERFLY), m.getDisciplines());
        }

        @ParameterizedTest(name = "{0} bevares som aktivitetsform")
        @ValueSource(strings = {"PASSIVE", "RECREATIONAL"})
        @DisplayName("Passiv og motionist bevares som indtastet")
        void passiveAndRecreationalAreKept(String kind) {
            MembershipType type = kind.equals("PASSIVE")
                    ? new MembershipType.Passive()
                    : new MembershipType.Active(new ActivityType.Recreational());

            assertEquals(type, create("Flemming", VALID_DATE, type).getMembershipType());
        }

        @Test
        @DisplayName("Passivt medlem er passivt, aktivt medlem er ikke")
        void isPassive_matchesMembershipType() {
            Member passive = create("Flemming", VALID_DATE, new MembershipType.Passive());
            Member active = create("Flemming", VALID_DATE,
                    new MembershipType.Active(new ActivityType.Recreational()));

            assertTrue(passive.isPassive());
            assertFalse(active.isPassive());
        }

        @ParameterizedTest(name = "Født {0}, dags dato {1} giver {2}")
        @CsvSource({
                "2008-01-02, 2026-01-01, Junior",   // 17 år, dagen før 18-års fødselsdagen
                "2008-01-01, 2026-01-01, Senior",   // præcis 18 år
                "2020-06-15, 2026-01-01, Junior",   // barn
                "1960-03-02, 2026-01-01, Senior"    // voksen
        })
        @DisplayName("Junior/senior ud fra fødselsdato")
        void seniority_isDerivedFromBirthDate(LocalDate birth, LocalDate today, Seniority expected) {
            Member m = create("Torben", birth, new MembershipType.Passive());

            assertEquals(expected, m.getSeniority(today));
        }
    }

    @Nested
    @DisplayName("Ugyldig")
    class Invalid {
        @SuppressWarnings("DataFlowIssue")
        @Test
        @DisplayName("null navn afvises")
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

        @ParameterizedTest(name = "{0} afvises")
        @DisplayName("Tomt navn afvises")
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

        @Test
        @DisplayName("Fødselsdag i morgen afvises")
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

        @Test
        @DisplayName("Konkurrencesvømmer uden disciplin afvises")
        void competitiveSwimmerWithoutDisciplineIsRejected() {
            // Arrange
            var type = new MembershipType.Active(new ActivityType.Competitive(Set.of()));

            // Assert
            assertThrows(IllegalArgumentException.class, () -> create("Flemming", VALID_DATE, type));
        }

        @Test
        @DisplayName("Konkurrencesvømmer må ikke have samme disciplin flere gange")
        void competitiveSwimmerCannotHaveSameDisciplineTwice() {
            // Arrange
            var member = new MembershipType.Active(new ActivityType.Competitive(Set.of(Discipline.CRAWL)));

        }

        @Test
        @DisplayName("Passive/motionister får ingen discipliner")
        void passiveAndRecreationalHaveNoDisciplines() {
            // Arrange
            Member passive = create("Flemming", VALID_DATE, new MembershipType.Passive());
            Member recreational = create("Flemming", VALID_DATE, new MembershipType.Active(new ActivityType.Recreational()));

            // Assert
            assertTrue(passive.getDisciplines().isEmpty());
            assertTrue(recreational.getDisciplines().isEmpty());
        }
    }

    @Nested
    @DisplayName("Medlemmets alder")
    class Age {
        @ParameterizedTest(name = "Hvis dags dato er {2} og man er født {1}, så er man {0} år")
        @CsvSource(value = {
                "27,1999-02-14,2026-11-24",
                "26,1999-02-14,2026-01-01"
        })
        @DisplayName("Aldre passer med fødselsdagsdato")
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
