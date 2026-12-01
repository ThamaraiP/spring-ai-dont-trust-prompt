package com.example.copilot.transformer;

import com.example.copilot.api.AskResponse;
import com.example.copilot.domain.CopilotAnswer;
import org.springframework.stereotype.Component;

@Component
public class AskResponseTransformer {

  public AskResponse toResponse(CopilotAnswer answer) {
    return new AskResponse(answer.blocked(), answer.text(), answer.reason(), answer.findings());
  }
}
