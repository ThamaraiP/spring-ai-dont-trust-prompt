package com.example.copilot.processor;

import com.example.copilot.api.AskRequest;
import com.example.copilot.api.AskResponse;
import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.CopilotAnswer;
import com.example.copilot.domain.CopilotQuestion;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.AskResponseTransformer;
import com.example.copilot.usecase.AskCopilotUseCase;
import org.springframework.stereotype.Component;

@Component
public class AskProcessor {

  private static final String DEFAULT_ENDPOINT = "local-mock";

  private final PrincipalResolver principalResolver;
  private final AskCopilotUseCase useCase;
  private final AskResponseTransformer transformer;
  private final AuditPublisher auditPublisher;

  public AskProcessor(
      PrincipalResolver principalResolver,
      AskCopilotUseCase useCase,
      AskResponseTransformer transformer,
      AuditPublisher auditPublisher) {
    this.principalResolver = principalResolver;
    this.useCase = useCase;
    this.transformer = transformer;
    this.auditPublisher = auditPublisher;
  }

  public AskResponse process(AskRequest request) {
    AuthenticatedUser user = principalResolver.current();
    String endpoint = request.endpoint() == null ? DEFAULT_ENDPOINT : request.endpoint();
    CopilotAnswer answer = useCase.ask(new CopilotQuestion(request.text(), endpoint));
    auditPublisher.publish(
        new AuditEvent(
            "llm.ask",
            user.tenant(),
            user.username(),
            answer.blocked() ? "BLOCKED" : "ALLOWED",
            answer.findings()));
    return transformer.toResponse(answer);
  }
}
