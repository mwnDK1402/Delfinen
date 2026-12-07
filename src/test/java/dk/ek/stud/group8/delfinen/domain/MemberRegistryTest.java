package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.fixture.SequentialRandomGenerator;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStore;
import dk.ek.stud.group8.delfinen.fixture.TestFiles;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.DataInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US1 - Instantiér domæneklasser")
class MemberRegistryTest {
    private static final LocalDate NOW = LocalDate.of(2026, 12, 4);
    private static final LocalDate ADULT_BIRTH_DATE = LocalDate.of(2002, 5, 6);
    private static final Membership PASSIVE = new Membership.Passive();
    private static final Membership RECREATIONAL =
            new Membership.Active(new Activity.Recreational());

    private MemberRegistry registry;

    @BeforeEach
    void setUp() {
        registry = new MemberRegistry(new SequentialRandomGenerator());
    }

    private Member register(String name, LocalDate birthDate, Membership type) {
        return registry.register(NOW, NOW, name, birthDate, type);
    }

    private Member registerPassive(String name) {
        return registry.register(NOW, NOW, name, ADULT_BIRTH_DATE,
                new Membership.Passive());
    }

    private Member registerRecreational(String name) {
        return registry.register(NOW, NOW, name, ADULT_BIRTH_DATE,
                new Membership.Active(new Activity.Recreational()));
    }

    private Member registerCompetitive(String name, Discipline... disciplines) {
        return registry.register(NOW, NOW, name, ADULT_BIRTH_DATE,
                new Membership.Active(new Activity.Competitive(Set.of(disciplines))));
    }

    @DisplayName("Registrering")
    @Nested
    class Registration {
        @DisplayName("Registrering tilføjer medlemmet til samlingen")
        @Test
        void givenEmptyRegistry_whenMemberIsRegistered_thenRegistryContainsOneMember() {
            // Act
            int beforeSize = registry.getMembers().size();

            // Arrange
            register("Flemming", ADULT_BIRTH_DATE, RECREATIONAL);
            int afterSize = registry.getMembers().size();

            // Assert
            assertEquals(0, beforeSize);
            assertEquals(1, afterSize);
        }

        @DisplayName("Et registreret medlem kan findes med ID")
        @Test
        void givenRegisteredMember_whenLookingUpItsId_thenSameNumberIsReturned() {
            // Act
            Member expectedMember = register("Flemming", ADULT_BIRTH_DATE, RECREATIONAL);
            var actualMember = registry.findMemberById(expectedMember.getMemberId()).orElseThrow();

            // Assert
            assertEquals(expectedMember, actualMember);
        }
    }

    @Nested
    @DisplayName("Eksempeldata (data/medlemmer.tsv)")
    class SampleData {
        @TempDir
        private Path dataDir;
        private Controller controller;

        @BeforeEach
        void loadSampleData() throws IOException {
            var paths = DataPaths.inDirectory(dataDir);
            Files.writeString(paths.members(), TestFiles.Members.SAMPLE);

            DataStore store = new DataStore(registry, paths);
            TreasurerRules treasurerRules = new TreasurerRules(registry);
            TeamRules teamRules = new TeamRules(registry);
            controller = new Controller(registry, paths, store, treasurerRules, teamRules);
            controller.loadAll(NOW);
        }

        // shouldShowTenMembers_givenSampleData
        @DisplayName("Medlemslisten viser alle 10 medlemmer")
        @Test
        void givenSampleData_whenGettingMembers_thenThenMembersAreReturned() {
            assertEquals(10, controller.getMembers().size());
        }

        @DisplayName("Givet at klubben har flere medlemmer, når medlemslisten vises, så vises hvert medlem kun én gang")
        @Test
        void givenMultipleMember_whenListIsShown_thenEveryMemberIsShownExactlyOnce() {
            // Act
            var members = registry.getMembers();
            var uniqueMembers = members.stream().distinct().toList();

            // Assert
            assertEquals(uniqueMembers, members);
        }

        @DisplayName("3 af eksempelmedlemmerne er passive")
        @Test
        void givenSampleData_whenGettingMembers_thenThreeArePassive() {
            // Arrange
            int passiveCounter = 0;

            // Act
            List<Member> members = controller.getMembers();
            for (Member m : members) {
                if (m.isPassive()) {
                    passiveCounter++;
                }
            }

            // Assert
            assertEquals(3, passiveCounter);
        }

        @DisplayName("3 af eksempelmedlemmerne er motionister")
        @Test
        void givenSampleData_whenGettingMembers_thenThreeAreRecreational() {
            // Arrange
            int recreationalMemberCounter = 0;

            // Act
            List<Member> members = controller.getMembers();
            for (Member m : members) {
                if (!m.isPassive() && !m.isCompetitive()) {
                    recreationalMemberCounter++;
                }
            }

            // Assert
            assertEquals(3, recreationalMemberCounter);
        }

        @DisplayName("4 af eksempelmedlemmerne er konkurrencesvømmere")
        @Test
        void givenSampleData_whenGettingMembers_thenFourAreCompetitive() {
            // Arrange
            int competitiveMemberCounter = 0;

            // Act
            List<Member> members = controller.getMembers();
            for (Member m : members) {
                if (m.isCompetitive()) {
                    competitiveMemberCounter++;
                }
            }

            // Assert
            assertEquals(4, competitiveMemberCounter);
        }
    }

    @Nested
    @DisplayName("Konkurrencesvømmere")
    class CompetitiveSwimmers {

        @DisplayName("Givet at jeg vælger en svømmer at registrere træningstider for, så kan jeg kun vælge konkurrencesvømmere (ikke motionister eller passive)")
        @Test
        void givenMixedMembers_whenGettingCompetitiveSwimmers_thenOnlyCompetitiveAreReturned() {
            // Arrange
            registerPassive("Passiv");
            registerRecreational("Motionist");
            Member competitive = registerCompetitive("Konkurrence", Discipline.CRAWL);

            // Act
            List<Member> swimmers = registry.getCompetitiveSwimmers();

            // Assert
            assertEquals(1, swimmers.size());
            assertEquals(competitive, swimmers.get(0));
        }

        @DisplayName("Tomt register giver ingen konkurrencesvømmere")
        @Test
        void givenEmptyRegistry_whenGettingCompetitiveSwimmers_thenListIsEmpty() {
            assertTrue(registry.getCompetitiveSwimmers().isEmpty());
        }
    }
}