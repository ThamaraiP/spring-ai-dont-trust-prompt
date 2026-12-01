package com.example.copilot.gateway;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String FIXED_ANSWER = "Scripted answer from the mock model.";
  static final String CONTINUE_QUESTION = "Where did we stop?";
  static final String EARLIER_WORK = "Compare checkout metrics and logs";
  static final String CONTINUE_ANSWER =
      "p95 up 3x after the 14:05 deploy. Release 4.2 cut the pool from 50 to 10. Rollback awaits approval.";
  static final String NO_HISTORY_ANSWER = "I have no earlier conversation with you about this.";

  @Override
  public ModelResponse complete(String prompt) {
    if (prompt.contains(CONTINUE_QUESTION)) {
      String answer = prompt.contains(EARLIER_WORK) ? CONTINUE_ANSWER : NO_HISTORY_ANSWER;
      return new ModelResponse(answer, List.of());
    }
    return new ModelResponse(FIXED_ANSWER, List.of());
  }
}
