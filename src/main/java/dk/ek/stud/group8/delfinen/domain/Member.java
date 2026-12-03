package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class Member {
    private final MemberId memberId;
    private final String name;
    private final LocalDate birthDate;
    private final LocalDate joinDate;
    private MembershipType membershipType;
    private MembershipFee membershipFee;

    public Member(
            LocalDate now,
            MemberId memberId,
            String name,
            LocalDate birthDate,
            MembershipType membershipType,
            LocalDate joinDate) throws
            BlankNameException, FutureBirthDateException,
            NoActivityTypeException, NoDisciplineException {
        if (name.isBlank()) {
            throw new BlankNameException(name);
        }

        if (birthDate.isAfter(now)) {
            throw new FutureBirthDateException(now, birthDate);
        }

        if (joinDate.isAfter(now)) {
            throw new FutureJoinDateException(now, joinDate);
        }

        if (membershipType instanceof MembershipType.Active(ActivityType type)) {
            if (type == null) {
                throw new NoActivityTypeException();
            }
            if (type instanceof ActivityType.Competitive(
                    Map<Discipline, TrainingResult> bestByDiscipline,
                    _
            )
                    && bestByDiscipline.isEmpty()) {
                throw new NoDisciplineException();
            }
        }

        this.memberId = Objects.requireNonNull(memberId);
        this.name = Objects.requireNonNull(name);
        this.birthDate = Objects.requireNonNull(birthDate);
        this.membershipType = Objects.requireNonNull(membershipType);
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
                && Objects.equals(membershipType, member.membershipType)
                && Objects.equals(joinDate, member.joinDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memberId, name, birthDate, membershipType, joinDate);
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
        return membershipType instanceof MembershipType.Passive;
    }

    public Seniority getSeniority(LocalDate now) {
        return getAgeInYears(Objects.requireNonNull(now)) >= 18
                ? Seniority.SENIOR
                : Seniority.JUNIOR;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = Objects.requireNonNull(membershipType);
    }

    public MembershipFee getMembershipFee() {
        return membershipFee;
    }

    public LocalDate getJoinDate() {
        return joinDate;
    }

    public void registerTrainingResult(Discipline discipline, TrainingResult result) {
        if (membershipType instanceof MembershipType.Active(var type)
                && type instanceof ActivityType.Competitive(
                        var bestByDiscipline,
                        _)) {
            bestByDiscipline.put(
                    Objects.requireNonNull(discipline),
                    Objects.requireNonNull(result));
        } else {
            throw new UnsupportedOperationException("registerTrainingResult cannot be called on members that are not Competitive");
        }
    }

    public Set<Discipline> getDisciplines() {
        if (membershipType instanceof MembershipType.Active(ActivityType type)
                && type instanceof ActivityType.Competitive comp) {
            return comp.activeDisciplines();
        }
        return Set.of();
    }

    public boolean isCompetitive() {
        return membershipType instanceof MembershipType.Active(ActivityType type)
                && type instanceof ActivityType.Competitive;
    }

    public static sealed abstract class MemberException extends RuntimeException permits
            Member.BlankNameException,
            Member.FutureBirthDateException,
            Member.FutureJoinDateException,
            Member.NoActivityTypeException,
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

    public static final class NoActivityTypeException extends MemberException {
        public NoActivityTypeException() {
            super("An active member must have an activity type");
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
