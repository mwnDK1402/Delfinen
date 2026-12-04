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
                274\tBUTTERFLY\t2026-09-14\t3598
                274\tCRAWL\t2026-10-05\t3231
                1042\tBACKCRAWL\t2026-11-02\t2834
                2019\tCRAWL\t2026-10-19\t3377
                2019\tBREASTSTROKE\t2026-09-28\t4056
                3188\tBUTTERFLY\t2026-10-12\t2941
                3188\tCRAWL\t2026-11-09\t2578
                3188\tBACKCRAWL\t2026-08-31\t2965
                3188\tBREASTSTROKE\t2026-11-16\t3442
                """;

        public static final String LINE_THREE_INVALID_DISCIPLINE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t2026-09-14\t3598
                274\tCRAUL\t2026-10-05\t3231
                1042\tBACKCRAWL\t2026-11-02\t2834
                2019\tCRAWL\t2026-10-19\t3377
                2019\tBREASTSTROKE\t2026-09-28\t4056
                3188\tBUTTERFLY\t2026-10-12\t2941
                3188\tCRAWL\t2026-11-09\t2578
                3188\tBACKCRAWL\t2026-08-31\t2965
                3188\tBREASTSTROKE\t2026-11-16\t3442
                """;

        public static final String LINE_FOUR_DUPE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t2026-09-14\t3598
                274\tCRAWL\t2026-10-05\t3231
                274\tCRAWL\t2026-10-05\t3231
                1042\tBACKCRAWL\t2026-11-02\t2834
                2019\tCRAWL\t2026-10-19\t3377
                2019\tBREASTSTROKE\t2026-09-28\t4056
                3188\tBUTTERFLY\t2026-10-12\t2941
                3188\tCRAWL\t2026-11-09\t2578
                3188\tBACKCRAWL\t2026-08-31\t2965
                3188\tBREASTSTROKE\t2026-11-16\t3442
                """;

        public static final String LINE_FIVE_AND_SIX_INCOMPLETE_RESULT = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t2026-09-14\t3598
                274\tCRAWL\t2026-10-05\t3231
                1042\tBACKCRAWL\t2026-11-02\t2834
                2019\tCRAWL\t2026-10-19\t
                2019\tBREASTSTROKE\t\t4056
                3188\tBUTTERFLY\t2026-10-12\t2941
                3188\tCRAWL\t2026-11-09\t2578
                3188\tBACKCRAWL\t2026-08-31\t2965
                3188\tBREASTSTROKE\t2026-11-16\t3442
                """;

        public static final String LINE_FOUR_INACTIVE_DISCIPLINE = """
                memberId\tdiscipline\tbestResultDate\tbestResultTime
                274\tBUTTERFLY\t2026-09-14\t3598
                274\tCRAWL\t2026-10-05\t3231
                274\tBREASTSTROKE\t2026-10-05\t3231
                1042\tBACKCRAWL\t2026-11-02\t2834
                2019\tCRAWL\t2026-10-19\t3377
                2019\tBREASTSTROKE\t2026-09-28\t4056
                3188\tBUTTERFLY\t2026-10-12\t2941
                3188\tCRAWL\t2026-11-09\t2578
                3188\tBACKCRAWL\t2026-08-31\t2965
                3188\tBREASTSTROKE\t2026-11-16\t3442
                """;
    }

    public static final class TournamentResults {
        public static final String SAMPLE = """
                memberId	discipline	date	time	tournamentName	placement
                274	CRAWL	2024-03-16	3412	Københavns Forårsstævne	3
                274	CRAWL	2025-11-08	3287	Amager Open	2
                274	BUTTERFLY	2025-11-08	3741	Amager Open	4
                274	BUTTERFLY	2026-05-23	3655	Sjællandsmesterskaberne	5
                1042	BACKCRAWL	2022-10-15	3098	Tårnby Efterårsstævne	6
                1042	BACKCRAWL	2024-03-16	2954	Københavns Forårsstævne	3
                1042	BACKCRAWL	2026-05-23	2871	Sjællandsmesterskaberne	2
                2019	CRAWL	2025-03-15	3560	Københavns Forårsstævne	7
                2019	BREASTSTROKE	2025-11-08	4123	Amager Open	5
                2019	CRAWL	2026-05-23	3402	Sjællandsmesterskaberne	4
                3188	BUTTERFLY	2023-03-18	3105	Københavns Forårsstævne	4
                3188	CRAWL	2023-03-18	2689	Københavns Forårsstævne	2
                3188	BACKCRAWL	2024-10-12	3011	Tårnby Efterårsstævne	3
                3188	BREASTSTROKE	2025-11-08	3498	Amager Open	1
                3188	CRAWL	2025-11-08	2612	Amager Open	1
                3188	BUTTERFLY	2026-05-23	2987	Sjællandsmesterskaberne	2
                """;
    }
}
