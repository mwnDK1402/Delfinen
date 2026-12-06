package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultCodec;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class TrainingResultStore extends FileStore<TrainingResultRow> {
    public TrainingResultStore(Path filePath) {
        super(filePath);
    }

    @Override
    protected String header() {
        return TrainingResultCodec.header();
    }

    @Override
    protected String encode(TrainingResultRow row) {
        return TrainingResultCodec.encode(row);
    }

    @Override
    protected void decode(LocalDate now, LoadResult<TrainingResultRow> result, int lineNo, String row) {
        try {
            result.rows().add(TrainingResultCodec.decode(now, lineNo, row));
        } catch (IllegalArgumentException | DateTimeParseException _) {
            result.corrupt().add(new CorruptRow(lineNo));
        }
    }
}
