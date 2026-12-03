package dk.ek.stud.group8.delfinen.persistence.assembly;


import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.codecs.ActivityCell;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

public final class MemberAssembler {
    public static MemberRow toMemberRow(Member member) {
        ActivityCell type = switch (member.getMembership()) {
            case Membership.Active(var activity) -> switch (activity) {
                case Activity.Competitive _ -> ActivityCell.COMPETITIVE;
                case Activity.Recreational _ -> ActivityCell.RECREATIONAL;
            };
            case Membership.Passive _ -> ActivityCell.PASSIVE;
        };
        Set<Discipline> disciplines = switch (member.getMembership()) {
            case Membership.Active active -> switch (active.activity()) {
                case Activity.Competitive competitive -> competitive.activeDisciplines();
                case Activity.Recreational _ -> Set.of();
            };
            case Membership.Passive _ -> Set.of();
        };
        return new MemberRow(
                member.getMemberId(),
                member.getName(),
                member.getBirthDate(),
                type,
                disciplines,
                member.getJoinDate()
        );
    }

    public static Stream<TrainingResultRow> toResultRows(Member member) {
        if (member.getMembership() instanceof Membership.Active(Activity.Competitive type)) {
            return type.bestTrainingResultByDiscipline().entrySet().stream()
                    .map(e -> new TrainingResultRow(
                            member.getMemberId(), e.getKey(), e.getValue()));
        }

        return Stream.of();
    }

    public static Map<MemberId, Map<Discipline, TrainingResult>> groupResults(List<TrainingResultRow> rows) {
        var resultsByMemberId = new HashMap<MemberId, Map<Discipline, TrainingResult>>();
        for (var row : rows) {
            var results = resultsByMemberId.computeIfAbsent(row.memberId(), _ -> new EnumMap<>(Discipline.class));
            results.put(row.discipline(), row.bestResult());
        }
        return resultsByMemberId;
    }

    public static Member assembly(LocalDate now, MemberRow row, Map<Discipline, TrainingResult> results) throws
            Member.BlankNameException, Member.FutureBirthDateException,
            Member.NoActivityException, Member.NoDisciplineException {
        return switch (row.type()) {
            case PASSIVE -> new Member(
                    now,
                    row.memberId(),
                    row.name(),
                    row.birthDate(),
                    new Membership.Passive(),
                    row.joinDate());
            case RECREATIONAL -> {
                var type = new Activity.Recreational();
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new Membership.Active(type),
                        row.joinDate());
            }
            case COMPETITIVE -> {
                var type = new Activity.Competitive(
                        results != null ? results : new HashMap<>(),
                        new HashMap<>());
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new Membership.Active(type),
                        row.joinDate());
            }
        };
    }
}
