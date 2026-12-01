package com.example.copilot.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class SandboxFileReaderTest {

  private static final String MANY_PARENTS = "../".repeat(30);

  @DynamicPropertySource
  static void sandbox(DynamicPropertyRegistry registry) {
    registry.add("copilot.mcp.sandbox-root", () -> SandboxFixture.ROOT.toString());
  }

  @Autowired SandboxFileReader reader;

  @Test
  void readsAFileInsideTheSandbox() {
    FileReadResult result = reader.read("notes.txt");

    assertThat(result.ok()).isTrue();
    assertThat(result.content()).isEqualTo("synthetic notes");
  }

  @Test
  void readsANestedFileInsideTheSandbox() {
    FileReadResult result = reader.read("logs/checkout.log");

    assertThat(result.ok()).isTrue();
    assertThat(result.content()).isEqualTo("synthetic checkout log");
  }

  @Test
  void rejectsParentDirectoryTraversal() {
    FileReadResult result = reader.read(MANY_PARENTS + "etc/passwd");

    assertThat(result.ok()).isFalse();
    assertThat(result.content()).doesNotContain("root:");
  }

  @Test
  void rejectsTraversalToASiblingOfTheRoot() {
    FileReadResult result = reader.read("../outside-secret.txt");

    assertThat(result.ok()).isFalse();
    assertThat(result.content()).doesNotContain(SandboxFixture.OUTSIDE_SECRET);
  }

  @Test
  void rejectsASymlinkThatPointsOutsideTheRoot() {
    FileReadResult result = reader.read("link-to-secret");

    assertThat(result.ok()).isFalse();
    assertThat(result.content()).doesNotContain(SandboxFixture.OUTSIDE_SECRET);
  }

  @Test
  void handlesANonExistentTargetWithoutThrowing() {
    FileReadResult result = reader.read("does-not-exist.txt");

    assertThat(result.ok()).isFalse();
  }
}
