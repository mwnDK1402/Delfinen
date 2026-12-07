package dk.ek.stud.group8.delfinen.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("US1 - Kontingent")
final class MembershipFeeTest {
    private static final LocalDate now = LocalDate.of(2026, 12, 4);

    @Test
    @DisplayName("Passivt medlemskab koster 500 kr.")
    void shouldHaveAmount_whenMembershipIsPassive() {
        // Arrange
        var member = arrangeMember(0, new Membership.Passive());
        var fee = new MembershipFee(now, member);

        // Act
        var amount = fee.getAmount();

        // Assert
        assertTrue(member.isPassive(), "Medlemmet skal være passivt");
        assertEquals(500, amount);
    }

    @ParameterizedTest(name = "Medlem på {1} år betaler {0} kr.")
    @CsvSource(value = {
            "1000,0",
            "1000,17",
            "1600,18",
            "1600,59",
            "1200,60",
    })
    @DisplayName("Aktive medlemskaber")
    void shouldHaveAmount_givenAge(int expectedAmount, int age) {
        // Arrange
        var membership = new Membership.Active(new Activity.Recreational());
        var member = arrangeMember(age, membership);
        var fee = new MembershipFee(now, member);

        // Act
        var amount = fee.getAmount();

        // Assert
        assertFalse(member.isPassive(), "Medlemmet skal være aktivt");
        assertEquals(expectedAmount, amount);
    }

    private static Member arrangeMember(int age, Membership membership) {
        String name = "TestName";
        var birthDate = now.minusYears(age);
        MemberId id = new MemberId(1);
        int feeAmount = MembershipFee.calculateFee(now, birthDate, membership);
        MembershipFee fee = new MembershipFee(now, feeAmount, false);
        return new Member(now, id, name, birthDate, membership, fee, now);
    }
}
