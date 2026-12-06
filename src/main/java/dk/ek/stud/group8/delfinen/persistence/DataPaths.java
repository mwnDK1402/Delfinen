package dk.ek.stud.group8.delfinen.persistence;

import java.nio.file.Path;
import java.util.List;

public record DataPaths(Path members, Path trainingResults, Path tournamentResults) {
    public static DataPaths inDirectory(Path dataDirectory) {
        return new DataPaths(
                dataDirectory.resolve("medlemmer.tsv"),
                dataDirectory.resolve("resultater.tsv"),
                dataDirectory.resolve("stævneresultater.tsv")
        );
    }

    public List<Path> all() {
        return List.of(members, trainingResults, tournamentResults);
    }
}
