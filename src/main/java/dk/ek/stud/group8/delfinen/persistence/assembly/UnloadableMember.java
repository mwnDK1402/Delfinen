package dk.ek.stud.group8.delfinen.persistence.assembly;

import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MemberId;

public record UnloadableMember(MemberId memberId, Member.MemberException exception) {
}
