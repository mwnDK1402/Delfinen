package dk.ek.stud.group8.delfinen.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

public final class Member {
    private final MemberId memberId;
    private final String name;
    private final LocalDate birthDate;
    private final LocalDate joinDate;
    private Membership membership;
    private MembershipFee membershipFee;

    /**
     * @throws BlankNameException       when name is blank
     * @throws FutureBirthDateException when birthdate is in the future
     * @throws FutureJoinDateException  when join date is in the future
     */
    public Member(
            LocalDate now,
            MemberId memberId,
            String name,
            LocalDate birthDate,
            Membership membership,
            MembershipFee membershipFee,
            LocalDate joinDate) throws
            BlankNameException, FutureBirthDateException, FutureJoinDateException {
        if (name.isBlank()) {
            throw new BlankNameException(name);
        }

        if (birthDate.isAfter(now)) {
            throw new FutureBirthDateException(now, birthDate);
        }

        if (joinDate.isAfter(now)) {
            throw new FutureJoinDateException(now, joinDate);
        }

        this.memberId = Objects.requireNonNull(memberId);
        this.name = Objects.requireNonNull(name);
        this.birthDate = Objects.requireNonNull(birthDate);
        this.membership = Objects.requireNonNull(membership);
        this.joinDate = Objects.requireNonNull(joinDate);
        this.membershipFee = Objects.requireNonNull(membershipFee);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId)
                && Objects.equals(name, member.name)
                && Objects.equals(birthDate, member.birthDate)
                && Objects.equals(joinDate, member.joinDate)
                && Objects.equals(membership, member.membership)
                && Objects.equals(membershipFee, member.membershipFee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, name, birthDate, joinDate, membership, membershipFee);
    }

    @Override
    public String toString() {
        return "Member{" +
                "memberId=" + memberId.value() +
                ", name='" + name + '\'' +
                '}';
    }

    public String getName() {
        return name;
    }

    public MemberId getMemberId() {
        return memberId;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public int getAgeInYears(LocalDate now) {
        return Age.inYears(now, birthDate);
    }

    public boolean isPassive() {
        return membership instanceof Membership.Passive;
    }

    public Seniority getSeniority(LocalDate now) {
        return Seniority.fromAge(getAgeInYears(now));
    }

    public Membership getMembership() {
        return membership;
    }

    public void setMembership(Membership membership) {
        this.membership = Objects.requireNonNull(membership);
    }

    public MembershipFee getMembershipFee() {
        return membershipFee;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public boolean isCompetitive() {
        return membership instanceof Membership.Active(Activity activity)
                && activity instanceof Activity.Competitive;
    }

    public Set<Discipline> getDisciplines() {
        if (membership instanceof Membership.Active(Activity activity)
        && activity instanceof Activity.Competitive competitive) {
            return competitive.activeDisciplines();
        }
        return Set.of();
    }

    public boolean registerTrainingResult(LocalDate now, Discipline discipline,
                                          LocalDate date, Duration time) {
        if (membership instanceof Membership.Active(Activity activity)
                && activity instanceof Activity.Competitive competitive) {

            TrainingResult result = new TrainingResult(now, date, time);
            TrainingResult current = competitive.bestTrainingResultByDiscipline().get(discipline);

            boolean isNewBest = current == null || time.compareTo(current.time()) < 0;
            if (isNewBest) {
                competitive.registerTrainingResult(discipline, result);   // hans metode, uændret
            }
            return isNewBest;
        }
        throw new IllegalArgumentException("Kun konkurrencesvømmere kan have træningstider");
    }

    public TrainingResult getBestTrainingResult(Discipline discipline) {
        if (membership instanceof Membership.Active(Activity activity)
                && activity instanceof Activity.Competitive competitive) {
            return competitive.bestTrainingResultByDiscipline().get(discipline);
        }
        return null;
    }

    public static sealed abstract class MemberException extends RuntimeException permits
            BlankNameException,
            FutureBirthDateException,
            FutureJoinDateException,
            Membership.Active.NoActivityException,
            Activity.Competitive.NoDisciplineException,
            Activity.Competitive.ResultInInactiveDisciplineException {
        public MemberException(String message) {
            super(message);
        }
    }

    // Should we move this into a Name class instead, wrapping the name attribute?
    public static final class BlankNameException extends MemberException {
        public BlankNameException(String name) {
            super("The given name was blank: " + name);
        }
    }

    public static final class FutureBirthDateException extends MemberException {
        public final LocalDate now;
        public final LocalDate birthDate;

        public FutureBirthDateException(LocalDate now, LocalDate birthDate) {
            super("The given birth date was in the future: " + birthDate);
            this.now = now;
            this.birthDate = birthDate;
        }
    }

    public static final class FutureJoinDateException extends MemberException {
        public final LocalDate now;
        public final LocalDate joinDate;

        public FutureJoinDateException(LocalDate now, LocalDate joinDate) {
            super("The given join date was in the future: " + joinDate);
            this.now = now;
            this.joinDate = joinDate;
        }
    }
}

