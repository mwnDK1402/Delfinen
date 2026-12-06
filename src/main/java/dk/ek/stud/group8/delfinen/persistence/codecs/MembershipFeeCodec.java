package dk.ek.stud.group8.delfinen.persistence.codecs;

public final class MembershipFeeCodec {
    public static String encode(MembershipFeeCells cells) {
        return String.join(DsvConfig.COLUMN_DELIMITER,
                DateCodec.encode(cells.startDate()),
                String.valueOf(cells.signedAmount()));
    }

    public static MembershipFeeCells decode(String date, String signedAmount) {
        return new MembershipFeeCells(DateCodec.decode(date), Integer.parseInt(signedAmount));
    }
}
