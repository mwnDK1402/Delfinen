package dk.ek.stud.group8.delfinen.domain;

import java.util.*;
import java.util.stream.Collectors;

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
            Set<Discipline> activeDisciplines,
            Map<Discipline, TrainingResult> bestTrainingResultByDiscipline,
            List<TournamentResult> tournamentResults
    ) implements Activity {
        public Competitive {
            Objects.requireNonNull(activeDisciplines);
            Objects.requireNonNull(bestTrainingResultByDiscipline);
            Objects.requireNonNull(tournamentResults);

            if (activeDisciplines.isEmpty()) {
                throw new NoDisciplineException();
            }

            var trainingDisciplines = bestTrainingResultByDiscipline.keySet();
            var tournamentDisciplines = tournamentResults.stream().map(TournamentResult::discipline).collect(Collectors.toUnmodifiableSet());
            var inactiveDisciplines = new HashSet<>(trainingDisciplines);
            inactiveDisciplines.addAll(tournamentDisciplines);
            inactiveDisciplines.removeAll(activeDisciplines);
            if (!inactiveDisciplines.isEmpty()) {
                throw new ResultInInactiveDisciplineException(inactiveDisciplines);
            }
        }

        public Competitive(Set<Discipline> activeDisciplines) {
            this(activeDisciplines, new EnumMap<>(Discipline.class), new ArrayList<>());
        }

        /**
         * @return the best result (if not beaten)
         */
        public Optional<TrainingResult> registerTrainingResult(Discipline discipline, TrainingResult result) {
            Objects.requireNonNull(discipline);
            Objects.requireNonNull(result);

            if (!activeDisciplines.contains(discipline)) {
                throw new ResultInInactiveDisciplineException(discipline);
            }

            TrainingResult current = bestTrainingResultByDiscipline().get(discipline);
            boolean isNewBest = current == null || result.time().compareTo(current.time()) < 0;
            if (!isNewBest) {
                return Optional.of(current);
            }

            bestTrainingResultByDiscipline.put(discipline, result);
            return Optional.empty();
        }

        public void registerTournamentResult(TournamentResult result) {
            if (!activeDisciplines.contains(result.discipline())) {
                throw new ResultInInactiveDisciplineException(result.discipline());
            }
            tournamentResults.add(result);
        }

        public static final class NoDisciplineException extends Member.MemberException {
            public NoDisciplineException() {
                super("A competitive member must have at least one discipline");
            }
        }

        public static final class ResultInInactiveDisciplineException extends Member.MemberException {
            public final Set<Discipline> disciplines;

            public ResultInInactiveDisciplineException(Discipline... disciplines) {
                this(Set.of(disciplines));
            }

            public ResultInInactiveDisciplineException(Set<Discipline> disciplines) {
                super("You cannot add a result for a member in a discipline they're not active in");
                this.disciplines = disciplines;
            }
        }
    }
}
