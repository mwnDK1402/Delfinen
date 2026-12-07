package dk.ek.stud.group8.delfinen.domain;

import java.util.Map;
import java.util.Objects;

public class ResultsRules {

    public Map<Discipline, TrainingResult> getBestTrainingResultsByDiscipline(Member member) {
        Objects.requireNonNull(member);

        if (!(member.getMembership() instanceof Membership.Active(Activity activity))
                || !(activity instanceof Activity.Competitive competitive)) {
            throw new IllegalArgumentException("Member is not a competitive swimmer.");
        }
        return competitive.bestTrainingResultByDiscipline();
    }
}
