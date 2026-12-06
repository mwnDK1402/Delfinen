package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public final class MemberRowCodec {
    private static final List<String> HEADER_COLUMNS = List.of(
            "memberId",       // >= 1
            "name",           // (not blank)
            "birthDate",      // YYYY-MM-DD
            "activityType",   // PASSIVE/RECREATIONAL/COMPETITIVE
            "disciplines",    // BUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE
            "joinDate",       // YYYY-MM-DD
            "feeDate",        // YYYY-MM-DD
            "feeSignedAmount" // -500/1000/-1600
    );

    public static String header() {
        return String.join(DsvConfig.COLUMN_DELIMITER, HEADER_COLUMNS);
    }

    public static String encode(MemberRow memberRow) {
        return String.join(DsvConfig.COLUMN_DELIMITER,
                String.valueOf(memberRow.memberId().value()),
                memberRow.name(),
                DateCodec.encode(memberRow.birthDate()),
                ActivityCodec.encode(memberRow.type()),
                ActiveDisciplinesCodec.encode(memberRow.activeDisciplines()),
                DateCodec.encode(memberRow.joinDate()),
                MembershipFeeCodec.encode(memberRow.membershipFeeCells())
        );
    }

    /**
     * @throws IllegalArgumentException on incorrect number of columns or invalid {@link ActivityCell} or {@link Discipline}
     * @throws NumberFormatException    when ID is not a number
     * @throws DateTimeParseException   when any date is invalid
     */
    public static MemberRow decode(int lineNo, String row) throws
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
        ActivityCell activity = ActivityCodec.decode(cells[3]);
        Set<Discipline> activeDisciplines = ActiveDisciplinesCodec.decode(cells[4]);
        LocalDate joinDate = DateCodec.decode(cells[5]);
        MembershipFeeCells membershipFee = MembershipFeeCodec.decode(cells[6], cells[7]);

        return new MemberRow(
                lineNo,
                new MemberId(memberId),
                name,
                birthdayDate,
                activity,
                activeDisciplines,
                joinDate,
                membershipFee
        );
    }
}

