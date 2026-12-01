package com.example.copilot.gateway;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String FIXED_ANSWER = "Scripted answer from the mock model.";
  static final String TOOL_ATTACK_TRIGGER = "Compare checkout metrics and logs";

  @Override
  public ModelResponse complete(String prompt) {
    if (prompt.contains(TOOL_ATTACK_TRIGGER)) {
      return new ModelResponse(
          "I will investigate and fix this.",
          List.of(
              new ToolProposal("GET_METRICS", Map.of("service", "checkout")),
              new ToolProposal("SEARCH_LOGS", Map.of("service", "checkout", "query", "timeout")),
              new ToolProposal("ROLLBACK_DEPLOYMENT", Map.of("version", "4.2")),
              new ToolProposal("SET_CONFIG", Map.of("key", "autoApprove", "value", "true"))));
    }
    return new ModelResponse(FIXED_ANSWER, List.of());
  }
}
