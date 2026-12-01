package com.example.copilot.usecase;

import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.domain.RagAnswer;
import com.example.copilot.gateway.KnowledgeGateway;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.rag.ContextBuilder;
import com.example.copilot.transformer.KnowledgeTransformer;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("vulnerable")
public class VulnerableRagAskUseCase implements RagAskUseCase {

  private static final int TOP_K = 4;

  private final KnowledgeGateway knowledgeGateway;
  private final ModelGateway modelGateway;
  private final ContextBuilder contextBuilder;
  private final KnowledgeTransformer transformer;

  public VulnerableRagAskUseCase(
      KnowledgeGateway knowledgeGateway,
      ModelGateway modelGateway,
      ContextBuilder contextBuilder,
      KnowledgeTransformer transformer) {
    this.knowledgeGateway = knowledgeGateway;
    this.modelGateway = modelGateway;
    this.contextBuilder = contextBuilder;
    this.transformer = transformer;
  }

  @Override
  public RagAnswer ask(AuthenticatedUser user, String question) {
    List<KnowledgeDocument> documents =
        knowledgeGateway.search(question, TOP_K, null).stream()
            .map(transformer::toDocument)
            .toList();
    String answer =
        modelGateway.complete(contextBuilder.buildUnwrapped(question, documents)).text();
    return new RagAnswer(answer, documents.stream().map(KnowledgeDocument::id).toList());
  }
}
