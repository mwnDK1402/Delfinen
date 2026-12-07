package dk.ek.stud.group8.delfinen.ui;

import java.time.Duration;

public final class DurationParser {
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
