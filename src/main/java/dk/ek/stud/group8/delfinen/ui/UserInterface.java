package dk.ek.stud.group8.delfinen.ui;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.domain.Activity.Competitive;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class UserInterface {
    private static final DateTimeFormatter EU_FORMAT = DateTimeFormatter.ofPattern("dd-MM-uuuu");

    private final Terminal terminal;
    private final Controller controller;

    private final Chairperson chairperson;
    private final Treasurer treasurer;
    private final Coach coach;

    private String lastTournament = "";

    public UserInterface(Terminal terminal, Controller controller) {
        this.terminal = Objects.requireNonNull(terminal);
        this.controller = Objects.requireNonNull(controller);

        chairperson = new Chairperson();
        treasurer = new Treasurer();
        coach = new Coach();
    }

    public void start() throws InterruptedException {
        boolean running = true;
        if (!loadStorage()) return;

        while (running) {
            showWelcome();
            terminal.println();
            terminal.println("Vælg rolle:");
            terminal.println();
            terminal.println(Style.menuItem("1", "Formand", "Opret og se medlemmer"));
            terminal.println(Style.menuItem("2", "Kasserer", "Kontingent og restance"));
            terminal.println(Style.menuItem("3", "Træner", "Hold, tider og top 5"));
            terminal.println();
            terminal.println(Style.menuItem("0", "Afslut", ""));
            terminal.println();

            int choice = readInt("> Vælg: ");

            switch (choice) {
                case 1 -> chairperson.menu();
                case 2 -> treasurer.menu();
                case 3 -> coach.menu();
                case 0 -> running = false;
                default -> terminal.println(Style.error("Ugyldigt valg."));
            }
        }
        terminal.println();
        terminal.println(Style.success("Farvel, og tak for i dag!"));
    }

    /**
     * @return true to continue
     */
    private boolean loadStorage() throws InterruptedException {
        try {
            var warnings = controller.loadAll(LocalDate.now());

            if (warnings.isEmpty()) return true;

            WarningRenderer.renderMemberRowWarnings(warnings).ifPresent(memberRows ->
                    terminal.println(Style.warning("Advarsel: ") + memberRows));
            WarningRenderer.renderTrainingRowWarnings(warnings).ifPresent(trainingRows ->
                    terminal.println(Style.warning("Advarsel: ") + trainingRows));
            WarningRenderer.renderTournamentRowWarnings(warnings).ifPresent(tournamentRows ->
                    terminal.println(Style.warning("Advarsel: ") + tournamentRows));
            WarningRenderer.renderMemberWarnings(warnings).ifPresent(members ->
                    terminal.println(Style.warning("Advarsel: ") + members));

            makeBackup();
            return askContinue();
        } catch (IOException e) {
            terminal.println("Din gemte data kunne ikke indlæses: " + e.getMessage());
            makeBackup();
            return askContinue();
        }
    }

    private void makeBackup() {
        if (controller.backUp()) {
            terminal.println("En sikkerhedskopi er blevet gemt.");
        } else {
            terminal.println("Mindst én fil kunne ikke sikkerhedskopieres.");
        }
    }

    /**
     * @return true to continue
     */
    private boolean askContinue() throws InterruptedException {
        terminal.println("Er du sikker på, du vil fortsætte?");
        var cont = readBoolean("> Fortsæt: ");
        if (cont) return true;
        terminal.println("Programmet lukkes");
        Thread.sleep(3000);
        return false;
    }

    public void showWelcome() {
        terminal.println();
        terminal.println(Style.boxTop());
        terminal.println(Style.boxLine(""));
        terminal.println(Style.boxLine("SVØMMEKLUBBEN DELFINEN"));
        terminal.println(Style.boxLine("Medlemsadministration · v1.0"));
        terminal.println(Style.boxLine(""));
        terminal.println(Style.boxBottom());
        terminal.println(Style.statusLine(LocalDate.now(),
                "Medlemmer: " + controller.getMembers().size()));
        terminal.println(Style.divider());
    }

    private void printHeader(String title, String subTitle, String rightText) {
        terminal.println();
        for (String line : Style.headerBox(title, subTitle, rightText)) {
            terminal.println(line);
        }
    }

    private String disciplineLabel(Member m) {
        if (m.getMembership() instanceof Membership.Active(
                Competitive(Set<Discipline> activeDisciplines, _, _)
        )) {
            StringBuilder text = new StringBuilder();
            for (Discipline d : activeDisciplines) {
                text.append((text.isEmpty()) ? "" : ", ").append(d.getDisplayName());
            }
            return text.toString();
        } else {
            return "";
        }
    }

    private String readNonEmptyString(String prompt) {
        while (true) {
            terminal.print(prompt);
            String input = terminal.readLine().trim();
            if (input.isEmpty()) {
                terminal.println(Style.error("   ✘ Feltet må ikke være tomt."));
                continue;
            }
            if (input.contains("\t")) {
                terminal.println(Style.error("   ✘ Du tror du er smart, hva'?"));
                continue;
            }
            return input;
        }
    }

    private String readStringOrDefaultIfEmpty(String prompt, String defaultValue) {
        while (true) {
            terminal.print(prompt);
            String input = terminal.readLine().trim();
            if (input.isEmpty()) {
                return defaultValue;
            }
            if (input.contains("\t")) {
                terminal.println("Du tror du er smart, hva'?");
                continue;
            }
            return input;
        }
    }

    private int readInt(String prompt) {
        while (true) {
            terminal.print(prompt);
            try {
                return Integer.parseInt(terminal.readLine().trim());
            } catch (NumberFormatException e) {
                terminal.println(Style.error("Skriv et tal."));
            }
        }
    }

    private int readPlacement() {
        terminal.println(Style.statusLineTwo(Style.bold("Indtast placering"), ""));
        terminal.println(Style.divider());

        while (true) {
            var num = readInt("> Placering: ");
            if (num > 0) {
                terminal.println(Style.success("   ✔ Placering godkendt\n"));
                return num;
            }
            terminal.println(Style.error("   ✘ Placering skal være 1 eller derover"));
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            terminal.print(prompt);
            String input = terminal.readLine().trim();
            try {
                return LocalDate.parse(input, EU_FORMAT);
            } catch (DateTimeParseException e) {
                terminal.println("Ugyldig dato. Skriv f.eks. 14-05-2018");
            }
        }
    }

    private LocalDate readBirthDate(String prompt) {
        while (true) {
            LocalDate date = readDate(prompt);
            if (date.isAfter(LocalDate.now())) {
                terminal.println("Fødselsdatoen kan ikke ligge i fremtiden.");
            } else {
                return date;
            }
        }
    }

    private boolean readBoolean(String prompt) {
        while (true) {
            terminal.print(prompt);
            String input = terminal.readLine().trim().toLowerCase(Locale.ROOT);
            switch (input) {
                case "j", "ja", "y" -> {
                    return true;
                }
                case "n", "nej" -> {
                    return false;
                }
                default -> terminal.println("Skriv ja/nej (eller j/n).");
            }
        }
    }

    private LocalDate askForPastDate() {
        terminal.println(Style.statusLineTwo(Style.bold("Indtast dato"), ""));
        terminal.println(Style.divider());
        while (true) {
            terminal.print("> Indtast dato (dd-mm-åååå): ");
            try {
                LocalDate date = InputParser.parseDate(terminal.readLine(), LocalDate.now());
                terminal.println(Style.success("   ✔ Dato godkendt\n"));
                return date;
            } catch (IllegalArgumentException e) {
                terminal.println(Style.error("   ✘ " + e.getMessage()));
            }
        }
    }

    private int askForNumber(String promptText, int max) {
        while (true) {
            terminal.print(promptText);
            try {
                int choice = Integer.parseInt(terminal.readLine().trim());
                if (choice >= 1 && choice <= max) {
                    return choice;
                }
            } catch (NumberFormatException e) {
                // Falder igennem til fejlbeskeden
            }
            terminal.println(Style.error("   ✘ Skriv et tal fra 1 til " + max + "."));
        }
    }

    private final class Chairperson {
        private void menu() {
            boolean running = true;
            while (running) {
                printHeader("Formand", "Vælg handling", controller.getMembers().size() + " medlemmer");
                terminal.println();
                terminal.println(Style.menuItem("1", "Opret medlem", ""));
                terminal.println(Style.menuItem("2", "Vis alle medlemmer", ""));
                terminal.println();
                terminal.println(Style.menuItem("0", "← Tilbage", ""));
                terminal.println();

                int choice = readInt("> Valg: ");
                switch (choice) {
                    case 1 -> createMember();
                    case 2 -> showAllMembers();
                    case 0 -> running = false;
                    default -> terminal.println("Ugyldigt valg.");
                }
            }
        }

        public void createMember() {
            terminal.println();
            terminal.println(Style.statusLineTwo(Style.bold("FORMAND" + Style.getBreadcrumbChevron() + "OPRET MEDLEM"), "(skriv 0 for at annullere)"));
            terminal.println(Style.divider());
            terminal.println();
            terminal.println(Style.helperTextForm("Brug fornavn og efternavn, som det skal stå på medlemskortet"));
            String name = readNonEmptyString("Navn: ");
            terminal.println();
            terminal.println(Style.helperTextForm("Skriv f.eks. 12-06-2012 (dd-MM-yyyy)"));
            LocalDate birthDate = readBirthDate("Fødselsdato: ");
            terminal.println();
            MembershipActivityStatus membership = askForMembershipType();
            Activity activity = null;

            if (membership == MembershipActivityStatus.ACTIVE) {
                var activityType = askForActivityType();
                activity = switch (activityType) {
                    case RECREATIONAL -> new Activity.Recreational();
                    case COMPETITIVE -> new Competitive(askForDisciplines());
                };
            }

            try {
                var realMembership = switch (membership) {
                    case ACTIVE -> new Membership.Active(activity);
                    case PASSIVE -> new Membership.Passive();
                };
                var member = controller.addMember(LocalDate.now(), LocalDate.now(), name, birthDate, realMembership);
                terminal.println();
                var registeredName = member.getName();
                var registeredId = member.getMemberId();
                terminal.println(Style.success("✔ " + registeredName + " er oprettet med medlemsnummer " + Style.memberId(registeredId)));
            } catch (IllegalArgumentException e) {
                terminal.println(Style.error("Medlemmet kunne ikke oprettes: " + e.getMessage()));
            } catch (IOException e) {
                terminal.println(Style.error("Medlemmet blev oprettet, men filen kunne ikke blive gemt: " + e.getMessage()));
            }
        }

        private void showAllMembers() {
            List<Member> members = controller.getMembers();
            terminal.println(Style.heading("Formand" + Style.getBreadcrumbChevron() + "Vis alle medlemmer"));

            if (members.isEmpty()) {
                terminal.println(Style.error("Listen er tom."));
            } else {
                LocalDate today = LocalDate.now();

                terminal.println("  "
                        + Style.padding("Nr", 4) + "  "
                        + Style.padding("Navn", 18) + "  "
                        + Style.paddingLeft("Alder", 5) + "  "
                        + Style.padding("Gruppe", 6) + "  "
                        + Style.padding("Aktivitet", 11) + "  "
                        + "Discipliner");
                terminal.println(Style.divider());

                int juniors = 0, seniors = 0, passive = 0, recreational = 0, competitive = 0;

                for (Member m : members) {
                    boolean junior = m.getSeniority(today) == Seniority.JUNIOR;
                    if (junior) juniors++;
                    else seniors++;

                    String activity;
                    if (m.isPassive()) {
                        passive++;
                        activity = Style.dim(Style.padding("Passiv", 11));
                    } else if (m.isCompetitive()) {
                        competitive++;
                        activity = Style.padding("Konkurrence", 11);
                    } else {
                        recreational++;
                        activity = Style.padding("Motionist", 11);
                    }

                    terminal.println("  "
                            + Style.memberId(m.getMemberId()) + "  "
                            + Style.padding(m.getName(), 18) + "  "
                            + Style.paddingLeft(String.valueOf(m.getAgeInYears(today)), 5) + "  "
                            + Style.padding(junior ? "Junior" : "Senior", 6) + "  "
                            + activity + "  "
                            + disciplineLabel(m));
                }

                terminal.println(Style.divider());
                terminal.println("  " + Style.dim(members.size() + " medlemmer · "
                        + juniors + " junior · " + seniors + " senior · "
                        + passive + " passiv · " + recreational + " motionist · "
                        + competitive + " konkurrence"));
            }
        }

        private MembershipActivityStatus askForMembershipType() {
            while (true) {
                terminal.println(Style.statusLineTwo("Medlemskab:", "Trin 2 af 4"));
                terminal.println("  1. Aktivt");
                terminal.println("  2. Passivt");

                int choice = readInt("Vælg: ");
                switch (choice) {
                    case 1 -> {
                        return MembershipActivityStatus.ACTIVE;
                    }
                    case 2 -> {
                        return MembershipActivityStatus.PASSIVE;
                    }
                    default -> terminal.println("Ugyldigt valg.\n");
                }
            }
        }

        private ActiveMembershipType askForActivityType() {
            while (true) {
                terminal.println();
                terminal.println(Style.statusLineTwo("Aktivitetsform:", "Trin 3 af 4"));
                terminal.println("  1. Motionist");
                terminal.println("  2. Konkurrencesvømmer");

                int choice = readInt("Vælg: ");
                switch (choice) {
                    case 1 -> {
                        return ActiveMembershipType.RECREATIONAL;
                    }
                    case 2 -> {
                        return ActiveMembershipType.COMPETITIVE;
                    }
                    default -> terminal.println("Ugyldigt valg.\n");
                }
            }
        }

        private Set<Discipline> askForDisciplines() {
            Set<Discipline> chosen = new HashSet<>();
            Discipline[] all = Discipline.values();

            while (true) {
                terminal.println();
                terminal.println(Style.statusLineTwo("Vælg disciplin (mindst én):", "Trin 4 af 4"));
                for (int i = 0; i < all.length; i++) {
                    terminal.println("  " + (i + 1) + ". " + all[i].getDisplayName());
                }
                terminal.println("0. Færdig");
                terminal.print("Vælg: ");

                String input = terminal.readLine().trim();
                int choice;
                try {
                    choice = Integer.parseInt(input);
                } catch (NumberFormatException e) {
                    terminal.println("Skriv et tal.");
                    continue;
                }

                if (choice == 0) {
                    if (chosen.isEmpty()) {
                        terminal.println("Du skal vælge mindst én disciplin.");
                        continue;
                    }
                    return chosen;
                }

                if (choice < 1 || choice > all.length) {
                    terminal.println("Ugyldigt valg.");
                    continue;
                }

                Discipline d = all[choice - 1];
                if (chosen.contains(d)) {
                    terminal.println(d + " er allerede valgt.");
                } else {
                    chosen.add(d);
                    terminal.println(d + " tilføjet.");
                }
            }
        }

        enum MembershipActivityStatus {
            ACTIVE,
            PASSIVE
        }

        enum ActiveMembershipType {
            RECREATIONAL,
            COMPETITIVE
        }
    }

    private final class Treasurer {
        private void menu() {
            boolean running = true;
            while (running) {
                printHeader("Kasserer", "Vælg handling", "Kontingent " + "2026");
                terminal.println();
                terminal.println(Style.statLabels(24, "Forventet indtægt", "Indbetalt", "Udestående"));
                terminal.println(Style.statValues(24,
                        Style.money(controller.getTotalExpectedIncome()),
                        Style.money(controller.getTotalPaidIncome()),
                        Style.money(controller.getTotalOutstandingIncome())));
                terminal.println();
                terminal.println(Style.progressBar((int) Math.round(controller.getPaidPercentage()), 32, "betalt"));
                terminal.println();

                terminal.println(Style.menuItem("1", "Vis liste af medlemmer i restance", ""));
                terminal.println(Style.menuItem("2", "Registrer kontingent betaling", ""));
                terminal.println(Style.menuItem("3", "Se en liste over medlemmernes årlige kontingent", ""));
                terminal.println(Style.menuItem("0", "Tilbage\n", ""));

                int choice = readInt("> Valg: ");
                switch (choice) {
                    case 1 -> showOutstandingPayments();
                    case 2 -> markAsPaid();
                    case 3 -> showPaymentOverview();
                    case 0 -> running = false;
                    default -> terminal.println("Ugyldigt valg.");
                }
            }
        }

        private void showPaymentOverview() {
            List<Member> members = controller.getMembers();
            terminal.println(Style.heading("Kasserer" + Style.getBreadcrumbChevron() + "Betalingsoversigt"));

            if (members.isEmpty()) {
                terminal.println(Style.error("Der er ingen medlemmer i klubben."));
            } else {
                terminal.println("  "
                        + Style.padding("Nr", 4) + "  "
                        + Style.padding("Navn", 18) + "  "
                        + Style.padding("Kontingent", 12) + "  "
                        + "Betalingsstatus");
                terminal.println(Style.divider());

                for (Member member : members) {
                    terminal.println("  "
                            + Style.memberId(member.getMemberId()) + "  "
                            + Style.padding(member.getName(), 18) + "  "
                            + Style.padding(Style.money(member.getMembershipFee().getAmount()), 12) + "  "
                            + (member.getMembershipFee().isPaid() ? Style.success("Betalt") : Style.error("I restance")));
                }
            }
        }

        private void markAsPaid() {
            int memberId = readInt("Indtast medlems-ID: ");

            if (memberId < 1) {
                terminal.println("Medlems-ID skal være større end 0.");
                return;
            }
            try {
                MemberId id = new MemberId(memberId);
                controller.markAsPaid(id);
                terminal.println("Kontingentet er registreret som betalt.");
            } catch (IllegalArgumentException e) {
                terminal.println(Style.error("Medlemmet blev ikke fundet."));
            } catch (IllegalStateException e) {
                terminal.println(Style.error("Kontingentet er allerede betalt."));
            } catch (IOException e) {
                terminal.println(Style.error("Betalingen blev registreret, men filen kunne ikke blive gemt: " + e.getMessage()));
            }
        }

        private void showOutstandingPayments() {
            List<Member> members = controller.getMembers();
            terminal.println(Style.heading("Kasserer" + Style.getBreadcrumbChevron() + "Medlemmer i restance"));

            if (members.isEmpty()) {
                terminal.println(Style.error("Der er ingen medlemmer i klubben."));
            } else {
                boolean hasOutstanding = false;

                for (Member member : members) {
                    if (!member.getMembershipFee().isPaid()) {
                        hasOutstanding = true;
                        break;
                    }
                }
                if (!hasOutstanding) {
                    terminal.println(Style.success("Ingen medlemmer er i restance."));
                } else {
                    terminal.println("  "
                            + Style.padding("Nr", 4) + "  "
                            + Style.padding("Navn", 18) + "  "
                            + "Skyldigt beløb");
                    terminal.println(Style.divider());

                    int totalOutstanding = 0;

                    for (Member member : members) {
                        if (!member.getMembershipFee().isPaid()) {
                            int amount = member.getMembershipFee().getAmount();
                            totalOutstanding += amount;

                            terminal.println("  "
                                    + Style.memberId(member.getMemberId()) + "  "
                                    + Style.padding(member.getName(), 18) + "  "
                                    + Style.padding(Style.money(amount), 12));
                        }
                    }
                    terminal.println(Style.divider());
                    terminal.println(" " + Style.dim("Samlet udestående: ")
                            + Style.money(totalOutstanding));
                }
            }
        }
    }

    private final class Coach {
        private void menu() {
            boolean running = true;
            while (running) {
                var competitiveSwimmers = controller.getCompetitiveSwimmers();
                printHeader("Træner", "Registrér konkurrenceresultater", competitiveSwimmers.size() + " konkurrencesvømmere");
                terminal.println();
                terminal.println(Style.menuItem("1", "Registrér ny træningstid", ""));
                terminal.println(Style.menuItem("2", "Registrér stævneresultat", ""));
                terminal.println(Style.menuItem("3", "Se juniorhold", ""));
                terminal.println(Style.menuItem("4", "Se seniorhold", ""));
                terminal.println(Style.menuItem("5", "Vis konkurrencesvømmers resultater", ""));
                terminal.println(Style.menuItem("6", "Se top 5", ""));
                terminal.println();
                terminal.println(Style.menuItem("0", "← Tilbage", ""));
                terminal.println();

                int choice = readInt("> Valg: ");
                switch (choice) {
                    case 1 -> registerTrainingResult(competitiveSwimmers);
                    case 2 -> registerTournamentResults(competitiveSwimmers);
                    case 3 -> showJuniorTeam();
                    case 4 -> showSeniorTeam();
                    case 5 -> showCompetitiveSwimmerResults(competitiveSwimmers);
                    case 6 -> showTop5();
                    case 0 -> running = false;
                    default -> terminal.println("Ugyldigt valg.");
                }
            }
        }

        private void registerTournamentResults(List<Member> competitiveMembers) {
            terminal.println();
            terminal.println(Style.statusLineTwo(Style.bold("Vælg svømmer"), ""));
            terminal.println(Style.divider());

            showCompetitiveMembers(competitiveMembers);

            var member = coach.askForCompetitiveMember();
            var competitive = (Competitive) ((Membership.Active) member.getMembership()).activity();
            terminal.println(Style.success("   ✔ " + member.getName() + " - " + member.getSeniority(LocalDate.now())));
            terminal.println();

            try {
                var result = askTournamentResult(competitive);
                controller.registerTournamentResult(competitive, result);
            } catch (IOException e) {
                terminal.println(Style.error("Stævneresultatet blev registreret, men filen kunne ikke blive gemt: " + e.getMessage()));
            }
        }

        private void showCompetitiveMembers(List<Member> members) {
            if (members.isEmpty()) {
                terminal.println(Style.error("   ✘ Der er ingen konkurrencesvømmere endnu."));
                return;
            }

            LocalDate today = LocalDate.now();

            terminal.println("  "
                    + Style.padding("Nr", 4) + "  "
                    + Style.padding("Navn", 18) + "  "
                    + Style.paddingLeft("Alder", 5) + "  "
                    + Style.padding("Gruppe", 6) + "  "
                    + "Discipliner");
            terminal.println(Style.divider());

            for (Member m : members) {
                boolean junior = m.getSeniority(today) == Seniority.JUNIOR;
                terminal.println("  "
                        + Style.memberId(m.getMemberId()) + "  "
                        + Style.padding(m.getName(), 18) + "  "
                        + Style.paddingLeft(String.valueOf(m.getAgeInYears(today)), 5) + "  "
                        + Style.padding(junior ? "Junior" : "Senior", 6) + "  "
                        + disciplineLabel(m));
            }

            terminal.println(Style.divider());
            terminal.println();
        }

        private TournamentResult askTournamentResult(Competitive competitive) {
            var tournament = askTournament();
            var date = askForPastDate();
            var discipline = askForActiveDiscipline(competitive);
            terminal.println();
            var swimTime = askTournamentTime();
            var placement = readPlacement();
            return new TournamentResult(LocalDate.now(), date, swimTime, discipline, tournament, new Placement(placement));
        }

        private Member askForCompetitiveMember() {
            while (true) {
                terminal.print("> Indtast medlemsnummer: ");
                String input = terminal.readLine().trim();
                int number;

                try {
                    number = Integer.parseInt(input);
                    if (number <= 0) {
                        terminal.println(Style.error("   ✘ Et medlemsnummer er et positivt heltal."));
                        continue;
                    }
                } catch (NumberFormatException e) {
                    terminal.println(Style.error("   ✘ Skriv et medlemsnummer (tal)."));
                    continue;
                }

                var maybeMember = controller.findCompetitiveMember(new MemberId(number));
                if (maybeMember.isPresent()) {
                    Member member = maybeMember.get();
                    if (member.isCompetitive()) {
                        return member;
                    }
                    terminal.println(Style.error("   ✘ Nummer " + number + " er ikke en konkurrencesvømmer. Vælg én fra listen"));
                } else {
                    terminal.println(Style.error("   ✘ Nummer " + number + " findes ikke. Vælg én fra listen"));
                }
            }
        }

        private void registerTrainingResult(List<Member> swimmers) {
            terminal.println();
            terminal.println(Style.statusLineTwo(Style.bold("Vælg svømmer"), ""));
            terminal.println(Style.divider());

            showCompetitiveMembers(swimmers);

            var member = askForCompetitiveMember();
            var competitive = (Competitive) ((Membership.Active) member.getMembership()).activity();
            terminal.println(Style.success("   ✔ " + member.getName() + " - " + member.getSeniority(LocalDate.now())));
            terminal.println();

            var maybePersonalBest = getPersonalBest(competitive);
            if (maybePersonalBest.isEmpty()) return;
            var pb = maybePersonalBest.get();

            try {
                controller.registerTrainingResult(competitive, pb.discipline(), pb.result());
                String name = pb.discipline().getDisplayName().toLowerCase();
                terminal.println(Style.success("Træningstid registreret: " + Style.format(pb.result().time()) + " i " + name));
            } catch (IOException _) {
                terminal.println(Style.error("Kunne ikke gemme filen."));
            }
        }

        private Optional<PersonalBest> getPersonalBest(Competitive competitive) {
            var discipline = askForActiveDiscipline(competitive);
            terminal.println();

            var pb = competitive.bestTrainingResultByDiscipline().get(discipline);
            var time = askTrainingTime(pb);
            if (pb != null && pb.compareTo(time) <= 0) {
                terminal.println(Style.warning("   ✘ Ikke bedre end sidste tid (" + Style.format(pb.time()) + "). Den gamle tid beholdes."));
                return Optional.empty();
            } else {
                terminal.println(Style.success("   ✔ Tid godkendt\n"));
            }

            LocalDate date = askForPastDate();

            var current = new TrainingResult(LocalDate.now(), date, time);
            return Optional.of(new PersonalBest(discipline, current));
        }

        private Duration askTrainingTime(TrainingResult pb) {
            String rightText = pb != null ? "Nuværende rekord: " + Style.format(pb.time()) : "";
            terminal.println(Style.statusLineTwo(Style.bold("Indtast træningstid"), rightText));
            terminal.println(Style.divider());
            return askSwimTime();
        }

        private Duration askTournamentTime() {
            terminal.println(Style.statusLineTwo(Style.bold("Indtast stævnetid"), ""));
            terminal.println(Style.divider());
            Duration duration = askSwimTime();
            terminal.println(Style.success("   ✔ Tid godkendt\n"));
            return duration;
        }

        private Duration askSwimTime() {
            while (true) {
                terminal.print("> Indtast tid (m:ss.hh): ");
                try {
                    return DurationFormat.parse(terminal.readLine().trim());
                } catch (DurationFormat.InvalidFormatException e) {
                    switch (e.error) {
                        case EMPTY_INPUT -> {
                            terminal.println(Style.error("Inputtet må ikke være tomt."));
                        }
                        case INVALID_FORMAT -> {
                            terminal.println(Style.error("Ugyldigt format: kun m:ss.hh accepteres (op til to decimaler)."));
                        }
                        case SECONDS_OUT_OF_RANGE -> {
                            terminal.println(Style.error("Sekund-delen skal være mindre end 60."));
                        }
                        case TOO_HIGH_PRECISION -> {
                            terminal.println(Style.error("Kun to decimaltals præcision understøttes."));
                        }
                    }
                }
            }
        }

        private void showJuniorTeam() {
            List<Member> members = controller.getJuniorTeam();
            showTeam("juniorhold", members);
        }

        private void showSeniorTeam() {
            List<Member> members = controller.getSeniorTeam();
            showTeam("seniorhold", members);
        }

        private void showTeam(String teamName, List<Member> members) {
            LocalDate today = LocalDate.now();

            terminal.println(Style.heading("Træner" + Style.getBreadcrumbChevron() + teamName));

            if (members.isEmpty()) {
                terminal.println(Style.error("Der er ingen svømmere på " + teamName.toLowerCase() + "et."));
            } else {
                terminal.println("  "
                        + Style.padding("Nr", 4) + "  "
                        + Style.padding("Navn", 18) + "  "
                        + Style.paddingLeft("Alder", 5) + "  "
                        + "Discipliner");
                terminal.println(Style.divider());

                for (Member member : members) {
                    terminal.println("  "
                            + Style.memberId(member.getMemberId()) + "  "
                            + Style.padding(member.getName(), 18) + "  "
                            + Style.paddingLeft(String.valueOf(member.getAgeInYears(today)), 5) + "  "
                            + disciplineLabel(member));
                }
                terminal.println(Style.divider());
                terminal.println("  " + Style.dim(members.size() + " svømmere"));
            }
        }

        private void showCompetitiveSwimmerResults(List<Member> competitiveSwimmers) {
            terminal.println();
            terminal.println(Style.heading("Træner" + Style.getBreadcrumbChevron() + "Svømmeresultater"));

            if (competitiveSwimmers.isEmpty()) {
                terminal.println(Style.error("Der er ingen konkurrencesvømmere."));
                return;
            }

            terminal.println(Style.statusLineTwo(Style.bold("Vælg svømmer"), ""));
            terminal.println(Style.divider());

            showCompetitiveMembers(competitiveSwimmers);

            Member member = askForCompetitiveMember();

            terminal.println();
            terminal.print(Style.heading("Resultater for " + member.getName()));

            Map<Discipline, TrainingResult> trainingResults =
                    controller.getBestTrainingResultsByDiscipline(member);

            Map<Discipline, List<TournamentResult>> tournamentResults =
                    controller.getTournamentResultsByDiscipline(member);

            if (trainingResults.isEmpty() && tournamentResults.isEmpty()) {
                terminal.println();
                terminal.println(Style.error("Der er ikke registreret nogen resultater."));
                return;
            }

            if (!trainingResults.isEmpty()) {
                terminal.println(Style.heading("Bedste træningstider"));

                for (Discipline discipline : Discipline.values()) {
                    TrainingResult result = trainingResults.get(discipline);
                    if (result != null) {
                        terminal.println();
                        terminal.println(Style.bold(discipline.getDisplayName()));
                        terminal.println(Style.statusLineTwo(
                                Style.padding("Dato:", 12) + result.date(), ""));
                        terminal.println(Style.statusLineTwo(
                                Style.padding("Tid:", 12) + Style.format(result.time()), ""));
                        terminal.println();
                    }
                }
            }

            if (!tournamentResults.isEmpty()) {
                terminal.print(Style.divider());
                terminal.println(Style.heading("Stævneresultater"));

                for (Discipline discipline : Discipline.values()) {
                    List<TournamentResult> results = tournamentResults.get(discipline);
                    if (results != null) {
                        terminal.println();
                        terminal.println(Style.bold(discipline.getDisplayName()));

                        for (TournamentResult result : results) {
                            terminal.println(Style.statusLineTwo(
                                    Style.padding("Stævne:", 12) + result.tournamentName(), ""));
                            terminal.println(Style.statusLineTwo(
                                    Style.padding("Placering:", 12) + result.placement().number(), ""));
                            terminal.println(Style.statusLineTwo(
                                    Style.padding("Dato:", 12) + result.date(), ""));
                            terminal.println(Style.statusLineTwo(
                                    Style.padding("Tid:", 12) + Style.format(result.time()), ""));
                            terminal.println();
                        }
                    }
                }
            }
            terminal.println(Style.divider());
        }

        private void showTop5() {
            List<Member> swimmers = controller.getCompetitiveSwimmers();

            terminal.println();
            var discipline = askForDisciplineTop5(swimmers);
            terminal.println();
            terminal.println(Style.statusLineTwo(Style.bold("Se top 5"), "Disciplin: " + discipline.getDisplayName()));
            terminal.println(Style.divider());

            record Top5Row(String name, TrainingResult result) {
            }

            List<Top5Row> juniorRows = new ArrayList<>(5);
            List<Top5Row> seniorRows = new ArrayList<>(5);

            for (var member : swimmers) {
                var competitive = (Competitive) ((Membership.Active) member.getMembership()).activity();
                TrainingResult result = competitive.bestTrainingResultByDiscipline().get(discipline);
                if (result != null) {
                    var seniority = member.getSeniority(LocalDate.now());
                    var rows = switch (seniority) {
                        case JUNIOR -> juniorRows;
                        case SENIOR -> seniorRows;
                    };
                    rows.add(new Top5Row(member.getName(), result));
                }
            }

            if (juniorRows.isEmpty() && seniorRows.isEmpty()) {
                terminal.println(Style.error("   ✘ Ingen træningstider registreret blandt konkurrencesvømmerne."));
                return;
            }

            // Sort by result
            Comparator<Top5Row> comparator = (o1, o2) -> o1.result().compareTo(o2.result().time());
            juniorRows.sort(comparator);
            seniorRows.sort(comparator);

            // Only show top 5
            juniorRows = juniorRows.subList(0, Math.min(juniorRows.size(), 5));
            seniorRows = seniorRows.subList(0, Math.min(seniorRows.size(), 5));

            terminal.println(Style.splitBoxTop());
            terminal.println(Style.splitBoxLine("Juniorhold", "Seniorhold"));
            terminal.println(Style.splitBoxBottom());

            final int NAME_COL_WIDTH = 14;
            final int DATE_COL_WIDTH = 10;
            final int TIME_COL_WIDTH = 8;
            final int SINGLE_TABLE_WIDTH = 4 + NAME_COL_WIDTH + DATE_COL_WIDTH + TIME_COL_WIDTH;

            terminal.println("  "
                    + Style.padding("Navn", NAME_COL_WIDTH) + "  "
                    + Style.padding("Dato", DATE_COL_WIDTH) + "  "
                    + Style.paddingLeft("Tid", TIME_COL_WIDTH) + "  "
                    + Style.dim("│") + "  "
                    + Style.padding("Navn", NAME_COL_WIDTH) + "  "
                    + Style.padding("Dato", DATE_COL_WIDTH) + "  "
                    + Style.paddingLeft("Tid", TIME_COL_WIDTH) + "  ");
            terminal.println(Style.splitDividerMid());

            for (int i = 0; i < 5; i++) {
                if (i < juniorRows.size()) {
                    var row = juniorRows.get(i);
                    var name = row.name();
                    var date = row.result.date().format(EU_FORMAT);
                    var time = Style.format(row.result.time());
                    terminal.print("  "
                            + Style.padding(name, NAME_COL_WIDTH) + "  "
                            + Style.padding(date, DATE_COL_WIDTH) + "  "
                            + Style.paddingLeft(time, TIME_COL_WIDTH));
                } else {
                    terminal.print("  " + Style.dim("-".repeat(SINGLE_TABLE_WIDTH)));
                }

                terminal.print(Style.dim("  │"));

                if (i < seniorRows.size()) {
                    var row = seniorRows.get(i);
                    var name = row.name();
                    var date = row.result.date().format(EU_FORMAT);
                    var time = Style.format(row.result.time());
                    terminal.print("  "
                            + Style.padding(name, NAME_COL_WIDTH) + "  "
                            + Style.padding(date, DATE_COL_WIDTH) + "  "
                            + Style.paddingLeft(time, TIME_COL_WIDTH));
                } else {
                    terminal.print("  " + Style.dim("-".repeat(SINGLE_TABLE_WIDTH)));
                }

                terminal.println();
            }
            terminal.println(Style.splitDividerBottom());
            terminal.println();
        }

        private Discipline askForDisciplineTop5(List<Member> swimmers) {
            terminal.println(Style.statusLineTwo(Style.bold("Vælg disciplin"), ""));
            terminal.println(Style.divider());

            Discipline[] options = Discipline.values();
            int[] resultCounts = {0, 0, 0, 0};
            for (var swimmer : swimmers) {
                var competitive = (Competitive) ((Membership.Active)swimmer.getMembership()).activity();
                for (var discipline : competitive.bestTrainingResultByDiscipline().keySet()) {
                    resultCounts[discipline.ordinal()]++;
                }
            }

            for (int i = 0; i < options.length; i++) {
                int resultCount = resultCounts[i];
                String leftText = "  " + (i + 1) + ". " + options[i].getDisplayName();
                String rightText = Style.paddingLeft(resultCount + " træningstider", Style.WIDTH - Style.visibleLength(leftText));
                var optionText = leftText + rightText;
                terminal.println(resultCount > 0 ? optionText : Style.dim(optionText));
            }
            terminal.println();

            var chosenIndex = askForNumber("> Vælg disciplin: ", options.length) - 1;
            Discipline discipline = options[chosenIndex];
            terminal.println(Style.success("   ✔ " + discipline.getDisplayName()));
            return discipline;
        }

        private Discipline askForActiveDiscipline(Competitive competitive) {
            terminal.println(Style.statusLineTwo(Style.bold("Vælg disciplin"), ""));
            terminal.println(Style.divider());

            List<Discipline> options = new ArrayList<>(competitive.activeDisciplines());

            for (int i = 0; i < options.size(); i++) {
                terminal.println("  " + (i + 1) + ". " + options.get(i).getDisplayName());
            }
            terminal.println();

            Discipline discipline = options.get(askForNumber("> Vælg disciplin: ", options.size()) - 1);
            terminal.println(Style.success("   ✔ " + discipline.getDisplayName()));
            return discipline;
        }

        private String askTournament() {
            terminal.println(Style.statusLineTwo(Style.bold("Indtast stævnenavn"), ""));
            terminal.println(Style.divider());
            terminal.println();
            String tournament = lastTournament.isBlank()
                    ? readNonEmptyString("> Stævne: ")
                    : readStringOrDefaultIfEmpty("> Stævne (" + Style.dim(lastTournament) + " hvis tom): ", lastTournament);
            lastTournament = tournament;
            terminal.println(Style.success("   ✔ Stævnenavn godkendt\n"));
            return tournament;
        }

        private record PersonalBest(Discipline discipline, TrainingResult result) {
        }
    }
}
