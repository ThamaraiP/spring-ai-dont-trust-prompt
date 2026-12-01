package com.example.copilot.llm;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SecretDetectorTest {

  private final SecretDetector detector = new SecretDetector();

  @Test
  void redactsApiKey() {
    String redacted = detector.redact("key " + LlmFixtures.API_KEY + " end");

    assertThat(redacted).doesNotContain(LlmFixtures.API_KEY).contains(SecretDetector.PLACEHOLDER);
  }

  @Test
  void leavesPlainTextAlone() {
    assertThat(detector.containsSecret("p95 latency 2300ms")).isFalse();
  }
}
