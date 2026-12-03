package dk.ek.stud.group8.delfinen.persistence;

final class ActivityTypeCodec {
    static String encode(ActivityTypeCell type) {
        return type.name();
    }

    /**
     * @throws IllegalArgumentException when cell is not a valid {@link ActivityTypeCell}
     */
    static ActivityTypeCell decode(String cell) throws IllegalArgumentException {
        return ActivityTypeCell.valueOf(cell.trim());
    }
}

enum ActivityTypeCell {
    PASSIVE,
    RECREATIONAL,
    COMPETITIVE
}
