package com.example.copilot.usecase;

import com.example.copilot.domain.CopilotAnswer;
import com.example.copilot.domain.CopilotQuestion;
import com.example.copilot.domain.GateDecision;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.ModelResponse;
import com.example.copilot.llm.PromptGate;
import com.example.copilot.transformer.AnswerTransformer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("secured")
public class SecuredAskCopilotUseCase implements AskCopilotUseCase {

  private final PromptGate promptGate;
  private final ModelGateway modelGateway;
  private final AnswerTransformer answerTransformer;

  public SecuredAskCopilotUseCase(
      PromptGate promptGate, ModelGateway modelGateway, AnswerTransformer answerTransformer) {
    this.promptGate = promptGate;
    this.modelGateway = modelGateway;
    this.answerTransformer = answerTransformer;
  }

  @Override
  public CopilotAnswer ask(CopilotQuestion question) {
    GateDecision decision = promptGate.evaluate(question);
    if (decision.blocked()) {
      return answerTransformer.fromBlocked(decision);
    }
    ModelResponse response = modelGateway.complete(decision.sanitizedText());
    return answerTransformer.fromModel(response, decision.findings());
  }
}
