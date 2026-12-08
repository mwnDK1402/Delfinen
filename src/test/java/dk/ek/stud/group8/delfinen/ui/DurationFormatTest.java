package dk.ek.stud.group8.delfinen.ui;

import dk.ek.stud.group8.delfinen.ui.DurationFormat.DurationParseError;
import dk.ek.stud.group8.delfinen.ui.DurationFormat.InvalidFormatException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("US10 - Indlæsning af tidsmængder")
final class DurationFormatTest {
    @DisplayName("Input bliver læst som tidsmængde")
    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource(value = {
            // baseline
            "1:04.90;PT1M4.9S",
            "0:32.50;PT32.5S",
            "12:03.07;PT12M3.07S",
            "1:04.9;PT1M4.9S",        // one-digit fraction -> right-padded
            "0:00.00;PT0S",
            // Danish locale
            "1:04,90;PT1M4.9S",
            "0:32,50;PT32.5S",
            "12:03,07;PT12M3.07S",
            "1:04,9;PT1M4.9S",
            "0:00,00;PT0S",
            // trailing zeros in fraction are stripped, not precision errors
            "1:04.900;PT1M4.9S",
            "1:04.9000;PT1M4.9S",
            "1:04,900;PT1M4.9S",
            "1:04.100;PT1M4.1S",
            "1:04.0100;PT1M4.01S",
            // leading zero in fraction is significant (9 cs, not 90)
            "1:04.09;PT1M4.09S",
            "1:04.090;PT1M4.09S",
    }, delimiter = ';')
    void shouldReturnDuration_givenInput(String input, Duration expected) {
        // Act
        var actual = DurationFormat.parse(input);

        // Assert
        assertEquals(expected, actual);
    }

    @DisplayName("Ugyldigt input bliver afvist")
    @ParameterizedTest(name = "{0} giver fejl {1}")
    @CsvSource(value = {
            // EMPTY_INPUT
            "'';EMPTY_INPUT",
            "' ';EMPTY_INPUT",
            "'    ';EMPTY_INPUT",

            // INVALID_FORMAT — structural
            "1;INVALID_FORMAT",                 // no colon
            ":;INVALID_FORMAT",                 // empty minutes
            ":04.90;INVALID_FORMAT",
            "1:;INVALID_FORMAT",                // nothing after colon
            "1:04;INVALID_FORMAT",              // no fraction separator
            "1:2:04.90;INVALID_FORMAT",         // extra colon
            "1,04.90;INVALID_FORMAT",           // comma as M/S separator
            "1:04.90.11;INVALID_FORMAT",        // extra decimal separator

            // INVALID_FORMAT — non-numeric
            "a:04.90;INVALID_FORMAT",
            "1:aa.90;INVALID_FORMAT",
            "1:04.aa;INVALID_FORMAT",

            // INVALID_FORMAT — whitespace inside the value
            "' 1:04.90';INVALID_FORMAT",
            "'1: 04.90';INVALID_FORMAT",
            "'1:04. 90';INVALID_FORMAT",

            // INVALID_FORMAT — minutes overflow int
            "2147483648:04.90;INVALID_FORMAT",

            // SECONDS_OUT_OF_RANGE
            "1:60.00;SECONDS_OUT_OF_RANGE",     // boundary
            "1:75.00;SECONDS_OUT_OF_RANGE",
            "1:99.00;SECONDS_OUT_OF_RANGE",
            "0:60.00;SECONDS_OUT_OF_RANGE",
            "12:60.50;SECONDS_OUT_OF_RANGE",

            // TOO_HIGH_PRECISION — non-zero digit beyond position 2
            "1:04.909;TOO_HIGH_PRECISION",
            "1:04,909;TOO_HIGH_PRECISION",
            "1:04.9001;TOO_HIGH_PRECISION",
            "1:04.0101;TOO_HIGH_PRECISION",
    }, delimiter = ';')
    void shouldThrowError_givenInput(String input, DurationParseError expectedError) {
        // Act
        var e = assertThrows(InvalidFormatException.class, () -> DurationFormat.parse(input));

        // Assert
        assertEquals(expectedError, e.error);
    }

    @SuppressWarnings("DataFlowIssue")
    @DisplayName("null input lukker programmet")
    @Test
    void shouldThrowNPE_whenInputIsNull() {
        // Act + Assert
        assertThrows(NullPointerException.class, () -> DurationFormat.parse(null));
    }

    @DisplayName("Formatet kan skrives og læses uden ændringer")
    @ParameterizedTest()
    @ValueSource(strings = {
            "0:00.00",
            "1:04.90",
            "0:32.50",
            "12:03.07",
            "123:04.56"
    })
    void shouldRoundTrip_givenAPositiveDuration(String expected) {
        // Act
        var parsed = DurationFormat.parse(expected);
        var formatted = DurationFormat.format(parsed);

        // Assert
        assertEquals(expected, formatted);
    }
}
