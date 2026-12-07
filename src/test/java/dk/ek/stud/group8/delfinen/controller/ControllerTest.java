package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.fixture.SequentialRandomGenerator;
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

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US3 - Kontingentindtægt og kontingentstatus")
class ControllerTest {
    MemberRegistry memberRegistry;
    TreasurerRules treasurerRules;
    TeamRules teamRules;
    Controller controller;

    final LocalDate VALID_DATE = LocalDate.of(2002, 5, 6);
    final LocalDate now = LocalDate.of(2026, 1, 1);
    final String VALID_NAME = "TestName";
    final Membership PASSIVE = new Membership.Passive();
    @TempDir
    private Path dataDir;

    @BeforeEach
    void setUp() {
        memberRegistry = new MemberRegistry(new SequentialRandomGenerator());
        var dataPaths = DataPaths.inDirectory(dataDir);
        DataStore storage = new DataStore(memberRegistry, dataDir);
        treasurerRules = new TreasurerRules(memberRegistry);
        teamRules = new TeamRules(memberRegistry);
        controller = new Controller(memberRegistry, dataPaths, storage, treasurerRules, teamRules);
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
                Member member = memberRegistry.register(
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
            Member member = memberRegistry.register(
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
            Member member = memberRegistry.register(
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


}