package dk.ek.stud.group8.delfinen.domain;

import java.util.*;

/**
 * (Danish: <i>Aktivitetsform</i>)
 */
public sealed interface Activity {
    /**
     * (Danish: <i>Motionist</i>)
     */
    record Recreational() implements Activity {
    }

    /**
     * (Danish: <i>Konkurrencesvømmer</i>)
     */
    record Competitive(
            Map<Discipline, TrainingResult> bestTrainingResultByDiscipline,
            Map<Discipline, Set<TournamentResult>> tournamentResultsByDiscipline
    ) implements Activity {
        public Competitive() {
            this(new EnumMap<>(Discipline.class), new EnumMap<>(Discipline.class));
        }

        public Set<Discipline> activeDisciplines() {
            var keys = new HashSet<>(bestTrainingResultByDiscipline.keySet());
            keys.addAll(tournamentResultsByDiscipline.keySet());
            return keys;
        }

        public void registerTrainingResult(Discipline discipline, TrainingResult result) {
            bestTrainingResultByDiscipline.put(Objects.requireNonNull(discipline), Objects.requireNonNull(result));
        }
    }
}
