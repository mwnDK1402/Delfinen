package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Medlemskabskontingent for en periode (Danish: <i>Kontingent</i>)
 */
public class MembershipFee {
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final int amount;
    private boolean paid;

    public static int calculateFee(LocalDate now, LocalDate birthDate, Membership membership) {
        int ageInYears = Age.inYears(now, birthDate);
        var seniority = Seniority.fromAge(ageInYears);

        if (membership instanceof Membership.Passive) {
            return 500;
        } else if (seniority == Seniority.JUNIOR) {
            return 1000;
        } else if (ageInYears >= 60) {
            return 1200;
        } else {
            return 1600;
        }
    }

    /**
     * From Member.
     * @param startDate registration or renewal date
     * @param member member to pay the fee
     */
    public MembershipFee(LocalDate startDate, Member member) {
        this(startDate, MembershipFee.calculateFee(startDate, member.getBirthDate(), member.getMembership()), false);
    }

    /**
     * Year-long member-ship.
     * @param startDate registration or renewal date
     * @param amount fee as calculated at startDate
     * @param paid whether the fee is paid or not
     */
    public MembershipFee(LocalDate startDate, int amount, boolean paid) {
        this(startDate, startDate.plusYears(1), amount, paid);
    }

    /**
     * @param startDate registration or renewal date
     * @param endDate expiration date of the membership (exclusive)
     * @param amount fee as calculated at startDate
     * @param paid whether the fee is paid or not
     */
    public MembershipFee(LocalDate startDate, LocalDate endDate, int amount, boolean paid) {
        this.startDate = Objects.requireNonNull(startDate);
        this.endDate = Objects.requireNonNull(endDate);
        this.amount = amount;
        this.paid = paid;
    }

    public int getAmount() {
        return amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public boolean isWithinPeriod(LocalDate date) {
        return !date.isBefore(startDate) && date.isBefore(endDate);
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean isPaid() {
        return paid;
    }

    public void markAsPaid() {
        if (this.paid) {
            throw new IllegalStateException("Membership fee is already paid.");
        }
        this.paid = true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MembershipFee that = (MembershipFee) o;
        return amount == that.amount && paid == that.paid && Objects.equals(startDate, that.startDate) && Objects.equals(endDate, that.endDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startDate, endDate, amount, paid);
    }
}
