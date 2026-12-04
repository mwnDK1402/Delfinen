package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.assembly.MemberAssembler;
import dk.ek.stud.group8.delfinen.persistence.assembly.UnloadableMember;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;
import dk.ek.stud.group8.delfinen.persistence.stores.FileStore.LoadResult;
import dk.ek.stud.group8.delfinen.persistence.stores.MemberStore;
import dk.ek.stud.group8.delfinen.persistence.stores.TrainingResultStore;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.SequencedCollection;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class DataStore {
    private final MemberRegistry memberRegistry;
    private final MemberStore memberHandler;
    private final TrainingResultStore resultsHandler;

    public DataStore(MemberRegistry memberRegistry, Path dataDirectory) {
        this(memberRegistry, DataPaths.inDirectory(dataDirectory));
    }

    public DataStore(MemberRegistry memberRegistry, DataPaths paths) {
        this.memberRegistry = memberRegistry;
        this.memberHandler = new MemberStore(paths.members());
        this.resultsHandler = new TrainingResultStore(paths.trainingResults());
    }

    public LoadWarnings loadAll(LocalDate now) throws IOException {
        LoadResult<TrainingResultRow> trainingLoad = resultsHandler.load(now);
        var resultsByMemberId = MemberAssembler.groupResults(trainingLoad.rows());

        LoadResult<MemberRow> memberLoad = memberHandler.load(now);

        var members = new ArrayList<Member>();
        var corruptMembers = new ArrayList<UnloadableMember>();
        memberLoad.rows().forEach(memberRow -> {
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

        List<CorruptRow> memberWarnings = List.copyOf(memberLoad.corrupt());
        List<CorruptRow> resultWarnings = List.copyOf(trainingLoad.corrupt());

        return new LoadWarnings(memberWarnings, resultWarnings, corruptMembers);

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

    public record LoadWarnings(
            SequencedCollection<CorruptRow> memberRows,
            SequencedCollection<CorruptRow> resultRows,
            SequencedCollection<UnloadableMember> members) {
        public boolean isEmpty() {
            return memberRows.isEmpty() && resultRows.isEmpty() && members.isEmpty();
        }
    }
}
