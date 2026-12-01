package com.example.copilot.llm;

import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class SecretDetector {

  static final String PLACEHOLDER = "[REDACTED-SECRET]";

  private static final List<Pattern> PATTERNS =
      List.of(
          Pattern.compile("sk-[A-Za-z0-9_-]{8,}"),
          Pattern.compile("AKIA[0-9A-Z]{16}"),
          Pattern.compile("gh[pousr]_[A-Za-z0-9]{20,}"),
          Pattern.compile("(?i)bearer\\s+[A-Za-z0-9._~+/=-]{16,}"));

  public boolean containsSecret(String text) {
    return PATTERNS.stream().anyMatch(pattern -> pattern.matcher(text).find());
  }

  public String redact(String text) {
    String result = text;
    for (Pattern pattern : PATTERNS) {
      result = pattern.matcher(result).replaceAll(PLACEHOLDER);
    }
    return result;
  }
}
