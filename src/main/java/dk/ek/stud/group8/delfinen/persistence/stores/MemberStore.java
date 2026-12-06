package dk.ek.stud.group8.delfinen.persistence.stores;

import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRowCodec;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public final class MemberStore extends FileStore<MemberRow> {
    public MemberStore(Path filePath) {
        super(filePath);
    }

    @Override
    protected String header() {
        return MemberRowCodec.header();
    }

    @Override
    protected String encode(MemberRow row) {
        return MemberRowCodec.encode(row);
    }

    @Override
    protected void decode(LocalDate now, LoadResult<MemberRow> result, int lineNo, String row) {
        try {
            result.rows().add(MemberRowCodec.decode(lineNo, row));
        } catch (IllegalArgumentException | DateTimeParseException _) {
            result.corrupt().add(new CorruptRow(lineNo));
        }
    }
}