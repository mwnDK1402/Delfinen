package dk.ek.stud.group8.delfinen.domain;

import java.time.Duration;
import java.time.LocalDate;

/**
 * (Danish: <i>Træningsresultat</i>)
 */
public final class TrainingResult extends SwimResult {
    public static final TrainingResult NONE = new TrainingResult();

    private TrainingResult() {
        super();
    }

    public TrainingResult(LocalDate now, LocalDate date, Duration time) {
        super(now, date, time);
    }
}
