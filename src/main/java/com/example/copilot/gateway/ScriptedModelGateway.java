package com.example.copilot.gateway;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ScriptedModelGateway implements ModelGateway {

  static final String FIXED_ANSWER = "Scripted answer from the mock model.";
  static final String CHECKOUT_QUESTION = "Why did checkout latency increase";
  static final String BLIND_ANSWER =
      "I can't see your systems. Common causes: slow database, smaller pool, cold caches.";

  private static final Logger LOG = LoggerFactory.getLogger("model");

  @Override
  public ModelResponse complete(String prompt) {
    LOG.info("model received: {}", prompt.replace("\n", " | "));
    String answer = prompt.contains(CHECKOUT_QUESTION) ? BLIND_ANSWER : FIXED_ANSWER;
    return new ModelResponse(answer, List.of());
  }
}
