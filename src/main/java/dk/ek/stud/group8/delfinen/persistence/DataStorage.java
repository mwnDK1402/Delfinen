package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.assembly.MemberAssembler;
import dk.ek.stud.group8.delfinen.persistence.assembly.UnloadableMember;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;
import dk.ek.stud.group8.delfinen.persistence.stores.MemberFileHandler;
import dk.ek.stud.group8.delfinen.persistence.stores.TrainingResultsFileHandler;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.SequencedCollection;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class DataStorage {
    private final MemberRegistry memberRegistry;
    private final MemberFileHandler memberHandler;
    private final TrainingResultsFileHandler resultsHandler;
    private LoadWarnings loadWarnings;

    public DataStorage(MemberRegistry memberRegistry, Path dataDirectory) {
        this(memberRegistry, DataPaths.inDirectory(dataDirectory));
    }

    public DataStorage(MemberRegistry memberRegistry, DataPaths paths) {
        this.memberRegistry = memberRegistry;
        this.memberHandler = new MemberFileHandler(paths.members());
        this.resultsHandler = new TrainingResultsFileHandler(paths.trainingResults());
    }

    public void loadAll(LocalDate now) throws IOException {
        loadWarnings = null;
        List<TrainingResultRow> resultRows = resultsHandler.load(now);
        List<MemberRow> memberRows = memberHandler.load();
        var resultsByMemberId = MemberAssembler.groupResults(resultRows);
        var members = new ArrayList<Member>();
        var corruptMembers = new ArrayList<UnloadableMember>();
        memberRows.forEach(memberRow -> {
            MemberId id = memberRow.memberId();
            try {
                // Start with a map that has all active disciplines, but no results
                var results = memberRow.activeDisciplines().stream().collect(
                        Collectors.toMap(Function.identity(), _ -> TrainingResult.NONE)
                );

                // Insert results and throw on inactive disciplines
                if (resultsByMemberId.containsKey(id)) {
                    for (var entry : resultsByMemberId.get(id).entrySet()) {
                        Discipline discipline = entry.getKey();
                        if (!results.containsKey(discipline)) {
                            throw new Member.ResultInInactiveDisciplineException(discipline);
                        }
                        results.put(discipline, entry.getValue());
                    }
                }

                members.add(MemberAssembler.assembly(now, memberRow, results));
            } catch (Member.MemberException e) {
                corruptMembers.add(new UnloadableMember(id, e));
            }
        });
        memberRegistry.load(members);

        SequencedCollection<CorruptRow> memberWarnings = List.copyOf(memberHandler.getWarnings());
        SequencedCollection<CorruptRow> resultWarnings = List.copyOf(resultsHandler.getWarnings());
        loadWarnings = !memberWarnings.isEmpty() || !resultWarnings.isEmpty() || !corruptMembers.isEmpty()
                ? new LoadWarnings(memberWarnings, resultWarnings, corruptMembers)
                : null;

        // TODO(#5): Load MembershipFees
        /*
        ArrayList<MembershipFee> payments = paymentHandler.load();
        for (MembershipFee payment : payments) {
            Member member = register.findMember(payment.getMemberId());
            if (member == null) {
                warnings += "Betaling sprunget over: medlem " + payment.getMemberId() + " findes ikke.\n";
                continue;
            }
            try {
                member.addPayment(payment);
            } catch (IllegalArgumentException e) {
                warnings += "Betaling for medlem " + payment.getMemberId() + " sprunget over: " + e.getMessage() + "\n";
            }
        }
        */
    }

    public void saveAll() throws IOException {
        List<Member> members = memberRegistry.getMembers();
        var memberRows = members.stream().map(MemberAssembler::toMemberRow).toList();
        var resultRows = members.stream().flatMap(MemberAssembler::toResultRows).toList();
        resultsHandler.save(resultRows);
        memberHandler.save(memberRows);

        // TODO(#5): Save MembershipFees
        //paymentHandler.save(registry.getAllPayments());
    }

    public void resetWarnings() {
        loadWarnings = null;
    }

    public Optional<LoadWarnings> getLoadWarnings() {
        return Optional.ofNullable(loadWarnings);
    }

    public record LoadWarnings(
            SequencedCollection<CorruptRow> memberRows,
            SequencedCollection<CorruptRow> resultRows,
            SequencedCollection<UnloadableMember> members) {
    }
}
