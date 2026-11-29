package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class MembershipTypeCodec {
    static String encode(MembershipType type) {
        String activityType = ActivityTypeCodec.encode(type);
        String disciplines = ActiveDisciplinesCodec.encode(switch (type) {
            case MembershipType.Active active -> switch (active.type()) {
                case ActivityType.Competitive competitive -> competitive.bestByDiscipline().keySet();
                case ActivityType.Recreational _ -> Set.of();
            };
            case MembershipType.Passive _ -> Set.of();
        });

        return String.join(DsvConfig.COLUMN_DELIMITER,
                activityType,
                disciplines);
    }

    /**
     * @throws Member.NoActivityTypeException when membership is active but activity type is none
     * @throws Member.NoDisciplineException when member is competitive without a discipline
     * @throws IllegalArgumentException when any cell is invalid
     */
    static MembershipType decode(String activityTypeCell, String disciplinesCell)
            throws IllegalArgumentException {
        // Hvis medlemmerne er passive, har de ingen aktivitetsform
        ActivityTypeCell activityType = ActivityTypeCodec.decode(activityTypeCell);
        Set<Discipline> disciplines = ActiveDisciplinesCodec.decode(disciplinesCell);
        Map<Discipline, TrainingResult> bestByDiscipline = disciplines.stream()
                .collect(Collectors.toMap(Function.identity(), _ -> TrainingResult.NONE));

        return switch (activityType) {
            case PASSIVE -> new MembershipType.Passive();
            case RECREATIONAL -> new MembershipType.Active(new ActivityType.Recreational());
            case COMPETITIVE -> {
                if (bestByDiscipline.isEmpty()) {
                    throw new Member.NoDisciplineException();
                }
                yield new MembershipType.Active(new ActivityType.Competitive(bestByDiscipline));
            }
        };
    }
}
