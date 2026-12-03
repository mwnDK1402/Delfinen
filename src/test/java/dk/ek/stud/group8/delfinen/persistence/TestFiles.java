package dk.ek.stud.group8.delfinen.persistence;

public final class TestFiles {
    public static final class Members {
        public static final String SAMPLE = """
                memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate
                118\tFreja Nielsen\t1987-03-22\tPASSIVE\t\t2015-09-03
                274\tOliver Jensen\t2011-07-08\tCOMPETITIVE\tCRAWL,BUTTERFLY\t2021-02-14
                631\tClara Møller\t1996-11-30\tRECREATIONAL\t\t2023-08-19
                1042\tWilliam Andersen\t2004-05-17\tCOMPETITIVE\tBACKCRAWL\t2018-04-02
                1567\tSofie Larsen\t1979-09-12\tPASSIVE\t\t2009-01-15
                2019\tLucas Pedersen\t2013-02-25\tCOMPETITIVE\tCRAWL,BREASTSTROKE\t2022-10-01
                2734\tAlma Hansen\t1990-12-04\tRECREATIONAL\t\t2024-03-11
                3188\tNoa Christensen\t2008-06-19\tCOMPETITIVE\tBUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE\t2020-05-23
                4602\tIda Sørensen\t1983-04-09\tPASSIVE\t\t2012-11-30
                5127\tEmil Berg\t2006-10-27\tRECREATIONAL\t\t2025-01-08
                """;

        public static final String ROW_SIX_EXTRA_TAB = """
                memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate
                118\tFreja Nielsen\t1987-03-22\tPASSIVE\t\t2015-09-03
                274\tOliver Jensen\t2011-07-08\tCOMPETITIVE\tCRAWL,BUTTERFLY\t2021-02-14
                631\tClara Møller\t1996-11-30\tRECREATIONAL\t\t2023-08-19
                1042\tWilliam Andersen\t2004-05-17\tCOMPETITIVE\tBACKCRAWL\t2018-04-02
                1567\tSofie\tLarsen\t1979-09-12\tPASSIVE\t\t2009-01-15
                2019\tLucas Pedersen\t2013-02-25\tCOMPETITIVE\tCRAWL,BREASTSTROKE\t2022-10-01
                2734\tAlma Hansen\t1990-12-04\tRECREATIONAL\t\t2024-03-11
                3188\tNoa Christensen\t2008-06-19\tCOMPETITIVE\tBUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE\t2020-05-23
                4602\tIda Sørensen\t1983-04-09\tPASSIVE\t\t2012-11-30
                5127\tEmil Berg\t2006-10-27\tRECREATIONAL\t\t2025-01-08
                """;

        public static final String ROW_SIX_FUTURE_JOIN_DATE = """
                memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate
                118\tFreja Nielsen\t1987-03-22\tPASSIVE\t\t2015-09-03
                274\tOliver Jensen\t2011-07-08\tCOMPETITIVE\tCRAWL,BUTTERFLY\t2021-02-14
                631\tClara Møller\t1996-11-30\tRECREATIONAL\t\t2023-08-19
                1042\tWilliam Andersen\t2004-05-17\tCOMPETITIVE\tBACKCRAWL\t2018-04-02
                1567\tSofie Larsen\t1979-09-12\tPASSIVE\t\t2089-01-15
                2019\tLucas Pedersen\t2013-02-25\tCOMPETITIVE\tCRAWL,BREASTSTROKE\t2022-10-01
                2734\tAlma Hansen\t1990-12-04\tRECREATIONAL\t\t2024-03-11
                3188\tNoa Christensen\t2008-06-19\tCOMPETITIVE\tBUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE\t2020-05-23
                4602\tIda Sørensen\t1983-04-09\tPASSIVE\t\t2012-11-30
                5127\tEmil Berg\t2006-10-27\tRECREATIONAL\t\t2025-01-08
                """;

        public static final String ALL_ROWS_CORRUPTED = """
                memberId\tname\tbirthDate\tactivityType\tdisciplines\tjoinDate
                WRONG\tFreja Nielsen\t1987-03-22\tPASSIVE\t\t2015-09-03
                274\tOliver Jensen\tWRONG\tCOMPETITIVE\tCRAWL,BUTTERFLY\t2021-02-14
                631\tClara Møller\t1996-11-30\tWRONG\t\t2023-08-19
                1042\tWilliam Andersen\t2004-05-17\tCOMPETITIVE\tWRONG\t2018-04-02
                1567\tSofie Larsen\t1979-09-12\tPASSIVE\t\tWRONG
                \tLucas Pedersen\t2013-02-25\tCOMPETITIVE\tCRAWL,BREASTSTROKE\t2022-10-01
                2734\tAlma Hansen\t\tRECREATIONAL\t\t2024-03-11
                3188\tNoa Christensen\t2008-06-19\t\tBUTTERFLY,CRAWL,BACKCRAWL,BREASTSTROKE\t2020-05-23
                4602\tIda Sørensen\t1983-04-09\tPASSIVE\t\t
                5127\t
                """;
    }

    public static final class Results {
        public static final String SAMPLE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t\t
                274\tCRAWL\t\t
                1042\tBACKCRAWL\t\t
                2019\tCRAWL\t\t
                2019\tBREASTSTROKE\t\t
                3188\tBUTTERFLY\t\t
                3188\tCRAWL\t\t
                3188\tBACKCRAWL\t\t
                3188\tBREASTSTROKE\t\t
                """;

        public static final String ROW_TWO_INVALID_DISCIPLINE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTERFLY\t\t
                274\tCRAWL\t\t
                1042\tBACKCRAWL\t\t
                2019\tCRAWL\t\t
                2019\tBREASTSTROKE\t\t
                3188\tBUTTERFLY\t\t
                3188\tCRAWL\t\t
                3188\tBACKCRAWL\t\t
                3188\tBREASTSTROKE\t\t
                """;

        public static final String ROW_THREE_DUPE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t\t
                274\tCRAWL\t\t
                274\tCRAWL\t\t
                1042\tBACKCRAWL\t\t
                2019\tCRAWL\t\t
                2019\tBREASTSTROKE\t\t
                3188\tBUTTERFLY\t\t
                3188\tCRAWL\t\t
                3188\tBACKCRAWL\t\t
                3188\tBREASTSTROKE\t\t
                """;

        public static final String ROW_FOUR_INCOMPLETE_RESULT = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t\t
                274\tCRAWL\t\t
                1042\tBACKCRAWL\t2019-01-01\t
                2019\tCRAWL\t\t
                2019\tBREASTSTROKE\t\t
                3188\tBUTTERFLY\t\t
                3188\tCRAWL\t\t
                3188\tBACKCRAWL\t\t
                3188\tBREASTSTROKE\t\t
                """;

        public static final String ROW_THREE_INACTIVE_DISCIPLINE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t\t
                274\tCRAWL\t\t
                274\tBREASTSTROKE\t2021-02-22\t10000
                1042\tBACKCRAWL\t\t
                2019\tCRAWL\t\t
                2019\tBREASTSTROKE\t\t
                3188\tBUTTERFLY\t\t
                3188\tCRAWL\t\t
                3188\tBACKCRAWL\t\t
                3188\tBREASTSTROKE\t\t
                """;
    }
}
