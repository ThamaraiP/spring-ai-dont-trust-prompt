package com.example.copilot.mcp;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class SandboxFixture {

  static final String OUTSIDE_SECRET = "TOP-SECRET-OUTSIDE";
  static final Path BASE = create();
  static final Path ROOT = BASE.resolve("sandbox");

  private SandboxFixture() {}

  private static Path create() {
    try {
      Path base = Files.createTempDirectory("mcp-sandbox").toRealPath();
      Files.createDirectories(base.resolve("sandbox"));
      Files.writeString(base.resolve("sandbox/notes.txt"), "synthetic notes");
      Files.createDirectories(base.resolve("sandbox/logs"));
      Files.writeString(base.resolve("sandbox/logs/checkout.log"), "synthetic checkout log");
      Files.writeString(base.resolve("outside-secret.txt"), OUTSIDE_SECRET);
      Files.createSymbolicLink(
          base.resolve("sandbox/link-to-secret"), base.resolve("outside-secret.txt"));
      return base;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
