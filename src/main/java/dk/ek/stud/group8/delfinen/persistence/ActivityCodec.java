package dk.ek.stud.group8.delfinen.persistence;

final class ActivityCodec {
    static String encode(ActivityCell type) {
        return type.name();
    }

    /**
     * @throws IllegalArgumentException when cell is not a valid {@link ActivityCell}
     */
    static ActivityCell decode(String cell) throws IllegalArgumentException {
        return ActivityCell.valueOf(cell.trim());
    }
}

enum ActivityCell {
    PASSIVE,
    RECREATIONAL,
    COMPETITIVE
}
