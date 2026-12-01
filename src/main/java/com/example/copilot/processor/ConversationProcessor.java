package com.example.copilot.processor;

import com.example.copilot.api.MessageView;
import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.ConversationMessage;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.ConversationTransformer;
import com.example.copilot.usecase.ConversationUseCase;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ConversationProcessor {

  private final PrincipalResolver principalResolver;
  private final ConversationUseCase useCase;
  private final ConversationTransformer transformer;
  private final AuditPublisher auditPublisher;

  public ConversationProcessor(
      PrincipalResolver principalResolver,
      ConversationUseCase useCase,
      ConversationTransformer transformer,
      AuditPublisher auditPublisher) {
    this.principalResolver = principalResolver;
    this.useCase = useCase;
    this.transformer = transformer;
    this.auditPublisher = auditPublisher;
  }

  public List<MessageView> say(String conversationId, String text) {
    AuthenticatedUser user = principalResolver.current();
    List<ConversationMessage> messages = useCase.say(user, conversationId, text);
    audit("memory.write", user, conversationId);
    return transformer.toViews(messages);
  }

  public List<MessageView> read(String conversationId) {
    AuthenticatedUser user = principalResolver.current();
    audit("memory.read", user, conversationId);
    return transformer.toViews(useCase.read(user, conversationId));
  }

  private void audit(String action, AuthenticatedUser user, String conversationId) {
    auditPublisher.publish(
        new AuditEvent(
            action, user.tenant(), user.username(), "REQUESTED", List.of(conversationId)));
  }
}
