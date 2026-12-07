package dk.ek.stud.group8.delfinen.domain;

import java.time.LocalDate;
import java.util.Objects;

final class Age {
    static int inYears(LocalDate now, LocalDate birthDate) {
        return birthDate.until(Objects.requireNonNull(now)).getYears();
    }
}
