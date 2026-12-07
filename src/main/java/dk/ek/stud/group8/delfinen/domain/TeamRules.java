package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TeamRules {
    private final MemberRegistry memberRegistry;

    public TeamRules(MemberRegistry memberRegistry) {
        this.memberRegistry = memberRegistry;
    }

    public List<Member> getJuniorTeam(LocalDate now) {
        List<Member> juniors = new ArrayList<>();

        for (Member member : memberRegistry.getMembers()) {
            if (member.isCompetitive() && member.getSeniority(now) == Seniority.JUNIOR) {
                juniors.add(member);
            }
        }
        return juniors;
    }

    public List<Member> getSeniorTeam(LocalDate now) {
        List<Member> seniors = new ArrayList<>();

        for (Member member : memberRegistry.getMembers()) {
            if (member.isCompetitive() && member.getSeniority(now) == Seniority.SENIOR) {
                seniors.add(member);
            }
        }
        return seniors;
    }
}
