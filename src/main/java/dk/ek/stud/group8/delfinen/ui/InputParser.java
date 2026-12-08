package dk.ek.stud.group8.delfinen.ui;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InputParser {
    private static final Pattern TIME = Pattern.compile("(\\d{1,2}):([0-5]\\d)\\.(\\d{2})");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private InputParser() { };

    public static Duration parseTime(String input) {
        Matcher m = TIME.matcher(input.trim());
        if (!m.matches()) {
            throw new IllegalArgumentException("Skriv tiden som m:ss.hh, f.eks. 1:05.2\n");
        }

        int minutes = Integer.parseInt(m.group(1));
        int seconds = Integer.parseInt(m.group(2));
        int hundredths = Integer.parseInt(m.group(3));

        Duration time = Duration.ofMinutes(minutes)
                .plusSeconds(seconds)
                .plusMillis(hundredths * 10L);

        if (time.isZero() || time.isNegative()) {
            throw new IllegalArgumentException("Tiden skal være større end 0.");
        }

        return time;
    }

    public static LocalDate parseDate(String input, LocalDate today) {
        LocalDate date;
        try {
            date = LocalDate.parse(input.trim(), DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Skriv datoen som dd-mm-åååå, f.eks. 20-21-2026\n");
        }
        if (date.isAfter(today)) {
            throw new IllegalArgumentException("Datoen må ikke ligge i fremtiden\n");
        }
        return date;
    }
}
