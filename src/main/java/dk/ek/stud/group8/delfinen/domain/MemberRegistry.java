package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.*;
import java.util.random.RandomGenerator;

public final class MemberRegistry {
    private final RandomGenerator rng;
    private final Map<MemberId, Member> membersById;

    public MemberRegistry(RandomGenerator rng) {
        this.rng = Objects.requireNonNull(rng);
        this.membersById = new HashMap<>();
    }

    /**
     * Print a number of member ids padded to 4 digits.
     */
    static void main() {
        MemberRegistry memberRegistry = new MemberRegistry(new Random());

        for (int i = 0; i < 100; i++) {
            Member member = memberRegistry.register(
                    LocalDate.now(),
                    LocalDate.now(),
                    "Tobias",
                    LocalDate.of(2000, 5, 5),
                    new Membership.Passive());
            System.out.printf("%04d%n", member.getMemberId().value());
        }
    }

    public void load(List<Member> loaded) {
        for (var member : loaded) {
            membersById.put(member.getMemberId(), member);
        }
    }

    public Member register(
            LocalDate now,
            LocalDate joinDate,
            String name,
            LocalDate birthDate,
            Membership membership) {
        var id = nextId();
        int feeAmount = MembershipFee.calculateFee(now, birthDate, membership);
        MembershipFee membershipFee = new MembershipFee(now, feeAmount, false);
        Member member = new Member(
                now,
                id,
                name,
                birthDate,
                membership,
                membershipFee,
                joinDate);
        membersById.put(id, member);
        return member;
    }

    /**
     * @return null if no member was found
     */
    public Optional<Member> findMemberById(MemberId id) {
        return Optional.ofNullable(membersById.get(id));
    }

    public List<Member> getMembers() {
        return new ArrayList<>(membersById.values());
    }

    public List<Member> getCompetitiveSwimmers() {
        List<Member> result = new ArrayList<>();
        for (Member m : membersById.values()) {
            if (m.isCompetitive()) {
                result.add(m);
            }
        }
        return result;
    }

    private MemberId nextId() {
        var range = IdRange.forMemberCount(membersById.size());

        MemberId id;
        do {
            int value = rng.nextInt(range.min(), range.max());
            id = new MemberId(value);
        } while (membersById.containsKey(id));

        return id;
    }
}
