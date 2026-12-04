package dk.ek.stud.group8.delfinen.persistence;


import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.Placement;
import dk.ek.stud.group8.delfinen.domain.TournamentResult;

import java.time.Duration;
import java.time.LocalDate;

import static dk.ek.stud.group8.delfinen.persistence.TestDates.NOW;
import static dk.ek.stud.group8.delfinen.persistence.TestDates.YEAR_AGO;

final class TestTournamentResults {
    public static final String TOURNAMENT_1 = "Sjællandsmesterskaberne";
    public static final String TOURNAMENT_2 = "Københavns Forårsstævne";
    public static final String TOURNAMENT_3 = "Amager Open";
    public static final TournamentResult VALID = of(YEAR_AGO, 100_00, Discipline.CRAWL, TOURNAMENT_1, 1);

    public static TournamentResult of(LocalDate date, long timeInCentiseconds, Discipline discipline, String tournamentName, int placement) {
        return new TournamentResult(NOW, date, Duration.ofMillis(timeInCentiseconds * 10L), discipline, tournamentName, new Placement(placement));
    }
}
