package com.example.copilot.processor;

import com.example.copilot.api.RagAnswerView;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.KnowledgeTransformer;
import com.example.copilot.usecase.RagAskUseCase;
import org.springframework.stereotype.Component;

@Component
public class RagProcessor {

  private final PrincipalResolver principalResolver;
  private final RagAskUseCase useCase;
  private final KnowledgeTransformer transformer;

  public RagProcessor(
      PrincipalResolver principalResolver,
      RagAskUseCase useCase,
      KnowledgeTransformer transformer) {
    this.principalResolver = principalResolver;
    this.useCase = useCase;
    this.transformer = transformer;
  }

  public RagAnswerView ask(String question) {
    return transformer.toView(useCase.ask(principalResolver.current(), question));
  }
}
