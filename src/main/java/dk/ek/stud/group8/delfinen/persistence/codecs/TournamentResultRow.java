package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.TournamentResult;

public record TournamentResultRow(
        int lineNo,
        MemberId memberId,
        TournamentResult result) {
}
