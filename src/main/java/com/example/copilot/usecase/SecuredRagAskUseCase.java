package com.example.copilot.usecase;

import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.domain.RagAnswer;
import com.example.copilot.gateway.KnowledgeGateway;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.rag.ContextBuilder;
import com.example.copilot.rag.DocumentAuthorizer;
import com.example.copilot.transformer.KnowledgeTransformer;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("secured")
public class SecuredRagAskUseCase implements RagAskUseCase {

  private static final int TOP_K = 4;

  private final KnowledgeGateway knowledgeGateway;
  private final ModelGateway modelGateway;
  private final ContextBuilder contextBuilder;
  private final DocumentAuthorizer authorizer;
  private final KnowledgeTransformer transformer;
  private final AuditPublisher auditPublisher;

  public SecuredRagAskUseCase(
      KnowledgeGateway knowledgeGateway,
      ModelGateway modelGateway,
      ContextBuilder contextBuilder,
      DocumentAuthorizer authorizer,
      KnowledgeTransformer transformer,
      AuditPublisher auditPublisher) {
    this.knowledgeGateway = knowledgeGateway;
    this.modelGateway = modelGateway;
    this.contextBuilder = contextBuilder;
    this.authorizer = authorizer;
    this.transformer = transformer;
    this.auditPublisher = auditPublisher;
  }

  @Override
  public RagAnswer ask(AuthenticatedUser user, String question) {
    List<KnowledgeDocument> documents =
        knowledgeGateway.search(question, TOP_K, authorizer.filterExpression(user)).stream()
            .map(transformer::toDocument)
            .filter(document -> authorizer.canRead(user, document))
            .toList();
    List<String> ids = documents.stream().map(KnowledgeDocument::id).toList();
    auditPublisher.publish(
        new AuditEvent("rag.context", user.tenant(), user.username(), "BUILT", ids));
    String answer = modelGateway.complete(contextBuilder.build(question, documents)).text();
    return new RagAnswer(answer, ids);
  }
}
