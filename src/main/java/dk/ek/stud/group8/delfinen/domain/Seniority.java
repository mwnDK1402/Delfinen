package dk.ek.stud.group8.delfinen.domain;

public enum Seniority {
    JUNIOR,
    SENIOR;

    public static Seniority fromAge(int ageInYears) {
        return ageInYears >= 18 ? Seniority.SENIOR : Seniority.JUNIOR;
    }
}
