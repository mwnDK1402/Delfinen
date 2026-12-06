package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.Placement;
import dk.ek.stud.group8.delfinen.domain.TournamentResult;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public final class TournamentResultCodec {
    private static final List<String> HEADER_COLUMNS = List.of(
            "memberId",
            "discipline",
            "date",
            "time",
            "tournamentName",
            "placement"
    );

    public static String header() {
        return String.join(DsvConfig.COLUMN_DELIMITER, HEADER_COLUMNS);
    }

    public static String encode(TournamentResultRow row) {
        var idCell = String.valueOf(row.memberId().value());
        var disciplineCell = row.result().discipline().name();
        var dateCell = DateCodec.encode(row.result().date());
        var timeCell = DurationCodec.encode(row.result().time());
        var tournamentNameCell = row.result().tournamentName();
        var placementCell = PlacementCodec.encode(row.result().placement());

        return String.join(DsvConfig.COLUMN_DELIMITER,
                idCell,
                disciplineCell,
                dateCell,
                timeCell,
                tournamentNameCell,
                placementCell);
    }

    /**
     * @throws IllegalArgumentException            when any cell is invalid
     * @throws DateTimeParseException              when a {@link LocalDate} cell is invalid
     * @throws Placement.InvalidPlacementException when placement cell is invalid
     */
    public static TournamentResultRow decode(LocalDate now, int lineNo, String row) throws
            IllegalArgumentException, DateTimeParseException,
            Placement.InvalidPlacementException {
        var cells = row.split(DsvConfig.COLUMN_DELIMITER, -1);
        if (cells.length != HEADER_COLUMNS.size()) {
            throw new IllegalArgumentException("Wrong number of columns in row: " + row);
        }

        String idCell = cells[0];
        String disciplineCell = cells[1];
        String dateCell = cells[2];
        String timeCell = cells[3];
        String tournamentName = cells[4];
        String placementCell = cells[5];

        var id = new MemberId(Integer.parseInt(idCell));
        var discipline = Discipline.valueOf(disciplineCell);
        var date = DateCodec.decode(dateCell);
        var time = DurationCodec.decode(timeCell);
        var placement = PlacementCodec.decode(placementCell);

        return new TournamentResultRow(lineNo, id, new TournamentResult(now, date, time, discipline, tournamentName, placement));
    }
}

