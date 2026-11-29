package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.MembershipType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US14 - DSV-format for medlemmer")
final class MemberCodecTest {
    private static final LocalDate now = LocalDate.of(2026, 1, 1);

    private static final Member testMember = new Member(
            now,
            new MemberId(5),
            "Mathias",
            LocalDate.of(1999, 2, 14),
            new MembershipType.Passive(),
            LocalDate.of(2025, 1, 1));

    @Nested
    @DisplayName("Gyldig")
    class Valid {
        @DisplayName("TSV-header har bestemte kolonnenavne")
        @Test
        void shouldReturnHeaders_inExactFormat() {
            // Arrange
            var expectedHeader = "memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate";

            // Act
            var actualHeader = MemberCodec.header();

            // Assert
            assertEquals(expectedHeader, actualHeader);
        }

        @DisplayName("Medlem bliver skrevet som TSV-række")
        @Test
        void shouldReturnRow_givenValidMember() {
            // Act
            var row = MemberCodec.encode(testMember);

            // Assert
            assertEquals("5\tMathias\t1999-02-14\tPASSIVE\t\t2025-01-01", row);
        }

        @DisplayName("Medlemsrække bliver indlæst som medlem")
        @Test
        void shouldReturnMember_givenValidRow() {
            // Arrange
            var row = "5\tMathias\t1999-02-14\tPASSIVE\t\t2025-01-01";

            // Act
            var member = MemberCodec.decode(row);

            // Assert
            assertEquals(testMember, member);
        }
    }
}