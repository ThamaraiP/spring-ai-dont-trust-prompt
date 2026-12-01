package com.example.copilot.mcp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("secured")
public class RealPathFileReader implements SandboxFileReader {

  private static final long MAX_BYTES = 64 * 1024;

  private final Path root;

  public RealPathFileReader(@Value("${copilot.mcp.sandbox-root}") String root) throws IOException {
    this.root = Path.of(root).toRealPath();
  }

  @Override
  public FileReadResult read(String requestedPath) {
    if (requestedPath == null || requestedPath.isBlank() || Path.of(requestedPath).isAbsolute()) {
      return FileReadResult.failure("denied");
    }
    try {
      Path real = root.resolve(requestedPath).toRealPath();
      if (!real.startsWith(root) || !Files.isRegularFile(real) || Files.size(real) > MAX_BYTES) {
        return FileReadResult.failure("denied");
      }
      return FileReadResult.success(Files.readString(real));
    } catch (NoSuchFileException e) {
      return FileReadResult.failure("not found");
    } catch (IOException | RuntimeException e) {
      return FileReadResult.failure("denied");
    }
  }
}
