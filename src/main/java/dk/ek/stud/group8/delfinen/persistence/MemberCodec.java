package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MemberId;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

final class MemberCodec {
    private static final List<String> HEADER_COLUMNS = List.of(
            "memberId",
            "name",
            "birthDate",    // YYYY-MM-DD
            "activityType", // PASSIVE/RECREATIONAL/COMPETITIVE
            "disciplines",  // BUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE
            "joinDate"      // YYYY-MM-DD
    );

    static String header() {
        return String.join(DsvConfig.COLUMN_DELIMITER, HEADER_COLUMNS);
    }

    static String encode(Member member) {
        var membershipTypeCells = MembershipTypeCodec.encode(member.getMembershipType());
        return String.join(DsvConfig.COLUMN_DELIMITER,
                String.valueOf(member.getMemberId().value()),
                member.getName(),
                DateCodec.encode(member.getBirthDate()),
                membershipTypeCells, // This already contains delimiters
                DateCodec.encode(member.getJoinDate())
        );
    }

    /**
     * @throws IllegalArgumentException on incorrect number of columns or invalid {@link ActivityTypeCell} or {@link Discipline}
     * @throws NumberFormatException    when ID is not a number
     * @throws DateTimeParseException   when any date is invalid
     */
    static MemberRow decode(String row) throws
            IllegalArgumentException,
            DateTimeParseException {
        String[] cells = row.split(DsvConfig.COLUMN_DELIMITER, -1);
        if (cells.length != HEADER_COLUMNS.size()) {
            throw new IllegalArgumentException("Row contains incorrect number of columns"
                    + " (was " + cells.length + " expected " + HEADER_COLUMNS.size() + ")");
        }

        int memberId = Integer.parseInt(cells[0]);
        String name = cells[1];
        LocalDate birthdayDate = DateCodec.decode(cells[2]);
        ActivityTypeCell activityType = ActivityTypeCodec.decode(cells[3]);
        Set<Discipline> activeDisciplines = ActiveDisciplinesCodec.decode(cells[4]);
        LocalDate joinDate = DateCodec.decode(cells[5]);

        return new MemberRow(
                new MemberId(memberId),
                name,
                birthdayDate,
                activityType,
                activeDisciplines,
                joinDate);
    }
}

record MemberRow(
        MemberId memberId,
        String name,
        LocalDate birthDate,
        ActivityTypeCell type,
        Set<Discipline> activeDisciplines,
        LocalDate joinDate) {
}
