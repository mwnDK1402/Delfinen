package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.persistence.DataStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;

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
            Member member = register("Flemming", ADULT_BIRTH_DATE, RECREATIONAL);

            // Assert
            assertEquals(member, registry.findMemberById(member.getMemberId()));
        }
    }

    @Nested
    @DisplayName("Eksempeldata (data/medlemmer.tsv)")
    class SampleData {
        private static final String SAMPLE_MEMBERS_TSV = """
                memberId	name	birthDate	active	activityType	disciplines	joinDate
                118	Freja Nielsen	1987-03-22	false			2015-09-03
                274	Oliver Jensen	2011-07-08	true	COMPETITIVE	CRAWL,BUTTERFLY	2021-02-14
                631	Clara Møller	1996-11-30	true	RECREATIONAL		2023-08-19
                1042	William Andersen	2004-05-17	true	COMPETITIVE	BACKCRAWL	2018-04-02
                1567	Sofie Larsen	1979-09-12	false			2009-01-15
                2019	Lucas Pedersen	2013-02-25	true	COMPETITIVE	CRAWL,BREASTSTROKE	2022-10-01
                2734	Alma Hansen	1990-12-04	true	RECREATIONAL		2024-03-11
                3188	Noa Christensen	2008-06-19	true	COMPETITIVE	BUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE	2020-05-23
                4602	Ida Sørensen	1983-04-09	false			2012-11-30
                5127	Emil Berg	2006-10-27	true	RECREATIONAL		2025-01-08
                """;

        @TempDir
        private Path tempDir;
        private Controller controller;

        @BeforeEach
        void loadSampleData() throws IOException {
            var membersPath = tempDir.resolve("medlemmer.tsv");
            Files.writeString(membersPath, SAMPLE_MEMBERS_TSV);

            DataStorage storage = new DataStorage(registry, tempDir);
            controller = new Controller(registry, storage);
            controller.loadAll();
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
}