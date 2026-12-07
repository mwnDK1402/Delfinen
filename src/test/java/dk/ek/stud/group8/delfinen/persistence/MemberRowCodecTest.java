package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.Membership;
import dk.ek.stud.group8.delfinen.domain.MembershipFee;
import dk.ek.stud.group8.delfinen.fixture.TestDates;
import dk.ek.stud.group8.delfinen.persistence.codecs.ActivityCell;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRowCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.MembershipFeeCells;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("US14 - DSV-format for medlemmer")
final class MemberRowCodecTest {
    private static MemberRow testMember() {
        LocalDate birthDate = LocalDate.of(1999, 2, 14);
        return new MemberRow(
                6,
                new MemberId(5),
                "Mathias",
                birthDate,
                ActivityCell.PASSIVE,
                Set.of(),
                LocalDate.of(2025, 1, 1),
                new MembershipFeeCells(
                        TestDates.NOW,
                        MembershipFee.calculateFee(TestDates.NOW, birthDate, new Membership.Passive())
                )
        );
    }

    @Nested
    @DisplayName("Gyldig")
    class Valid {
        @DisplayName("TSV-header har bestemte kolonnenavne")
        @Test
        void shouldReturnHeaders_inExactFormat() {
            // Arrange
            var expectedHeader = "memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate\tfeeDate\tfeeSignedAmount";

            // Act
            var actualHeader = MemberRowCodec.header();

            // Assert
            assertEquals(expectedHeader, actualHeader);
        }

        @DisplayName("Medlem bliver skrevet som TSV-række")
        @Test
        void shouldReturnRow_givenValidMember() {
            // Act
            var row = MemberRowCodec.encode(testMember());

            // Assert
            assertEquals("5\tMathias\t1999-02-14\tPASSIVE\t\t2025-01-01\t2026-12-04\t500", row);
        }

        @DisplayName("Medlemsrække bliver indlæst som medlem")
        @Test
        void shouldReturnMember_givenValidRow() {
            // Arrange
            var row = "5\tMathias\t1999-02-14\tPASSIVE\t\t2025-01-01\t2026-12-04\t500";

            // Act
            var member = MemberRowCodec.decode(testMember().lineNo(), row);

            // Assert
            assertEquals(testMember(), member);
        }
    }
}
