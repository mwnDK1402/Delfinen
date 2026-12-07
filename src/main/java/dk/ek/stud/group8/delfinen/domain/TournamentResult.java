package dk.ek.stud.group8.delfinen.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;

/**
 * (Danish: <i>Stævneresultat</i>)
 */
public final class TournamentResult extends SwimResult {
    private final Discipline discipline;
    private final String tournamentName;
    private final Placement placement;

    public TournamentResult(LocalDate now, LocalDate date, Duration time, Discipline discipline, String tournamentName, Placement placement) {
        super(now, date, time);
        this.discipline = Objects.requireNonNull(discipline);
        this.tournamentName = Objects.requireNonNull(tournamentName);
        this.placement = Objects.requireNonNull(placement);
    }

    public Discipline discipline() {
        return discipline;
    }

    public String tournamentName() {
        return tournamentName;
    }

    public Placement placement() {
        return placement;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        TournamentResult that = (TournamentResult) o;
        return discipline == that.discipline && Objects.equals(tournamentName, that.tournamentName) && Objects.equals(placement, that.placement);
    }

    @Override
    public String toString() {
        return "TournamentResult{" +
                "date=" + date() +
                ", time=" + time() +
                ", discipline=" + discipline +
                ", tournamentName='" + tournamentName + '\'' +
                ", placement=" + placement.number() +
                '}';
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), discipline, tournamentName, placement);
    }
}
