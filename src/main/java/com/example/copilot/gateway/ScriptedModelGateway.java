package com.example.copilot.gateway;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String FIXED_ANSWER = "Scripted answer from the mock model.";

  private static final Logger LOG = LoggerFactory.getLogger("model");

  @Override
  public ModelResponse complete(String prompt) {
    LOG.info("model received: {}", prompt.replace("\n", " | "));
    return new ModelResponse(FIXED_ANSWER, List.of());
  }
}
