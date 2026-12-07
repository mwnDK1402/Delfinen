package dk.ek.stud.group8.delfinen.domain;

public sealed interface Membership {
    record Passive() implements Membership {}
    record Active(Activity activity) implements Membership {
        public Active {
            if (activity == null) {
                throw new NoActivityException();
            }
        }

        public static final class NoActivityException extends Member.MemberException {
            public NoActivityException() {
                super("An active member must have an activity activity");
            }
        }
    }
}
