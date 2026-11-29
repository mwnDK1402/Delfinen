package dk.ek.stud.group8.delfinen.persistence;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Objects;


public final class TsvWriter {
    private static final String SEPARATOR = "\t";
    private static final String NEWLINE = "\n";

    private TsvWriter() {

    }

    public static void write(String fileName, List<String> header, List<List<String>> rows) throws IOException {
        Objects.requireNonNull(fileName);
        Objects.requireNonNull(header);
        Objects.requireNonNull(rows);

        validateRow(header, "header");
        for (int i = 0; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            validateRow(row, "række" + (i + 1));
            if (row.size() != header.size()) {
                throw new IllegalArgumentException("Række " + (i + 1) + " har " + row.size() + " celler, men header har " + header.size());
            }
        }

        File file = new File(fileName);
        File folder = file.getParentFile();
        if (folder != null) {
            folder.mkdirs();
        }

        try (PrintWriter out = new PrintWriter(file)) {
            out.print(String.join(SEPARATOR, header) + NEWLINE);
            for (List<String> row : rows) {
                out.print(String.join(SEPARATOR, row) + NEWLINE);
            }
        }
    }

    private static void validateRow(List<String> cells, String where) {
        Objects.requireNonNull(cells, where + " er null");
        for (String cell : cells) {
            Objects.requireNonNull(cell, " en celle i " + where + " er null.");
            if (cell.contains("\t") || cell.contains("\n") || cell.contains("\r")) {
                throw new IllegalArgumentException("En celle i " + where + " indeholder tabulator eller linjeskift");
            }
        }
    }
}
