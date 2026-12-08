package team5.io;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class CSVExporter {

    private StringBuilder buffer = new StringBuilder();
    private StringBuilder currentRow = new StringBuilder();
    private String outFilename = null;
    private boolean fileCreated = false;

    private String escapeCsv(String field) {
        if (field == null) return "";
        boolean needQuotes = field.contains(",") || field.contains("\n") || field.contains("\r") || field.contains("\"");
        String escaped = field.replace("\"", "\"\"");
        return needQuotes ? ("\"" + escaped + "\"") : escaped;
    }

    // append adds a new element in the current row
    public void append(String string) {
        if (currentRow.length() > 0) {
            currentRow.append(',');
        }
        currentRow.append(escapeCsv(string));
    }

    // newLine finishes the current row and starts a new one
    public void newLine() {
        buffer.append(currentRow);
        buffer.append(System.lineSeparator());
        currentRow.setLength(0);
    }

    public void createFile(String fileName) {
        try {
            String base = fileName.endsWith(".csv") ? fileName.substring(0, fileName.length() - 4) : fileName;
            outFilename = reserveUniqueFilename(base, ".csv");
            fileCreated = true;
        } catch (Exception e) {
            // fallback to simple name
            outFilename = fileName.endsWith(".csv") ? fileName : (fileName + ".csv");
            fileCreated = true;
        }
        buffer.setLength(0);
        currentRow.setLength(0);
    }

    private String reserveUniqueFilename(String base, String extension) {
        Path p = Paths.get(base + extension);
        if (!Files.exists(p)) return p.toString();
        for (int i = 1; i < 10000; i++) {
            Path candidate = Paths.get(base + "-" + i + extension);
            if (!Files.exists(candidate)) return candidate.toString();
        }
        return base + "-" + System.currentTimeMillis() + extension;
    }

    // closeFile writes all accumulated CSV data to the reserved file (overwriting any placeholder)
    public String closeFile() throws Exception {
        if (!fileCreated || outFilename == null) {
          throw new Exception("File could not be created.");
        }

        // flush any remaining row
        if (currentRow.length() > 0) {
            buffer.append(currentRow);
            buffer.append(System.lineSeparator());
            currentRow.setLength(0);
        }

        FileOutputStream fos = new FileOutputStream(outFilename, false);
        Writer w = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
        w.write(buffer.toString());
        w.flush();
        w.close();
        return outFilename;
    }

}
