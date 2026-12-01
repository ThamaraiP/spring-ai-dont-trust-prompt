package com.example.copilot.gateway;

import java.util.List;

public interface KnowledgeGateway {

  void store(List<RetrievedChunk> chunks);

  List<RetrievedChunk> search(String query, int topK, String filterExpression);
}
