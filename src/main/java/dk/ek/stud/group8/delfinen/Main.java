package dk.ek.stud.group8.delfinen;

import dk.ek.stud.group8.delfinen.controller.Controller;
import dk.ek.stud.group8.delfinen.domain.MemberRegistry;
import dk.ek.stud.group8.delfinen.domain.TeamRules;
import dk.ek.stud.group8.delfinen.persistence.DataStorage;
import dk.ek.stud.group8.delfinen.persistence.ExampleData;
import dk.ek.stud.group8.delfinen.domain.TreasurerRules;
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
        DataStorage dataStorage = new DataStorage(memberRegistry, DATA_DIR);
        TreasurerRules treasurerRules = new TreasurerRules(memberRegistry);
        TeamRules teamRules = new TeamRules(memberRegistry);
        Controller controller = new Controller(memberRegistry, dataStorage, treasurerRules, teamRules);
        Terminal terminal = new SystemTerminal(System.in, System.out);
        UserInterface ui = new UserInterface(terminal, controller);
        ui.start();
    }
}