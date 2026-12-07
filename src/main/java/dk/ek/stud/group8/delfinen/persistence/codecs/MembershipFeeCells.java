package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.MembershipFee;

import java.time.LocalDate;

/**
 * @param signedAmount negative if unpaid
 */
public record MembershipFeeCells(LocalDate startDate, int signedAmount) {
    public static MembershipFee toMemberFee(MembershipFeeCells cells) {
        int amount = Math.abs(cells.signedAmount);
        boolean paid = cells.signedAmount >= 0;
        return new MembershipFee(cells.startDate(), amount, paid);
    }

    public static MembershipFeeCells fromMemberFee(MembershipFee fee) {
        int signedAmount = fee.isPaid()
                ? fee.getAmount()
                : -fee.getAmount();
        return new MembershipFeeCells(fee.getStartDate(), signedAmount);
    }
}

