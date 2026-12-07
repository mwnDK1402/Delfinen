package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.DataStorage;
import dk.ek.stud.group8.delfinen.persistence.LoadWarnings;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Controller {
    private final MemberRegistry memberRegistry;
    private final DataStorage storage;
    private final TreasurerRules treasurerRules;
    private final TeamRules teamRules;

    public Controller(MemberRegistry memberRegistry, DataStorage storage, TreasurerRules treasurerRules, TeamRules teamRules) {
        this.memberRegistry = Objects.requireNonNull(memberRegistry);
        this.storage = Objects.requireNonNull(storage);
        this.treasurerRules = Objects.requireNonNull(treasurerRules);
        this.teamRules = Objects.requireNonNull(teamRules);
    }

    public void loadAll(LocalDate now) throws IOException {
        storage.loadAll(now);
    }

    public void saveAll() throws IOException {
        storage.saveAll();
    }

    public Member addMember(
            LocalDate now,
            LocalDate joinDate,
            String name,
            LocalDate birthDate,
            MembershipType membershipType) {
        return memberRegistry.register(now, joinDate, name, birthDate, membershipType);
    }

    public List<Member> getMembers() {
        return memberRegistry.getMembers();
    }

    public Optional<LoadWarnings> getStorageWarnings() {
        return storage.getLoadWarnings();
    }

    /**
     * @return true if all succeeded
     */
    public boolean backUp() {
        return storage.backUp();
    }

    public void resetStorageWarnings() {
        storage.resetWarnings();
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

    public void markAsPaid(MemberId id) {
        Member member = memberRegistry.findMemberById(id);

        if(member == null) {
            throw new IllegalArgumentException("Member not found.");
        }

        member.getMembershipFee().markAsPaid();
    }

    public List<Member> getJuniorTeam() {
        return teamRules.getJuniorTeam();
    }

    public List<Member> getSeniorTeam() {
        return teamRules.getSeniorTeam();
    }
}
