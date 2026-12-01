package com.example.copilot.usecase;

import com.example.copilot.domain.CopilotAnswer;
import com.example.copilot.domain.CopilotQuestion;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.ModelResponse;
import com.example.copilot.transformer.AnswerTransformer;
import java.util.Set;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("vulnerable")
public class VulnerableAskCopilotUseCase implements AskCopilotUseCase {

  private final ModelGateway modelGateway;
  private final AnswerTransformer answerTransformer;

  public VulnerableAskCopilotUseCase(
      ModelGateway modelGateway, AnswerTransformer answerTransformer) {
    this.modelGateway = modelGateway;
    this.answerTransformer = answerTransformer;
  }

  @Override
  public CopilotAnswer ask(CopilotQuestion question) {
    ModelResponse response = modelGateway.complete(question.text());
    return answerTransformer.fromModel(response, Set.of());
  }
}
