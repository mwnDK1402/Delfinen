package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class TestMembers {
    private static final LocalDate NOW = LocalDate.of(2026, 1, 1);

    static Member passive(int id, String name) {
        return new Member(NOW, new MemberId(id), name,
                LocalDate.of(2002, 5, 6),
                new Membership.Passive(), NOW);
    }

    static Member competitive(int id, String name, Set<Discipline> activeDisciplines) {
        return new Member(
                NOW,
                new MemberId(id),
                name,
                LocalDate.of(1999, 2, 14),
                new Membership.Active(
                        new Activity.Competitive(
                                activeDisciplines.stream().collect(Collectors.toMap(
                                        Function.identity(),
                                        _ -> TrainingResult.NONE
                                )),
                                new EnumMap<>(Discipline.class)
                        )),
                NOW);
    }
}
