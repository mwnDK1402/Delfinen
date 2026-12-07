package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.TrainingResult;

public record TrainingResultRow(
        int lineNo,
        MemberId memberId,
        Discipline discipline,
        TrainingResult bestResult) {
}

