package dk.ek.stud.group8.delfinen.domain;

public class TreasurerRules {
    private final MemberRegistry memberRegistry;

    public TreasurerRules(MemberRegistry memberRegistry) {
        this.memberRegistry = memberRegistry;
    }

    public int calculateTotalExpectedIncome() {
        int total = 0;

        for(Member member : memberRegistry.getMembers()) {
            total += member.getMembershipFee().getAmount();
        }
        return total;
    }

    public int calculateTotalPaidIncome() {
        int total = 0;

        for (Member member : memberRegistry.getMembers()) {
            if (member.getMembershipFee().getPaid()) {
                total += member.getMembershipFee().getAmount();
            }
        }
        return total;
    }

    public int calculateTotalOutstandingIncome() {
        int total = 0;

        for (Member member : memberRegistry.getMembers()) {
            if (!member.getMembershipFee().getPaid()) {
                total += member.getMembershipFee().getAmount();
            }
        }
        return total;
    }

    public double calculatePaidPercentage() {
        int expected = calculateTotalExpectedIncome();

        if (expected == 0) {
            return 0;
        }
        return (double) calculateTotalPaidIncome() / expected * 100;
    }
}
