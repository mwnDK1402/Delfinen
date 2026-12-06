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

    public MembershipFee(LocalDate now, Member member) {
        startDate = now;
        endDate = now.plusYears(1);
        paid = false;

        if (member.isPassive()) {
            amount = 500;
        } else if (member.getSeniority(now) == Seniority.JUNIOR) {
            amount = 1000;
        } else if (member.getAgeInYears(now) >= 60) {
            amount = 1200;
        } else {
            amount = 1600;
        }
    }

    public int getAmount() {
        return amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public boolean getPaid() {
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
