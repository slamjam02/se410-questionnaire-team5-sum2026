package team5.io;

import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class TxtExporter extends Exporter {

  private StringBuilder buffer = new StringBuilder();
  private String outFilename = null;
  private boolean fileCreated = false;

  public TxtExporter(String fileName) {
    createFile(fileName);
  }

  public void createFile(String fileName) {
    try {
      String base = fileName.endsWith(".txt") ? fileName.substring(0, fileName.length() - 4) : fileName;
      outFilename = reserveUniqueFilename(base, ".txt");
      fileCreated = true;
    } catch (Exception e) {
      outFilename = fileName.endsWith(".txt") ? fileName : (fileName + ".txt");
      fileCreated = true;
    }
    buffer.setLength(0);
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

  @Override
  public void closeFile() {
    if (!fileCreated || outFilename == null) {
      throw new RuntimeException("File could not be created.");
    }

    try (FileOutputStream fos = new FileOutputStream(outFilename, false);
         Writer w = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
      w.write(buffer.toString());
      w.flush();
    } catch (IOException e) {
      throw new RuntimeException("Failed to export to file", e);
    }
  }

  @Override
  public void print(String message) {
    buffer.append(message == null ? "" : message);
    buffer.append(System.lineSeparator());
  }

}