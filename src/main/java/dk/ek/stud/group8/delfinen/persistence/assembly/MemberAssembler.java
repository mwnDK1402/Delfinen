package dk.ek.stud.group8.delfinen.persistence.assembly;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.codecs.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

public final class MemberAssembler {
    public static MemberRow toMemberRow(int lineNo, Member member) {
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
        MembershipFeeCells fee = MembershipFeeCells.fromMemberFee(member.getMembershipFee());
        return new MemberRow(
                lineNo,
                member.getMemberId(),
                member.getName(),
                member.getBirthDate(),
                type,
                disciplines,
                member.getJoinDate(),
                fee
        );
    }

    public static Stream<TrainingResultRow> toTrainingRows(Member member) {
        if (member.getMembership() instanceof Membership.Active(Activity.Competitive type)) {
            var rows = new ArrayList<TrainingResultRow>(4);
            var lineNo = DsvConfig.FIRST_ROW_LINE;
            for (var entry : type.bestTrainingResultByDiscipline().entrySet()) {
                rows.add(new TrainingResultRow(lineNo++, member.getMemberId(), entry.getKey(), entry.getValue()));
            }
            return rows.stream();
        }

        return Stream.of();
    }

    public static Stream<TournamentResultRow> toTournamentRows(Member member) {
        if (member.getMembership() instanceof Membership.Active(Activity.Competitive type)) {
            var rows = new ArrayList<TournamentResultRow>(4);
            var lineNo = DsvConfig.FIRST_ROW_LINE;
            for (var result : type.tournamentResults()) {
                rows.add(new TournamentResultRow(lineNo++, member.getMemberId(), result));
            }
            return rows.stream();
        }

        return Stream.of();
    }

    public static Map<MemberId, Map<Discipline, TrainingResult>> groupTrainingResults(List<TrainingResultRow> rows) {
        var resultsByMemberId = new HashMap<MemberId, Map<Discipline, TrainingResult>>();
        for (var row : rows) {
            var results = resultsByMemberId.computeIfAbsent(row.memberId(), _ -> new EnumMap<>(Discipline.class));
            results.put(row.discipline(), row.bestResult());
        }
        return resultsByMemberId;
    }

    public static Map<MemberId, List<TournamentResult>> groupTournamentResults(List<TournamentResultRow> rows) {
        var map = new HashMap<MemberId, List<TournamentResult>>();
        for (var row : rows) {
            map.computeIfAbsent(row.memberId(), _ -> new ArrayList<>()).add(row.result());
        }
        return map;
    }

    public static Member assembly(
            LocalDate now,
            MemberRow row,
            Set<Discipline> activeDisciplines,
            Map<Discipline, TrainingResult> trainingResults,
            List<TournamentResult> tournamentResults) throws
            Member.BlankNameException, Member.FutureBirthDateException,
            Membership.Active.NoActivityException, Activity.Competitive.NoDisciplineException {
        final MembershipFee fee = MembershipFeeCells.toMemberFee(row.membershipFeeCells());
        return switch (row.type()) {
            case PASSIVE -> new Member(
                    now,
                    row.memberId(),
                    row.name(),
                    row.birthDate(),
                    new Membership.Passive(),
                    fee,
                    row.joinDate());
            case RECREATIONAL -> {
                var type = new Activity.Recreational();
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new Membership.Active(type),
                        fee,
                        row.joinDate());
            }
            case COMPETITIVE -> {
                var type = new Activity.Competitive(activeDisciplines, trainingResults, tournamentResults);
                yield new Member(
                        now,
                        row.memberId(),
                        row.name(),
                        row.birthDate(),
                        new Membership.Active(type),
                        fee,
                        row.joinDate());
            }
        };
    }
}
