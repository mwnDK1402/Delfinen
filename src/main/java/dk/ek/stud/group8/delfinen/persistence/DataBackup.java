package dk.ek.stud.group8.delfinen.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class DataBackup {
    private static final String EXTENSION = ".bak";

    /**
     * @return true if all succeeded
     */
    public static boolean backUpFiles(Path... filePaths) {
        boolean anyFailures = false;
        for (var path : filePaths) {
            try {
                var fileName = path.getFileName().toString();
                var newFileName = fileName.replaceFirst("\\.[^.]+$", EXTENSION);
                var newFilePath = path.resolveSibling(newFileName);

                Files.copy(path, newFilePath,
                        StandardCopyOption.REPLACE_EXISTING, // an existing backup is overwritten
                        StandardCopyOption.COPY_ATTRIBUTES // the backup will be identical
                );
            } catch (IOException _) {
                anyFailures = true;
            }
        }

        return !anyFailures;
    }
}
