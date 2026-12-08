package dk.ek.stud.group8.delfinen.ui;

import java.time.Duration;
import java.util.Locale;
import java.util.stream.Stream;

public final class DurationFormat {
    /**
     * Prints boundary values.
     */
    static void main() {
        Stream.of(
                Duration.ofMillis(0),
                Duration.ofMillis(10),
                Duration.ofMillis(100),
                Duration.ofMillis(990),
                Duration.ofMillis(1_000),
                Duration.ofMillis(59_000),
                Duration.ofMillis(60_000),
                Duration.ofMillis(119_000),
                Duration.ofSeconds(-1)
        ).forEachOrdered(d -> System.out.println(DurationFormat.format(d)));
    }

    public static Duration parse(String input) {
        if (input.isBlank()) {
            throw new InvalidFormatException(input, DurationParseError.EMPTY_INPUT);
        }

        try {
            var millis = getMillis(input);
            return Duration.ofMillis(millis);
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException _) {
            throw new InvalidFormatException(input, DurationParseError.INVALID_FORMAT);
        }
    }

    public static String format(Duration duration) {
        if (duration.isNegative()) {
            throw new IllegalArgumentException("Duration must be non-negative: " + duration);
        }
        var minutes = duration.toMinutes();
        var seconds = duration.toSecondsPart();
        var centiseconds = duration.toMillisPart() / 10;
        return String.format(Locale.ROOT, "%d:%02d.%02d", minutes, seconds, centiseconds);
    }

    private static long getMillis(String input) {
        var onColon = input.split(":", -1);
        var mPart = onColon[0];
        var onDecimal = onColon[1].split("[.,]", -1);
        var sPart = onDecimal[0];
        var csPart = onDecimal[1].replaceFirst("0+$", ""); // Remove trailing zeroes

        if (onColon.length > 2 || onDecimal.length > 2) {
            throw new InvalidFormatException(input, DurationParseError.INVALID_FORMAT);
        }

        var minutes = Integer.parseInt(mPart);
        var seconds = Integer.parseInt(sPart);
        var centiseconds = Integer.parseInt((csPart + "00").substring(0, 2));

        if (seconds >= 60) {
            throw new InvalidFormatException(input, DurationParseError.SECONDS_OUT_OF_RANGE);
        }
        if (csPart.length() > 2) {
            throw new InvalidFormatException(input, DurationParseError.TOO_HIGH_PRECISION);
        }

        return ((((minutes * 60L) + seconds) * 100L) + centiseconds) * 10L;
    }

    public static class InvalidFormatException extends RuntimeException {
        public final String input;
        public final DurationParseError error;

        public InvalidFormatException(String input, DurationParseError error) {
            super("Invalid Duration format: " + error);
            this.input = input;
            this.error = error;
        }
    }

    public enum DurationParseError {
        EMPTY_INPUT,
        INVALID_FORMAT,
        SECONDS_OUT_OF_RANGE,
        TOO_HIGH_PRECISION
    }
}
