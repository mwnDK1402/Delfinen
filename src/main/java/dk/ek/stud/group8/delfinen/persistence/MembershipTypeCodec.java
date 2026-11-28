package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;

import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

final class MembershipTypeCodec {
    static String encode(MembershipType type) {
        String isActive = String.valueOf(type instanceof MembershipType.Active);
        String activityType = ActivityTypeCodec.encode(type);
        String disciplines = DisciplineCodec.encode(switch (type) {
            case MembershipType.Active active -> switch (active.type()) {
                case ActivityType.Competitive competitive -> competitive.bestByDiscipline().keySet();
                case ActivityType.Recreational _ -> Set.of();
            };
            case MembershipType.Passive _ -> Set.of();
        });

        return String.join(DsvConfig.COLUMN_DELIMITER,
                isActive,
                activityType,
                disciplines);
    }

    /**
     * @throws Member.NoActivityTypeException when membership is active but activity type is none
     * @throws Member.NoDisciplineException when member is competitive without a discipline
     * @throws IllegalArgumentException when any cell is invalid
     */
    static MembershipType decode(String isActiveCell, String activityTypeCell, String disciplinesCell)
            throws IllegalArgumentException {
        // Returns false on invalid values
        boolean isActive = Boolean.parseBoolean(isActiveCell);
        // Hvis medlemmerne er passive, har de ingen aktivitetsform
        ActivityTypeCell activityType = ActivityTypeCodec.decode(activityTypeCell);
        Set<Discipline> disciplines = DisciplineCodec.decode(disciplinesCell);
        Map<Discipline, TrainingResult> bestByDiscipline = disciplines.stream()
                .collect(Collectors.toMap(Function.identity(), _ -> TrainingResult.NONE));

        if (!isActive) {
            return new MembershipType.Passive();
        }

        return switch (activityType) {
            case PASSIVE -> throw new Member.NoActivityTypeException();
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
