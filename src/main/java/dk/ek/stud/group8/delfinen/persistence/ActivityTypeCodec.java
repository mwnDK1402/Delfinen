package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.ActivityType;
import dk.ek.stud.group8.delfinen.domain.MembershipType;

final class ActivityTypeCodec {
    static String encode(MembershipType type) {
        return (switch (type) {
            case MembershipType.Active(var activity) -> switch (activity) {
                case ActivityType.Competitive _ -> ActivityTypeCell.COMPETITIVE;
                case ActivityType.Recreational _ -> ActivityTypeCell.RECREATIONAL;
            };
            case MembershipType.Passive _ -> ActivityTypeCell.PASSIVE;
        }).name();
    }

    /**
     * @throws IllegalArgumentException when cell is not a valid {@link ActivityTypeCell}
     */
    static ActivityTypeCell decode(String cell) throws IllegalArgumentException {
        return !cell.isBlank()
                ? ActivityTypeCell.valueOf(cell.trim())
                : ActivityTypeCell.PASSIVE;
    }
}

enum ActivityTypeCell {
    PASSIVE,
    RECREATIONAL,
    COMPETITIVE
}
