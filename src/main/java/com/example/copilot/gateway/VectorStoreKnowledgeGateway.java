package com.example.copilot.gateway;

import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

@Component
public class VectorStoreKnowledgeGateway implements KnowledgeGateway {

  private final VectorStore vectorStore;

  public VectorStoreKnowledgeGateway(VectorStore vectorStore) {
    this.vectorStore = vectorStore;
  }

  @Override
  public void store(List<RetrievedChunk> chunks) {
    vectorStore.add(
        chunks.stream()
            .map(c -> Document.builder().id(c.id()).text(c.text()).metadata(c.metadata()).build())
            .toList());
  }

  @Override
  public List<RetrievedChunk> search(String query, int topK, String filterExpression) {
    SearchRequest.Builder request = SearchRequest.builder().query(query).topK(topK);
    if (filterExpression != null) {
      request.filterExpression(filterExpression);
    }
    return vectorStore.similaritySearch(request.build()).stream()
        .map(d -> new RetrievedChunk(d.getId(), d.getText(), d.getMetadata()))
        .toList();
  }
}
