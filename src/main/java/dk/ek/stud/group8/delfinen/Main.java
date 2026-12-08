package dk.ek.stud.group8.delfinen;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.domain.MemberRegistry;
import dk.ek.stud.group8.delfinen.domain.ResultsRules;
import dk.ek.stud.group8.delfinen.domain.TreasurerRules;
import dk.ek.stud.group8.delfinen.domain.TeamRules;
import dk.ek.stud.group8.delfinen.persistence.DataPaths;
import dk.ek.stud.group8.delfinen.persistence.DataStore;
import dk.ek.stud.group8.delfinen.persistence.ExampleData;
import dk.ek.stud.group8.delfinen.ui.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Random;

public class Main {
    public static final Path DATA_DIR = Path.of("data");

    static void main() throws InterruptedException {
        try {
            new ExampleData(DATA_DIR).seedIfFirstRun();
        } catch (IOException e) {
            // Should we log this somewhere?
        }
        MemberRegistry memberRegistry = new MemberRegistry(new Random());
        DataPaths paths = DataPaths.inDirectory(DATA_DIR);
        DataStore dataStore = new DataStore(memberRegistry, paths);
        TreasurerRules treasurerRules = new TreasurerRules(memberRegistry);
        TeamRules teamRules = new TeamRules(memberRegistry);
        ResultsRules resultsRules = new ResultsRules();
        Controller controller = new Controller(memberRegistry, paths, dataStore, treasurerRules, teamRules, resultsRules);
        Terminal terminal = new SystemTerminal(System.in, System.out);
        UserInterface ui = new UserInterface(terminal, controller);
        ui.start();
    }
}