package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultRow;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class TournamentResultsStore extends FileStore<TournamentResultRow> {
    public TournamentResultsStore(Path filePath) {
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
    protected void decode(LocalDate now, LoadResult<TournamentResultRow> result, int rowNo, String row) {
        try {
            result.rows().add(TournamentResultCodec.decode(now, row));
        } catch (IllegalArgumentException | DateTimeParseException _) {
            result.corrupt().add(new CorruptRow(rowNo));
        }
    }
}
