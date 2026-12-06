package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static dk.ek.stud.group8.delfinen.persistence.TestDates.NOW;

final class TestMembers {
    static Member passive(int id, String name, boolean paid) {
        Membership membership = new Membership.Passive();
        LocalDate birthDate = LocalDate.of(2002, 5, 6);
        MembershipFee fee = new MembershipFee(NOW, MembershipFee.calculateFee(NOW, birthDate, membership), paid);
        return new Member(NOW, new MemberId(id), name,
                birthDate,
                membership, fee, NOW);
    }

    static Member competitive(int id, String name, Set<Discipline> activeDisciplines, boolean paid) {
        LocalDate birthDate = LocalDate.of(1999, 2, 14);
        Membership membership = new Membership.Active(
                new Activity.Competitive(
                        activeDisciplines,
                        Map.of(),
                        List.of()
                ));
        MembershipFee fee = new MembershipFee(NOW, MembershipFee.calculateFee(NOW, birthDate, membership), paid);
        return new Member(
                NOW,
                new MemberId(id),
                name,
                birthDate,
                membership,
                fee,
                NOW);
    }

    static Member competitive(int id, String name, List<TournamentResult> tournamentResults, boolean paid) {
        LocalDate birthDate = LocalDate.of(1999, 2, 14);
        var activeDisciplines = tournamentResults.stream()
                .map(TournamentResult::discipline)
                .collect(Collectors.toUnmodifiableSet());
        Membership membership = new Membership.Active(
                new Activity.Competitive(
                        activeDisciplines,
                        Map.of(),
                        tournamentResults
                ));
        var fee = new MembershipFee(birthDate, MembershipFee.calculateFee(NOW, birthDate, membership), paid);
        return new Member(
                NOW,
                new MemberId(id),
                name,
                birthDate,
                membership,
                fee,
                NOW);
    }
}
