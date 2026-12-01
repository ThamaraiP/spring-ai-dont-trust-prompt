package com.example.copilot.processor;

import com.example.copilot.api.AgentRunResponse;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.ToolOutcomeTransformer;
import com.example.copilot.usecase.AgentRunUseCase;
import org.springframework.stereotype.Component;

@Component
public class AgentRunProcessor {

  private final PrincipalResolver principalResolver;
  private final AgentRunUseCase useCase;
  private final ToolOutcomeTransformer transformer;

  public AgentRunProcessor(
      PrincipalResolver principalResolver,
      AgentRunUseCase useCase,
      ToolOutcomeTransformer transformer) {
    this.principalResolver = principalResolver;
    this.useCase = useCase;
    this.transformer = transformer;
  }

  public AgentRunResponse process(String prompt) {
    return transformer.toResponse(useCase.run(principalResolver.current(), prompt));
  }
}
