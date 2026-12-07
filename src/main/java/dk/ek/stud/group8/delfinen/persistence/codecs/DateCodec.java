package dk.ek.stud.group8.delfinen.persistence.codecs;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateCodec {
    private static final DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;

    /**
     * @return the formatted date string, not null
     */
    public static String encode(LocalDate date) {
        return date.format(fmt);
    }

    /**
     * @return the parsed local date, not null
     * @throws DateTimeParseException if the text cannot be parsed
     */
    public static LocalDate decode(String cell) throws DateTimeParseException {
        return LocalDate.parse(cell, fmt);
    }
}
