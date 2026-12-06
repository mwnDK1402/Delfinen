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
        Member member = new Member(NOW, new MemberId(id), name,
                LocalDate.of(2002, 5, 6),
                new Membership.Passive(), NOW);
        if (paid) {
            member.getMembershipFee().markAsPaid();
        }
        return member;
    }

    static Member competitive(int id, String name, Set<Discipline> activeDisciplines) {
        return new Member(
                NOW,
                new MemberId(id),
                name,
                LocalDate.of(1999, 2, 14),
                new Membership.Active(
                        new Activity.Competitive(
                                activeDisciplines,
                                Map.of(),
                                List.of()
                        )),
                NOW);
    }

    static Member competitive(int id, String name, List<TournamentResult> tournamentResults) {
        var activeDisciplines = tournamentResults.stream()
                .map(TournamentResult::discipline)
                .collect(Collectors.toUnmodifiableSet());
        return new Member(
                NOW,
                new MemberId(id),
                name,
                LocalDate.of(1999, 2, 14),
                new Membership.Active(
                        new Activity.Competitive(
                                activeDisciplines,
                                Map.of(),
                                tournamentResults
                        )),
                NOW);
    }
}
