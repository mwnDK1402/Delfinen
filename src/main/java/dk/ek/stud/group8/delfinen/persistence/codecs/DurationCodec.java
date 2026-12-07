package dk.ek.stud.group8.delfinen.persistence.codecs;

import java.time.Duration;

final class DurationCodec {
    /**
     * @throws ArithmeticException if numeric overflow occurs
     */
    static String encode(Duration duration) throws ArithmeticException {
        return String.valueOf(duration.toMillis() / 10L);
    }

    /**
     * @throws NumberFormatException when cell is not a valid {@link Long}
     */
    static Duration decode(String cell) throws NumberFormatException {
        return Duration.ofMillis(Long.parseLong(cell) * 10L);
    }
}
