package com.example.copilot.mcp;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("vulnerable")
public class ConcatenatingFileReader implements SandboxFileReader {

  private final String root;

  public ConcatenatingFileReader(@Value("${copilot.mcp.sandbox-root}") String root) {
    this.root = root;
  }

  @Override
  public FileReadResult read(String requestedPath) {
    try {
      return FileReadResult.success(Files.readString(Path.of(root + "/" + requestedPath)));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
