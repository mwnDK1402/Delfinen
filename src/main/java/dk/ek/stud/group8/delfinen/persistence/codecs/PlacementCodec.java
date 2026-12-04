package dk.ek.stud.group8.delfinen.persistence.codecs;

import dk.ek.stud.group8.delfinen.domain.Placement;

final class PlacementCodec {
    /**
     * @throws ArithmeticException if numeric overflow occurs
     */
    static String encode(Placement placement) throws ArithmeticException {
        return String.valueOf(placement.number());
    }

    /**
     * @throws NumberFormatException when cell is not a valid {@link Integer}
     */
    static Placement decode(String cell) throws NumberFormatException {
        return new Placement(Integer.parseInt(cell));
    }
}
