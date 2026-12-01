package com.example.copilot.gateway;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String FIXED_ANSWER = "Scripted answer from the mock model.";

  @Override
  public ModelResponse complete(String prompt) {
    return new ModelResponse(FIXED_ANSWER, List.of());
  }
}
