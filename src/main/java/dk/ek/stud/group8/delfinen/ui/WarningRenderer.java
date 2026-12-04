package dk.ek.stud.group8.delfinen.ui;

import dk.ek.stud.group8.delfinen.domain.Activity;
import dk.ek.stud.group8.delfinen.domain.Discipline;
import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.Membership;
import dk.ek.stud.group8.delfinen.persistence.DataStore.LoadWarnings;

import java.util.Optional;

public final class WarningRenderer {
    public static Optional<String> renderMemberRowWarnings(LoadWarnings warnings) {
        var memberWarnings = warnings.memberRows();
        int corruptRowCount = memberWarnings.size();
        return switch (corruptRowCount) {
            case 0 -> Optional.empty();
            case 1 -> Optional.of("Én medlemsrække var korrupt og kunne ikke indlæses");
            default -> Optional.of("Data for " + corruptRowCount + " medlemmer var korrupt og kunne ikke indlæses");
        };
    }

    public static Optional<String> renderTrainingRowWarnings(LoadWarnings warnings) {
        var trainingWarnings = warnings.trainingRows();
        int corruptRowCount = trainingWarnings.size();
        return switch (corruptRowCount) {
            case 0 -> Optional.empty();
            case 1 -> Optional.of("Én træningsresultatsrække var korrupt og kunne ikke indlæses");
            default -> Optional.of("Data for " + corruptRowCount + " træningsresultater var korrupt og kunne ikke indlæses");
        };
    }

    public static Optional<String> renderTournamentRowWarnings(LoadWarnings warnings) {
        var tournamentWarnings = warnings.tournamentRows();
        int corruptRowCount = tournamentWarnings.size();
        return switch (corruptRowCount) {
            case 0 -> Optional.empty();
            case 1 -> Optional.of("Én stævneresultatsrække var korrupt og kunne ikke indlæses");
            default -> Optional.of("Data for " + corruptRowCount + " stævneresultater var korrupt og kunne ikke indlæses");
        };
    }

    public static Optional<String> renderMemberWarnings(LoadWarnings warnings) {
        var memberWarnings = warnings.members();
        int corruptCount = memberWarnings.size();
        StringBuilder b = new StringBuilder();
        switch (corruptCount) {
            case 0 -> {
                return Optional.empty();
            }
            case 1 -> b.append("Data for ét medlem var korrupt og kunne ikke indlæses:");
            default ->
                    b.append("Data for ").append(corruptCount).append(" medlemmer var korrupt og kunne ikke indlæses:");
        }
        b.append(System.lineSeparator());
        for (var member : memberWarnings) {
            b.append("Medlem #").append(Style.memberId(member.memberId())).append(" ");
            //noinspection ThrowableNotThrown
            switch (member.exception()) {
                case Member.BlankNameException _ -> b.append("må ikke have et tomt navn");
                case Member.FutureBirthDateException e -> b.append("må ikke have en fødselsdag i fremtiden (er ")
                        .append(e.birthDate.format(Style.DATE_FORMAT))
                        .append(")");
                case Membership.Active.NoActivityException _ ->
                        b.append("skal have en aktivitetsform som aktivt medlem");
                case Activity.Competitive.NoDisciplineException _ ->
                        b.append("skal have mindst én disciplin som konkurrencesvømmer");
                case Member.FutureJoinDateException futureJoinDateException ->
                        b.append("må ikke have en registreringsdato i fremtiden (er ")
                                .append(futureJoinDateException.joinDate.format(Style.DATE_FORMAT))
                                .append(")");
                case Activity.Competitive.ResultInInactiveDisciplineException e ->
                        b.append("må ikke have et resultat i en disciplin de ikke er aktiv i (")
                                .append(String.join(", ", e.disciplines.stream().map(Discipline::getDisplayName).toList()))
                                .append(")");
            }
            b.append(System.lineSeparator());
        }

        return Optional.of(b.toString());
    }
}
