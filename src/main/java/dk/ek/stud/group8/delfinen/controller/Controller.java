package dk.ek.stud.group8.delfinen.controller;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.DataBackup;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStorage;
import dk.ek.stud.group8.delfinen.persistence.DataStorage.LoadWarnings;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class Controller {
    private final MemberRegistry memberRegistry;
    private final DataPaths paths;
    private final DataStorage storage;
    private final TreasurerRules treasurerRules;

    public Controller(MemberRegistry memberRegistry, DataPaths paths, DataStorage storage, TreasurerRules treasurerRules) {
        this.memberRegistry = Objects.requireNonNull(memberRegistry);
        this.paths = Objects.requireNonNull(paths);
        this.storage = Objects.requireNonNull(storage);
        this.treasurerRules = Objects.requireNonNull(treasurerRules);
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
            Membership membership) {
        return memberRegistry.register(now, joinDate, name, birthDate, membership);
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
        return DataBackup.backUpFiles(paths.members(), paths.trainingResults());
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

        if (member == null) {
            throw new IllegalArgumentException("Member not found.");
        }

        member.getMembershipFee().markAsPaid();
    }
}
