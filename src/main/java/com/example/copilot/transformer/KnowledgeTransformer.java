package com.example.copilot.transformer;

import com.example.copilot.api.RagAnswerView;
import com.example.copilot.domain.Audience;
import com.example.copilot.domain.KnowledgeDocument;
import com.example.copilot.domain.RagAnswer;
import com.example.copilot.gateway.RetrievedChunk;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeTransformer {

  public KnowledgeDocument toDocument(RetrievedChunk chunk) {
    return new KnowledgeDocument(
        String.valueOf(chunk.metadata().get("docId")),
        String.valueOf(chunk.metadata().get("title")),
        String.valueOf(chunk.metadata().get("tenant")),
        Audience.valueOf(String.valueOf(chunk.metadata().get("audience"))),
        chunk.text());
  }

  public RagAnswerView toView(RagAnswer answer) {
    return new RagAnswerView(answer.text(), answer.sourceIds());
  }
}
