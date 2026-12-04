package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.TournamentResult;

public record TournamentResultRow(MemberId memberId, Discipline discipline, TournamentResult result) {
}
