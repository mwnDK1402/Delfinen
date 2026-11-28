package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.TrainingResult;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

final class CompetitiveMemberCodec {
    private static final List<String> HEADER_COLUMNS = List.of(
            "memberId",
            "discipline",
            "bestResultDate",
            "bestResultTime"
    );

    static String header() {
        return String.join(DsvConfig.COLUMN_DELIMITER, HEADER_COLUMNS);
    }

    static String encode(CompetitiveMemberRow row) {
        var idCell = String.valueOf(row.id().value());
        var disciplineCell = row.discipline().name();
        var bestResultDateCell = DateCodec.encode(row.bestResult().date());
        var bestResultTimeCell = DurationCodec.encode(row.bestResult().time());

        return String.join(DsvConfig.COLUMN_DELIMITER,
                idCell,
                disciplineCell,
                bestResultDateCell,
                bestResultTimeCell);
    }

    /**
     * @throws IllegalArgumentException when any cell is invalid
     * @throws DateTimeParseException   when a {@link LocalDate} cell is invalid
     */
    static CompetitiveMemberRow decode(LocalDate now, String row) throws
            IllegalArgumentException, DateTimeParseException {
        var cells = row.split(DsvConfig.COLUMN_DELIMITER, -1);
        if (cells.length != HEADER_COLUMNS.size()) {
            throw new IllegalArgumentException("Wrong number of columns in row: " + row);
        }

        String idCell = cells[0];
        String disciplineCell = cells[1];
        String bestResultDateCell = cells[2];
        String bestResultTimeCell = cells[3];

        var id = new MemberId(Integer.parseInt(idCell));
        var discipline = Discipline.valueOf(disciplineCell);
        var bestResultDate = !bestResultDateCell.isBlank() ? DateCodec.decode(bestResultDateCell) : null;
        var bestResultTime = !bestResultTimeCell.isBlank() ? DurationCodec.decode(bestResultTimeCell) : null;

        if (bestResultDate != null && bestResultTime != null) {
            return new CompetitiveMemberRow(id, discipline, new TrainingResult(now, bestResultDate, bestResultTime));
        } else if (bestResultDate == null && bestResultTime == null) {
            return new CompetitiveMemberRow(id, discipline, TrainingResult.NONE);
        } else {
            throw new IllegalArgumentException("Training result with only one null field is invalid");
        }
    }
}

record CompetitiveMemberRow(MemberId id, Discipline discipline, TrainingResult bestResult) {
}
