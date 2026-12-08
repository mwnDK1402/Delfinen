package dk.ek.stud.group8.delfinen.domain;

import java.util.*;

public class ResultsRules {

    public Map<Discipline, TrainingResult> getBestTrainingResultsByDiscipline(Member member) {
        Objects.requireNonNull(member);

        if (!(member.getMembership() instanceof Membership.Active(Activity activity))
                || !(activity instanceof Activity.Competitive competitive)) {
            throw new IllegalArgumentException("Member is not a competitive swimmer.");
        }
        return competitive.bestTrainingResultByDiscipline();
    }

    public Map<Discipline, List<TournamentResult>> getTournamentResultsByDiscipline(Member member) {
        Objects.requireNonNull(member);

        if (!(member.getMembership() instanceof Membership.Active(Activity activity))
                || !(activity instanceof Activity.Competitive competitive)) {
            throw new IllegalArgumentException("Member is not a competitive swimmer.");
        }

        Map<Discipline, List<TournamentResult>> resultsByDiscipline =
                new EnumMap<>(Discipline.class);

        for (TournamentResult result : competitive.tournamentResults()) {
            Discipline discipline = result.discipline();

            if (!resultsByDiscipline.containsKey(discipline)) {
                resultsByDiscipline.put(discipline, new ArrayList<>());
            }
            resultsByDiscipline.get(discipline).add(result);
        }
        return resultsByDiscipline;
    }
}
