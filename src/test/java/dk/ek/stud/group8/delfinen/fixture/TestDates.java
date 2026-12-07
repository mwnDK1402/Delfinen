package dk.ek.stud.group8.delfinen.fixture;

import java.time.LocalDate;

public final class TestDates {
    public static final LocalDate NOW = LocalDate.of(2026, 12, 4);

    public static final LocalDate SIXTY_YEARS_AGO = NOW.minusYears(60);
    public static final LocalDate FIFTY_NINE_YEARS_AGO = NOW.minusYears(59);
    public static final LocalDate EIGHTEEN_YEARS_AGO = NOW.minusYears(18);
    public static final LocalDate SEVENTEEN_YEARS_AGO = NOW.minusYears(10);
    public static final LocalDate YEAR_AGO = NOW.minusYears(1);
    public static final LocalDate NEXT_YEAR = NOW.plusYears(1);
}
