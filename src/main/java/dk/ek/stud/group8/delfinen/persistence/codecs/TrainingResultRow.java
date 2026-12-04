package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.TournamentResult;
import dk.ek.stud.group8.delfinen.domain.TrainingResult;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public record TrainingResultRow(MemberId memberId, Discipline discipline, TrainingResult bestResult) {
}

