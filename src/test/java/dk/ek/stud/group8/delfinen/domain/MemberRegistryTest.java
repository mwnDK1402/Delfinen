package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.persistence.DataStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US1 - Instantiér domæneklasser")
class MemberRegistryTest {
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);
    private static final LocalDate ADULT_BIRTH_DATE = LocalDate.of(2002, 5, 6);
    private static final MembershipType PASSIVE = new MembershipType.Passive();
    private static final MembershipType RECREATIONAL =
            new MembershipType.Active(new ActivityType.Recreational());

    private MemberRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new MemberRegistry(new Random(42));
    }

    private Member register(String name, LocalDate birthDate, MembershipType type) {
        return registry.register(NOW, NOW, name, birthDate, type);
    }

    @Nested
    @DisplayName("Registrering")
    class Registration {

        @Test
        @DisplayName("Registrering tilføjer medlemmet til samlingen")
        void register_addsMemberToRegistry() {
            assertEquals(0, registry.getMembers().size());

            Member member = register("Flemming", ADULT_BIRTH_DATE, RECREATIONAL);

            assertEquals(1, registry.getMembers().size());
            assertEquals(member, registry.findMemberById(member.getMemberId()));
        }
    }

    @Nested
    @DisplayName("Alder og gruppe")
    class AgeAndSeniority {

        @ParameterizedTest(name = "Født {0} giver {1} år og {2}")
        @CsvSource({
                "2014-04-04, 11, Junior",   // barn
                "2008-01-02, 17, Junior",   // dagen før 18-års fødselsdagen
                "2008-01-01, 18, Senior",   // præcis 18 år
                "2002-05-06, 23, Senior"    // voksen
        })
        @DisplayName("Alder og junior/senior ud fra fødselsdato")
        void ageAndSeniority_areDerivedFromBirthDate(
                LocalDate birthDate, int expectedAge, Seniority expectedSeniority) {
            Member member = register("Torben", birthDate, RECREATIONAL);

            assertEquals(expectedAge, member.getAgeInYears(NOW));
            assertEquals(expectedSeniority, member.getSeniority(NOW));
        }
    }

    @Nested
    @DisplayName("Eksempeldata (data/medlemmer.tsv)")
    class SampleData {
        // Disse tests afhænger af eksempelfilen og skal rettes, hvis filen ændres.
        private Controller controller;

        @BeforeEach
        void loadSampleData() throws IOException {
            DataStorage storage = new DataStorage(registry, Path.of("data"));
            controller = new Controller(registry, storage);
            controller.loadAll();
        }

        @Test
        @DisplayName("Medlemslisten viser alle 10 medlemmer")
        void loadAll_showsAllMembers() {
            assertEquals(10, controller.getMembers().size());
        }

        @Test
        @DisplayName("3 af eksempelmedlemmerne er passive")
        void sampleData_containsThreePassiveMembers() {
            int passiveCounter = 0;
            List<Member> members = controller.getMembers();

            for (Member m : members) {
                if (m.isPassive()) {
                    passiveCounter++;
                }
            }

            assertEquals(3, passiveCounter);
        }

        @Test
        @DisplayName("3 af eksempelmedlemmerne er motionister")
        void sampleData_containsThreeRecreationalMembers() {
            int recreationalMemberCounter = 0;
            List<Member> members = controller.getMembers();

            for (Member m : members) {
                if (!m.isPassive() && !m.isCompetitive()) {
                    recreationalMemberCounter++;
                }
            }

            assertEquals(3, recreationalMemberCounter);
            assertNotEquals(4, recreationalMemberCounter);
        }

        @Test
        @DisplayName("4 af eksempelmedlemmerne er konkurrencesvømmere")
        void sampleData_containsFourCompetitiveMembers() {
            int competitiveMemberCounter = 0;
            List<Member> members = controller.getMembers();

            for (Member m : members) {
                if (m.isCompetitive()) {
                    competitiveMemberCounter++;
                }
            }

            assertEquals(4, competitiveMemberCounter);
            assertNotEquals(5, competitiveMemberCounter);
        }
    }
}