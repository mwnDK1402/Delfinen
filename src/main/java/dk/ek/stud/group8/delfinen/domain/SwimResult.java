package dk.ek.stud.group8.delfinen.domain;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Objects;

public abstract sealed class SwimResult
        implements Comparable<Duration>
        permits TrainingResult, TournamentResult {
    private final LocalDate date;
    private final Duration time;

    protected SwimResult(LocalDate now, LocalDate date, Duration time) {
        this.date = Objects.requireNonNull(date);
        this.time = Objects.requireNonNull(time);

        if (date.isAfter(now)) {
            throw new FutureDateException(now, date);
        }
    }

    public LocalDate date() {
        return date;
    }

    public Duration time() {
        return time;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        SwimResult that = (SwimResult) o;
        return Objects.equals(date, that.date) && Objects.equals(time, that.time);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, time);
    }

    @Override
    public int compareTo(Duration o) {
        return time.compareTo(o);
    }

    public static final class FutureDateException extends RuntimeException {
        public final LocalDate now;
        public final LocalDate date;

        public FutureDateException(LocalDate now, LocalDate date) {
            super("The given swim result date was in the future: " + date);
            this.now = now;
            this.date = date;
        }
    }

    @Override
    public String toString() {
        return "SwimResult{" +
                "date=" + date +
                ", time=" + time +
                '}';
    }
}
