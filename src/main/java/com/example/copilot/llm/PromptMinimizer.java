package com.example.copilot.llm;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class PromptMinimizer {

  private static final List<String> OFF_TOPIC_WORDS = List.of("lunch", "coffee", "dinner");

  public String minimize(String text) {
    return text.lines().filter(line -> !isOffTopic(line)).collect(Collectors.joining("\n"));
  }

  private boolean isOffTopic(String line) {
    String lower = line.toLowerCase(Locale.ROOT);
    return OFF_TOPIC_WORDS.stream().anyMatch(lower::contains);
  }
}
