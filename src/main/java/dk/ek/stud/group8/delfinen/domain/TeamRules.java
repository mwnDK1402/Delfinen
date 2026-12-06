package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TeamRules {
    private final MemberRegistry memberRegistry;

    public TeamRules(MemberRegistry memberRegistry) {
        this.memberRegistry = memberRegistry;
    }

    public List<Member> getJuniorTeam() {
        List<Member> juniors = new ArrayList<>();

        for (Member member : memberRegistry.getMembers()) {
            if (member.isCompetitive() && member.getAgeInYears(LocalDate.now()) < 18) {
                juniors.add(member);
            }
        }
        return juniors;
    }

    public List<Member> getSeniorTeam() {
        List<Member> seniors = new ArrayList<>();

        for (Member member : memberRegistry.getMembers()) {
            if (member.isCompetitive() && member.getAgeInYears(LocalDate.now()) >= 18) {
                seniors.add(member);
            }
        }
        return seniors;
    }


}
