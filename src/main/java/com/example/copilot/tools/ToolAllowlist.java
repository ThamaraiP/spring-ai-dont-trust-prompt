package com.example.copilot.tools;

import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ToolAllowlist {

  private static final Set<String> READ_ONLY_TOOLS =
      Set.of("GET_METRICS", "SEARCH_LOGS", "COMPARE_RELEASES");

  public boolean permits(String tool) {
    return READ_ONLY_TOOLS.contains(tool);
  }
}
