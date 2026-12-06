package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.domain.Placement;
import dk.ek.stud.group8.delfinen.domain.SwimResult;
import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultRow;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class TournamentResultStore extends FileStore<TournamentResultRow> {
    public TournamentResultStore(Path filePath) {
        super(filePath);
    }

    @Override
    protected String header() {
        return TournamentResultCodec.header();
    }

    @Override
    protected String encode(TournamentResultRow row) {
        return TournamentResultCodec.encode(row);
    }

    @Override
    protected void decode(LocalDate now, LoadResult<TournamentResultRow> result, int lineNo, String row) {
        try {
            result.rows().add(TournamentResultCodec.decode(now, lineNo, row));
        } catch (IllegalArgumentException | DateTimeParseException
                 | Placement.InvalidPlacementException | SwimResult.FutureDateException _) {
            result.corrupt().add(new CorruptRow(lineNo));
        }
    }
}
