package dk.ek.stud.group8.delfinen.persistence;

import dk.ek.stud.group8.delfinen.domain.Member;
import dk.ek.stud.group8.delfinen.domain.MemberId;
import dk.ek.stud.group8.delfinen.domain.MemberRegistry;
import dk.ek.stud.group8.delfinen.domain.TrainingResult;

import java.io.IOException;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
    private final PaymentFileHandler paymentHandler;
    private final TrainingResultsFileHandler resultsHandler;
    private final Path dataDirectory;
    private final Path memberFilePath;
    private final Path paymentFilePath;
    private final Path resultFilePath;
    private LoadWarnings loadWarnings;

    public DataStorage(MemberRegistry memberRegistry, Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        memberFilePath = dataDirectory.resolve("medlemmer.tsv");
        paymentFilePath = dataDirectory.resolve("betalinger.tsv");
        resultFilePath = dataDirectory.resolve("resultater.tsv");

        this.memberRegistry = memberRegistry;
        this.memberHandler = new MemberFileHandler(memberFilePath);
        this.paymentHandler = new PaymentFileHandler(paymentFilePath);
        this.resultsHandler = new TrainingResultsFileHandler(resultFilePath);
    }

    public void loadAll(LocalDate now) throws IOException {
        loadWarnings = null;
        Files.createDirectories(dataDirectory);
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

                // Insert results and override the NONE values
                if (resultsByMemberId.containsKey(id)) {
                    // NOTE: This allows the results file to add disciplines that don't show up in the members file
                    results.putAll(resultsByMemberId.get(id));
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

        // TODO: Load training resultRows
        /*
        ArrayList<Result> resultRows = resultHandler.load();
        for (Result result : resultRows) {
            Member member = register.findMember(result.getMemberId());
            if (member == null) {
                warnings += "Resultat sprunget over: medlem " + result.getMemberId() + " findes ikke\n";
                continue;
            }
            try {
                member.addResult(result);
            } catch (IllegalArgumentException e) {
                warnings += "Resultatet for medlem " + result.getMemberId() + " sprunget over: " + e.getMessage() + "\n";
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

    /**
     * @return true if all succeeded
     */
    public boolean backUp() {
        return DataBackup.backUpFiles(memberFilePath, resultFilePath);
    }

    public void resetWarnings() {
        loadWarnings = null;
    }

    public Optional<LoadWarnings> getLoadWarnings() {
        return Optional.ofNullable(loadWarnings);
    }
}
