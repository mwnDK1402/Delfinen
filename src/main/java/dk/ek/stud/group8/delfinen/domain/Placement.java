package dk.ek.stud.group8.delfinen.domain;

public record Placement(int number) {
    public Placement {
        if (number <= 0) {
            throw new InvalidPlacementException(number);
        }
    }

    public static class InvalidPlacementException extends RuntimeException {
        public final int invalidNumber;

        public InvalidPlacementException(int invalidNumber) {
            super(invalidNumber + " is not a valid placement");
            this.invalidNumber = invalidNumber;
        }
    }
}
