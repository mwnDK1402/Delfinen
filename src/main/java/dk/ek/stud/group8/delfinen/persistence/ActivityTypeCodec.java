package dk.ek.stud.group8.delfinen.persistence;

final class ActivityTypeCodec {
    static String encode(ActivityTypeCell type) {
        return type.name();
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
