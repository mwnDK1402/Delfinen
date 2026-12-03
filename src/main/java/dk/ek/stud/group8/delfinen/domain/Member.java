package dk.ek.stud.group8.delfinen.domain;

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
     * @throws NoActivityException      when member is active but activity is null
     * @throws NoDisciplineException    when member is competitive but has no active disciplines
     * @throws FutureJoinDateException  when join date is in the future
     */
    public Member(
            LocalDate now,
            MemberId memberId,
            String name,
            LocalDate birthDate,
            Membership membership,
            LocalDate joinDate) throws
            BlankNameException, FutureBirthDateException,
            NoActivityException, NoDisciplineException, FutureJoinDateException {
        if (name.isBlank()) {
            throw new BlankNameException(name);
        }

        if (birthDate.isAfter(now)) {
            throw new FutureBirthDateException(now, birthDate);
        }

        if (joinDate.isAfter(now)) {
            throw new FutureJoinDateException(now, joinDate);
        }

        if (membership instanceof Membership.Active(Activity activity)) {
            if (activity == null) {
                throw new NoActivityException();
            }
            if (activity instanceof Activity.Competitive comp && comp.activeDisciplines().isEmpty()) {
                throw new NoDisciplineException();
            }
        }

        this.memberId = Objects.requireNonNull(memberId);
        this.name = Objects.requireNonNull(name);
        this.birthDate = Objects.requireNonNull(birthDate);
        this.membership = Objects.requireNonNull(membership);
        this.joinDate = Objects.requireNonNull(joinDate);
        this.membershipFee = new MembershipFee(now, this);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Member member = (Member) o;
        return Objects.equals(memberId, member.memberId)
                && Objects.equals(name, member.name)
                && Objects.equals(birthDate, member.birthDate)
                && Objects.equals(membership, member.membership)
                && Objects.equals(joinDate, member.joinDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, name, birthDate, membership, joinDate);
    }

    @Override
    public String toString() {
        return "Member{" +
                "memberId=" + memberId +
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
        return birthDate.until(Objects.requireNonNull(now)).getYears();
    }

    public boolean isPassive() {
        return membership instanceof Membership.Passive;
    }

    public Seniority getSeniority(LocalDate now) {
        return getAgeInYears(Objects.requireNonNull(now)) >= 18
                ? Seniority.SENIOR
                : Seniority.JUNIOR;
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

    public Set<Discipline> getDisciplines() {
        if (membership instanceof Membership.Active(Activity activity)
                && activity instanceof Activity.Competitive comp) {
            return comp.activeDisciplines();
        }
        return Set.of();
    }

    public boolean isCompetitive() {
        return membership instanceof Membership.Active(Activity activity)
                && activity instanceof Activity.Competitive;
    }

    public static sealed abstract class MemberException extends RuntimeException permits
            Member.BlankNameException,
            Member.FutureBirthDateException,
            Member.FutureJoinDateException,
            Member.NoActivityException,
            Member.NoDisciplineException,
            Member.ResultInInactiveDisciplineException {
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

    public static final class NoActivityException extends MemberException {
        public NoActivityException() {
            super("An active member must have an activity activity");
        }
    }

    public static final class NoDisciplineException extends MemberException {
        public NoDisciplineException() {
            super("A competitive member must have at least one discipline");
        }
    }

    public static final class ResultInInactiveDisciplineException extends MemberException {
        public final Discipline discipline;

        public ResultInInactiveDisciplineException(Discipline discipline) {
            super("You cannot add a result for a member in a discipline they're not active in");
            this.discipline = discipline;
        }
    }
}
