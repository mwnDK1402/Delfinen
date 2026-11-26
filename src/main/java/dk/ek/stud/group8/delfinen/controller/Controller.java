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

    public Controller(MemberRegistry memberRegistry, DataStorage storage) {
        this.memberRegistry = Objects.requireNonNull(memberRegistry);
        this.storage = Objects.requireNonNull(storage);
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

    public int getExpectedTotalIncome() {
        int total = 0;

        for(Member member : memberRegistry.getMembers()) {
            total += member.getMembershipFee().getAmount();
        }
        return total;
    }

    public void markAsPaid(MemberId id) {
        Member member = memberRegistry.findMemberById(id);

        if(member == null) {
            throw new IllegalArgumentException("Member not found.");
        }

        member.getMembershipFee().markAsPaid();
    }
}
