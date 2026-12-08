package dk.ek.stud.group8.delfinen.domain;

import dk.ek.stud.group8.delfinen.fixture.SequentialRandomGenerator;
import dk.ek.stud.group8.delfinen.fixture.TestDates;
import dk.ek.stud.group8.delfinen.fixture.TestMembers;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US3 - Samlet kontingentindtægt")
final class TreasurerRulesTest {
    private TreasurerRules rules;

    @BeforeEach
    void setUp() {
        var registry = registerFixtureMembers();
        rules = new TreasurerRules(registry);
    }

    /**
     * Group                         Fees per name  Total
     * ----------------------------  -------------  ------
     * Passive (2 names x 4)                  2000   4000
     * Recreational (2 names x 4)             5400  10800
     * Competitive (2 names x 4)              5400  10800
     * ----------------------------  -------------  ------
     * Expected total income                        25600
     * Arrears (IDs 1-12)                           12800
     * Paid (IDs 13-24)                             12800
     */
    private static @NonNull MemberRegistry registerFixtureMembers() {
        var registry = new MemberRegistry(new SequentialRandomGenerator());
        TestMembers.registerAllAges(registry, "Passivan Arrears", new Membership.Passive());
        TestMembers.registerAllAges(registry, "Recreationallan Arrears", new Membership.Active(new Activity.Recreational()));
        TestMembers.registerAllAges(registry, "Competitiva Arrears", new Membership.Active(new Activity.Competitive(
                Set.of(Discipline.CRAWL, Discipline.BREASTSTROKE, Discipline.BUTTERFLY),
                Map.ofEntries(
                        Map.entry(Discipline.CRAWL, new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofSeconds(99))),
                        Map.entry(Discipline.BUTTERFLY, new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofSeconds(112)))
                ),
                List.of()
        )));

        TestMembers.registerAllAges(registry, "Passivan Paidicus", new Membership.Passive());
        TestMembers.registerAllAges(registry, "Recreationallan Paidicus", new Membership.Active(new Activity.Recreational()));
        TestMembers.registerAllAges(registry, "Competitiva Paidicus", new Membership.Active(new Activity.Competitive(
                Set.of(Discipline.CRAWL, Discipline.BREASTSTROKE, Discipline.BUTTERFLY),
                Map.ofEntries(
                        Map.entry(Discipline.CRAWL, new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofSeconds(99))),
                        Map.entry(Discipline.BUTTERFLY, new TrainingResult(TestDates.NOW, TestDates.YEAR_AGO, Duration.ofSeconds(112)))
                ),
                List.of()
        )));
        for (int i = 1 + 12; i <= 24; i++) {
            var member = registry.findMemberById(new MemberId(i)).orElseThrow();
            member.getMembershipFee().markAsPaid();
        }
        return registry;
    }

    @Test
    void calculateTotalExpectedIncome() {
        // Arrange
        final int EXPECTED = 25600;

        // Act
        final int ACTUAL = rules.calculateTotalExpectedIncome();

        // Assert
        assertEquals(EXPECTED, ACTUAL);
    }

    @Test
    void calculateTotalPaidIncome() {
        // Arrange
        final int EXPECTED = 12800;

        // Act
        final int ACTUAL = rules.calculateTotalPaidIncome();

        // Assert
        assertEquals(EXPECTED, ACTUAL);
    }

    @Test
    void calculateTotalOutstandingIncome() {
        // Arrange
        final int EXPECTED = 12800;

        // Act
        final int ACTUAL = rules.calculateTotalOutstandingIncome();

        // Assert
        assertEquals(EXPECTED, ACTUAL);
    }

    @Test
    void calculatePaidPercentage() {
        // Arrange
        final double EXPECTED = 50d;

        // Act
        final double ACTUAL = rules.calculatePaidPercentage();

        // Assert
        assertEquals(EXPECTED, ACTUAL);
    }
}
