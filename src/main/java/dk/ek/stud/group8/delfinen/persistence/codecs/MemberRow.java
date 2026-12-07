package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.MemberId;

import java.time.LocalDate;
import java.util.Set;

public record MemberRow(
        int lineNo,
        MemberId memberId,
        String name,
        LocalDate birthDate,
        ActivityCell type,
        Set<Discipline> activeDisciplines,
        LocalDate joinDate,
        MembershipFeeCells membershipFeeCells) {
}
