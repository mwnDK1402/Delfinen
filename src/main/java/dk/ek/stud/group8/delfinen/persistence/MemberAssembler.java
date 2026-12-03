package dk.ek.stud.group8.delfinen.persistence;


import dk.ek.stud.group8.delfinen.domain.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

final class MemberAssembler {
    static MemberRow toMemberRow(Member member) {
        ActivityTypeCell type = switch (member.getMembershipType()) {
            case MembershipType.Active(var activity) -> switch (activity) {
                case ActivityType.Competitive _ -> ActivityTypeCell.COMPETITIVE;
                case ActivityType.Recreational _ -> ActivityTypeCell.RECREATIONAL;
            };
            case MembershipType.Passive _ -> ActivityTypeCell.PASSIVE;
        };
        Set<Discipline> disciplines = switch (member.getMembershipType()) {
            case MembershipType.Active active -> switch (active.type()) {
                case ActivityType.Competitive competitive -> competitive.activeDisciplines();
                case ActivityType.Recreational _ -> Set.of();
            };
            case MembershipType.Passive _ -> Set.of();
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

    static Stream<TrainingResultRow> toResultRows(Member member) {
        if (member.getMembershipType() instanceof MembershipType.Active(ActivityType.Competitive type)) {
            return type.bestTrainingResultByDiscipline().entrySet().stream()
                    .map(e -> new TrainingResultRow(
                            member.getMemberId(), e.getKey(), e.getValue()));
        }

        return Stream.of();
    }

    static Map<MemberId, Map<Discipline, TrainingResult>> groupResults(List<TrainingResultRow> rows) {
        var resultsByMemberId = new HashMap<MemberId, Map<Discipline, TrainingResult>>();
        for (var row : rows) {
            var results = resultsByMemberId.computeIfAbsent(row.memberId(), _ -> new HashMap<>());
            results.put(row.discipline(), row.bestResult());
        }
        return resultsByMemberId;
    }

    static Member assembly(LocalDate now, MemberRow row, Map<Discipline, TrainingResult> results) throws
            Member.BlankNameException, Member.FutureBirthDateException,
            Member.NoActivityTypeException, Member.NoDisciplineException {
        return switch (row.type()) {
            case PASSIVE -> new Member(
                    now,
                    row.memberId(),
                    row.name(),
                    row.birthDate(),
                    new MembershipType.Passive(),
                    row.joinDate());
            case RECREATIONAL -> {
                var type = new ActivityType.Recreational();
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new MembershipType.Active(type),
                        row.joinDate());
            }
            case COMPETITIVE -> {
                var type = new ActivityType.Competitive(
                        results != null ? results : new HashMap<>(),
                        new HashMap<>());
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new MembershipType.Active(type),
                        row.joinDate());
            }
        };
    }
}
