package com.example.copilot.rag;

import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.gateway.KnowledgeGateway;
import com.example.copilot.gateway.RetrievedChunk;
import java.util.Map;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeSeeder implements ApplicationRunner {

  private final KnowledgeGateway knowledgeGateway;

  public KnowledgeSeeder(KnowledgeGateway knowledgeGateway) {
    this.knowledgeGateway = knowledgeGateway;
  }

  @Override
  public void run(ApplicationArguments args) {
    knowledgeGateway.store(SyntheticDocuments.ALL.stream().map(this::toChunk).toList());
  }

  private RetrievedChunk toChunk(KnowledgeDocument document) {
    String vectorId = UUID.nameUUIDFromBytes(document.id().getBytes()).toString();
    return new RetrievedChunk(
        vectorId,
        document.text(),
        Map.of(
            "docId", document.id(),
            "title", document.title(),
            "tenant", document.tenant(),
            "audience", document.audience().name()));
  }
}
