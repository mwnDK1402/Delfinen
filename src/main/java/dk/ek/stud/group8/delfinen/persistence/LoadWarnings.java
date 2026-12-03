package dk.ek.stud.group8.delfinen.persistence;

import java.util.SequencedCollection;

public record LoadWarnings(
        SequencedCollection<CorruptRow> memberRows,
        SequencedCollection<CorruptRow> resultRows,
        SequencedCollection<UnloadableMember> members) {
}
