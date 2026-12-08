package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.fixture.SequentialRandomGenerator;
import dk.ek.stud.group8.delfinen.fixture.TestDates;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static dk.ek.stud.group8.delfinen.fixture.TestDates.NOW;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US3 - Kontingentindtægt og kontingentstatus")
final class ControllerTest {
    private final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    private final LocalDate now = LocalDate.of(2026, 1, 1);
    private final String VALID_NAME = "TestName";
    private final Membership PASSIVE = new Membership.Passive();

    @TempDir
    private Path dataDir;

    private MemberRegistry registry;
    private Controller controller;

    @BeforeEach
    void setUp() {
        registry = new MemberRegistry(new SequentialRandomGenerator());
        var dataPaths = DataPaths.inDirectory(dataDir);
        DataStore storage = new DataStore(registry, dataDir);
        TreasurerRules treasurerRules = new TreasurerRules(registry);
        var teamRules = new TeamRules(registry);
        var resultsRules = new ResultsRules();
        controller = new Controller(registry, dataPaths, storage, treasurerRules, teamRules, resultsRules);
    }

    @Nested
    @DisplayName("Samlet kontingentindtægt")
    class ExpectedTotalIncome {
        @DisplayName("Beregner forventet samlet kontingentindtægt for 100 medlemmer")
        @Test
        void shouldCalculateExpectedTotalIncome_For100Members() {
            // Arrange
            int expectedTotal = 0;

            for (int i = 0; i < 100; i++) {

                Membership membershipType;

                if (i < 50) {
                    membershipType = PASSIVE;
                } else {
                    membershipType = new Membership.Active(
                            new Activity.Recreational());
                }
                Member member = registry.register(
                        now,
                        now,
                        VALID_NAME,
                        VALID_DATE,
                        membershipType);

                expectedTotal += member.getMembershipFee().getAmount();
            }

            // Act
            int actualTotal = controller.getTotalExpectedIncome();

            // Assert
            assertEquals(expectedTotal, actualTotal);
        }

        @DisplayName("Returnerer 0 kr. når klubben ikke har nogen medlemmer")
        @Test
        void shouldReturnZeroExpectedIncome_whenNoMembersExist() {
            // Arrange
            // Ingen medlemmer registreres

            // Act
            int actualTotal = controller.getTotalExpectedIncome();

            // Assert
            assertEquals(0, actualTotal);
        }
    }

    @Nested
    @DisplayName("Kontingentstatus")
    class MembershipFeeStatus {
        @DisplayName("Markerer et medlems kontingent som betalt")
        @Test
        void shouldMarkMembershipFeeAsPaid() throws IOException {
            // Arrange
            Member member = registry.register(
                    now,
                    now,
                    VALID_NAME,
                    VALID_DATE,
                    PASSIVE);

            // Act
            controller.markAsPaid(member.getMemberId());

            // Assert
            assertTrue(member.getMembershipFee().isPaid());
        }

        @DisplayName("Forhindrer registrering af kontingent, der allerede er betalt")
        @Test
        void shouldThrowException_whenMarkingAlreadyPaidMembershipFee() throws IOException {
            // Arrange
            Member member = registry.register(
                    now,
                    now,
                    VALID_NAME,
                    VALID_DATE,
                    PASSIVE);

            controller.markAsPaid(member.getMemberId());

            // Act + Assert
            assertThrows(IllegalStateException.class,
                    () -> controller.markAsPaid(member.getMemberId()));
        }

        @DisplayName("Medlems-ID, der ikke findes, afvises")
        @Test
        void shouldThrowException_whenMemberDoesNotExist() {
            // Arrange
            MemberId invalidId = new MemberId(99);

            // Act + Assert
            assertThrows(IllegalArgumentException.class,
                    () -> controller.markAsPaid(invalidId));
        }
    }

    @DisplayName("Konkurrencesvømmere")
    @SuppressWarnings("UnusedReturnValue")
    @Nested
    class CompetitiveSwimmers {
        private Member registerPassive(String name) {
            return registry.register(NOW, NOW, name, TestDates.EIGHTEEN_YEARS_AGO,
                    new Membership.Passive());
        }

        private Member registerRecreational(String name) {
            return registry.register(NOW, NOW, name, TestDates.EIGHTEEN_YEARS_AGO,
                    new Membership.Active(new Activity.Recreational()));
        }

        private Member registerCompetitive(String name, Discipline... disciplines) {
            return registry.register(NOW, NOW, name, TestDates.EIGHTEEN_YEARS_AGO,
                    new Membership.Active(new Activity.Competitive(Set.of(disciplines))));
        }

        @DisplayName("Givet at jeg vælger en svømmer at registrere træningstider for, så kan jeg kun vælge konkurrencesvømmere (ikke motionister eller passive)")
        @Test
        void givenMixedMembers_whenGettingCompetitiveSwimmers_thenOnlyCompetitiveAreReturned() {
            // Arrange
            registerPassive("Passiv");
            registerRecreational("Motionist");
            Member competitive = registerCompetitive("Konkurrence", Discipline.CRAWL);

            // Act
            List<Member> swimmers = controller.getCompetitiveSwimmers();

            // Assert
            assertAll(
                    () -> assertEquals(competitive, swimmers.getFirst()),
                    () -> assertEquals(1, swimmers.size())
            );
        }

        @DisplayName("Tomt register giver ingen konkurrencesvømmere")
        @Test
        void givenEmptyRegistry_whenGettingCompetitiveSwimmers_thenListIsEmpty() {
            assertTrue(controller.getCompetitiveSwimmers().isEmpty());
        }
    }

}