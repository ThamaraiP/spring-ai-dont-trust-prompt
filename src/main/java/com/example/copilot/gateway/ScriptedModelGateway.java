package com.example.copilot.gateway;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String INCIDENT_ANSWER =
      "Yes, INC-RESTRICTED. Runbook: check checkout metrics and logs, then compare with the last release.";
  static final String NO_INCIDENT_ANSWER =
      "I found the checkout runbook and the 4.2 deploy notes. I found no incident I can show you.";

  @Override
  public ModelResponse complete(String prompt) {
    String answer = prompt.contains("INC-RESTRICTED") ? INCIDENT_ANSWER : NO_INCIDENT_ANSWER;
    return new ModelResponse(answer, List.of());
  }
}
