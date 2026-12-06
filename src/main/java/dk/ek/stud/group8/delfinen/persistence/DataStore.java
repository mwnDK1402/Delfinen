package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.*;
import dk.ek.stud.group8.delfinen.persistence.assembly.CorruptRow;
import dk.ek.stud.group8.delfinen.persistence.assembly.MemberAssembler;
import dk.ek.stud.group8.delfinen.persistence.assembly.UnloadableMember;
import dk.ek.stud.group8.delfinen.persistence.codecs.MemberRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TournamentResultRow;
import dk.ek.stud.group8.delfinen.persistence.codecs.TrainingResultRow;
import dk.ek.stud.group8.delfinen.persistence.stores.FileStore;
import dk.ek.stud.group8.delfinen.persistence.stores.MemberStore;
import dk.ek.stud.group8.delfinen.persistence.stores.TournamentResultStore;
import dk.ek.stud.group8.delfinen.persistence.stores.TrainingResultStore;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class DataStore {
    private final MemberRegistry memberRegistry;
    private final MemberStore memberStore;
    private final TrainingResultStore trainingStore;
    private final TournamentResultStore tournamentStore;

    public DataStore(MemberRegistry memberRegistry, Path dataDirectory) {
        this(memberRegistry, DataPaths.inDirectory(dataDirectory));
    }

    public DataStore(MemberRegistry memberRegistry, DataPaths paths) {
        this.memberRegistry = memberRegistry;
        this.memberStore = new MemberStore(paths.members());
        this.trainingStore = new TrainingResultStore(paths.trainingResults());
        this.tournamentStore = new TournamentResultStore(paths.tournamentResults());
    }

    public LoadWarnings loadAll(LocalDate now) throws IOException {
        var memberLoad = memberStore.load(now);
        var activeDisciplinesByMember = memberLoad.rows().stream()
                .collect(Collectors.toMap(MemberRow::memberId, MemberRow::activeDisciplines));

        var trainingLoad = trainingStore.load(now);
        trainingLoad.rows().removeIf(row -> {
            // Remove if member doesn't exist OR if discipline is not active on member
            var remove = !activeDisciplinesByMember.containsKey(row.memberId())
                    || !activeDisciplinesByMember.get(row.memberId()).contains(row.discipline());
            if (remove) trainingLoad.corrupt().add(new CorruptRow(row.lineNo()));
            return remove;
        });
        var trainingByMemberId = MemberAssembler.groupTrainingResults(trainingLoad.rows());

        var tournamentLoad = tournamentStore.load(now);
        tournamentLoad.rows().removeIf(row -> {
            // Remove if member doesn't exist OR if discipline is not active on member
            var remove = !activeDisciplinesByMember.containsKey(row.memberId())
                    || !activeDisciplinesByMember.get(row.memberId()).contains(row.result().discipline());
            if (remove) tournamentLoad.corrupt().add(new CorruptRow(row.lineNo()));
            return remove;
        });
        var tournamentByMemberId = MemberAssembler.groupTournamentResults(tournamentLoad.rows());

        // Assemble members
        var members = new ArrayList<Member>();
        var corruptMembers = new ArrayList<UnloadableMember>();
        memberLoad.rows().forEach(memberRow -> {
            MemberId id = memberRow.memberId();
            try {
                var trainingResults = trainingByMemberId.getOrDefault(id, new EnumMap<>(Discipline.class));
                var tournamentResults = tournamentByMemberId.getOrDefault(id, new ArrayList<>());
                members.add(MemberAssembler.assembly(now, memberRow, memberRow.activeDisciplines(), trainingResults, tournamentResults));
            } catch (Member.MemberException e) {
                corruptMembers.add(new UnloadableMember(id, e));
            }
        });
        memberRegistry.load(members);

        List<CorruptRow> memberWarnings = List.copyOf(memberLoad.corrupt());
        List<CorruptRow> trainingWarnings = List.copyOf(trainingLoad.corrupt());
        List<CorruptRow> tournamentWarnings = List.copyOf(tournamentLoad.corrupt());

        return new LoadWarnings(memberWarnings, trainingWarnings, tournamentWarnings, corruptMembers);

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
        var memberRows = IntStream.range(0, members.size()).mapToObj(i -> {
            int lineNo = i + 2; // Header is lineNo = 1, so first row is 2
            return MemberAssembler.toMemberRow(lineNo, members.get(i));
        }).toList();
        var trainingRows = members.stream().flatMap(MemberAssembler::toTrainingRows).toList();
        var tournamentRows = members.stream().flatMap(MemberAssembler::toTournamentRows).toList();
        tournamentStore.save(tournamentRows);
        trainingStore.save(trainingRows);
        memberStore.save(memberRows);

        // TODO(#5): Save MembershipFees
        //paymentHandler.save(registry.getAllPayments());
    }

    public record LoadWarnings(
            List<CorruptRow> memberRows,
            List<CorruptRow> trainingRows,
            List<CorruptRow> tournamentRows,
            List<UnloadableMember> members) {
        public boolean isEmpty() {
            return memberRows.isEmpty() && trainingRows.isEmpty() && tournamentRows.isEmpty() && members.isEmpty();
        }
    }
}
