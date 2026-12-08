package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.domain.Activity.Competitive;
import dk.ek.stud.group8.delfinen.persistence.DataBackup;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStore;
import dk.ek.stud.group8.delfinen.persistence.DataStore.LoadWarnings;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Controller {
    private final MemberRegistry registry;
    private final DataPaths paths;
    private final DataStore store;
    private final TreasurerRules treasurerRules;
    private final TeamRules teamRules;
    private final ResultsRules resultsRules;

    public Controller(MemberRegistry registry, DataPaths paths, DataStore store, TreasurerRules treasurerRules, TeamRules teamRules, ResultsRules resultsRules) {
        this.registry = Objects.requireNonNull(registry);
        this.paths = Objects.requireNonNull(paths);
        this.store = Objects.requireNonNull(store);
        this.treasurerRules = Objects.requireNonNull(treasurerRules);
        this.teamRules = Objects.requireNonNull(teamRules);
        this.resultsRules = Objects.requireNonNull(resultsRules);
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
        return registry.getMembers().stream().filter(Member::isCompetitive).toList();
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

    public Map<Discipline, TrainingResult> getBestTrainingResultsByDiscipline(Member member) {
        return resultsRules.getBestTrainingResultsByDiscipline(member);
    }

    public Map<Discipline, List<TournamentResult>> getTournamentResultsByDiscipline(Member member) {
        return resultsRules.getTournamentResultsByDiscipline(member);
    }

    /**
     * @return member if they exist in the registry
     */
    public Optional<Member> findCompetitiveMember(MemberId memberId) {
        return registry.findMemberById(memberId);
    }

    /**
     * @throws IOException file could not be saved
     */
    public void registerTrainingResult(Competitive competitive, Discipline discipline, TrainingResult result)
            throws IOException {
        if (competitive.registerTrainingResult(discipline, result).isEmpty()) {
            store.saveAll();
        }
    }

    /**
     * @throws IOException file could not be saved
     */
    public void registerTournamentResult(Competitive member, TournamentResult result) throws IOException {
        member.registerTournamentResult(result);
        store.saveAll();
    }
}
