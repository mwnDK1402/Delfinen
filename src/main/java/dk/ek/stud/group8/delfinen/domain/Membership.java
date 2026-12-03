package dk.ek.stud.group8.delfinen.domain;

public sealed interface Membership {
    record Passive() implements Membership {}
    record Active(Activity activity) implements Membership {}
}
