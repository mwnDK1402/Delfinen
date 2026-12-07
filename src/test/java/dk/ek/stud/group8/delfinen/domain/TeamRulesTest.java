package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US9 - Vis konkurrencesvømmere fordelt i hold")
class TeamRulesTest {
    private static final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    private static final MemberId VALID_ID = new MemberId(1);
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);
    private static final String VALID_NAME = "TestName";

    private static final LocalDate JUNIOR_BIRTH_DATE = NOW.minusYears(17);
    private static final LocalDate SENIOR_BIRTH_DATE = NOW.minusYears(18);

    private static final MembershipType COMPETITIVE =
            new MembershipType.Active(new ActivityType.Competitive(
                    Map.of(Discipline.CRAWL, TrainingResult.NONE)));
    private static final MembershipType RECREATIONAL = new MembershipType.Active(new ActivityType.Recreational());
    private static final MembershipType PASSIVE = new MembershipType.Passive();


    @DisplayName("Juniorhold")
    @Nested
    class JuniorTeam {

        @Test
        @DisplayName("Konkurrencesvømmere under 18 år vises")
        void shouldReturnCompetitiveMembersUnder18_whenGettingJuniorTeam() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            Member junior = registry.register(NOW, NOW, "Junior", JUNIOR_BIRTH_DATE, COMPETITIVE);
            Member senior = registry.register(NOW, NOW, "Senior", SENIOR_BIRTH_DATE, COMPETITIVE);

            TeamRules teamRules = new TeamRules(registry);

            // Act
            List<Member> result = teamRules.getJuniorTeam();

            // Assert
            assertEquals(List.of(junior), result);
        }

        @Test
        @DisplayName("Tomt juniorhold returnerer en tom liste")
        void shouldReturnEmptyList_whenNoJuniorSwimmersExist() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            Member senior = registry.register(NOW, NOW, "Senior", SENIOR_BIRTH_DATE, COMPETITIVE);

            TeamRules teamRules = new TeamRules(registry);

            // Act
            List<Member> result = teamRules.getJuniorTeam();

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    @DisplayName("Seniorhold")
    @Nested
    class SeniorTeam {

        @Test
        @DisplayName("Konkurrencesvømmere på 18 eller derover vises")
        void shouldReturnCompetitiveMembersAtLeast18_whenGettingSeniorTeam() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            Member junior = registry.register(NOW, NOW, "Junior", JUNIOR_BIRTH_DATE, COMPETITIVE);
            Member senior = registry.register(NOW, NOW, "Senior", SENIOR_BIRTH_DATE, COMPETITIVE);

            TeamRules teamRules = new TeamRules(registry);

            // Act
            List<Member> result = teamRules.getSeniorTeam();

            // Assert
            assertEquals(List.of(senior), result);
        }

        @Test
        @DisplayName("Tomt seniorhold returnerer en tom liste")
        void shouldReturnEmptyList_whenNoSeniorSwimmersExist() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            Member junior = registry.register(NOW, NOW, "Junior", JUNIOR_BIRTH_DATE, COMPETITIVE);

            TeamRules teamRules = new TeamRules(registry);

            // Act
            List<Member> result = teamRules.getSeniorTeam();

            // Assert
            assertTrue(result.isEmpty());
        }
    }

    @DisplayName("Medlemskategorier")
    @Nested
    class MembershipTypes {

        @Test
        @DisplayName("Passive medlemmer og motionister vises ikke på holdene")
        void shouldReturnNotReturnPassiveOrRecreationalMembers_whenGettingTeams() {
            // Arrange
            MemberRegistry registry = new MemberRegistry(new Random());
            Member recreationalJunior = registry.register(NOW, NOW, "Junior", JUNIOR_BIRTH_DATE, RECREATIONAL);
            Member recreationalSenior = registry.register(NOW, NOW, "Senior", SENIOR_BIRTH_DATE, RECREATIONAL);
            Member passiveJunior = registry.register(NOW, NOW, "Junior", JUNIOR_BIRTH_DATE, PASSIVE);
            Member passiveSenior = registry.register(NOW, NOW, "Senior", SENIOR_BIRTH_DATE, PASSIVE);

            TeamRules teamRules = new TeamRules(registry);

            // Act
            List<Member> resultJuniorTeam = teamRules.getJuniorTeam();
            List<Member> resultSeniorTeam = teamRules.getSeniorTeam();

            // Assert
            assertTrue(resultJuniorTeam.isEmpty());
            assertTrue(resultSeniorTeam.isEmpty());
        }
    }
}