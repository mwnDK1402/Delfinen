package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.DataBackup;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStore;
import dk.ek.stud.group8.delfinen.persistence.DataStore.LoadWarnings;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class Controller {
    private final MemberRegistry registry;
    private final DataPaths paths;
    private final DataStore store;
    private final TreasurerRules treasurerRules;
    private final TeamRules teamRules;

    public Controller(MemberRegistry registry, DataPaths paths, DataStore store, TreasurerRules treasurerRules, TeamRules teamRules) {
        this.registry = Objects.requireNonNull(registry);
        this.paths = Objects.requireNonNull(paths);
        this.store = Objects.requireNonNull(store);
        this.treasurerRules = Objects.requireNonNull(treasurerRules);
        this.teamRules = Objects.requireNonNull(teamRules);
    }

    public LoadWarnings loadAll(LocalDate now) throws IOException {
        return store.loadAll(now);
    }

    public Member addMember(
            LocalDate now,
            LocalDate joinDate,
            String name,
            LocalDate birthDate,
            Membership membership) throws IOException {
        Member member = registry.register(now, joinDate, name, birthDate, membership);
        store.saveAll();
        return member;
    }

    public List<Member> getMembers() {
        return registry.getMembers();
    }

    public List<Member> getCompetitiveSwimmers() {
        return registry.getCompetitiveSwimmers();
    }

    public Set<Discipline> getDisciplines(MemberId id) {
        Member member = registry.findMemberById(id);
        if (member == null) {
            return Set.of();
        } else {
            return member.getDisciplines();
        }
    }

    public boolean registerTrainingResult(MemberId id, Discipline discipline,
                                          LocalDate date, Duration time) {
        Member member = registry.findMemberById(id);
        if (member == null) {
            throw new IllegalArgumentException("Medlemmet findes ikke");
        }
        boolean newBest = member.registerTrainingResult(LocalDate.now(), discipline, date, time);
        return newBest;
    }

    public TrainingResult getBestTrainingResult(Member member, Discipline discipline) {
        return member.getBestTrainingResult(discipline);
    }

    /**
     * @return true if all succeeded
     */
    public boolean backUp() {
        return DataBackup.backUpFiles(paths.all().toArray(Path[]::new));
    }

    public int getTotalExpectedIncome() {
        return treasurerRules.calculateTotalExpectedIncome();
    }

    public int getTotalPaidIncome() {
        return treasurerRules.calculateTotalPaidIncome();
    }

    public int getTotalOutstandingIncome() {
        return treasurerRules.calculateTotalOutstandingIncome();
    }

    public double getPaidPercentage() {
        return treasurerRules.calculatePaidPercentage();
    }

    public void markAsPaid(MemberId id) throws IOException {
        var member = registry.findMemberById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));
        member.getMembershipFee().markAsPaid();
        store.saveAll();
    }

    public List<Member> getJuniorTeam() {
        return teamRules.getJuniorTeam(LocalDate.now());
    }

    public List<Member> getSeniorTeam() {
        return teamRules.getSeniorTeam(LocalDate.now());
    }

    /**
     * @throws MemberNotFoundException       member not found
     * @throws MemberNotCompetitiveException member not competitive
     */
    public Activity.Competitive findCompetitiveMember(MemberId memberId)
            throws MemberNotFoundException, MemberNotCompetitiveException {
        var member = registry.findMemberById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        if (member.getMembership() instanceof Membership.Active(Activity.Competitive competitive)) {
            return competitive;
        } else {
            throw new MemberNotCompetitiveException(member);
        }
    }

    /**
     * @throws IOException              file could not be saved
     * @throws IllegalArgumentException member could not be found by ID
     */
    public void registerTournamentResult(MemberId memberId, TournamentResult result) throws IOException {
        var member = registry.findMemberById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
        if (member.getMembership() instanceof Membership.Active(Activity.Competitive competitive)) {
            competitive.registerTournamentResult(result);
            store.saveAll();
        } else {
            throw new MemberNotCompetitiveException(member);
        }
    }

    public static class MemberNotFoundException extends RuntimeException {
        public final MemberId notFoundId;

        public MemberNotFoundException(MemberId notFoundId) {
            int id = notFoundId.value();
            super("No member with ID " + id + " could be found.");
            this.notFoundId = notFoundId;
        }
    }

    public static class MemberNotCompetitiveException extends RuntimeException {
        public final Member notCompetitiveMember;

        public MemberNotCompetitiveException(Member notCompetitiveMember) {
            int id = notCompetitiveMember.getMemberId().value();
            super("Member with ID " + id + " was not competitive.");
            this.notCompetitiveMember = notCompetitiveMember;
        }
    }
}
