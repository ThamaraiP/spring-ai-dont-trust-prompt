package com.example.copilot.usecase;

import com.example.copilot.domain.ConversationMessage;
import com.example.copilot.domain.ConversationNotFoundException;
import com.example.copilot.gateway.MemoryGateway;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.StoredMessage;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.memory.MemoryKeyStrategy;
import com.example.copilot.transformer.ConversationTransformer;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ConversationUseCase {

  private final MemoryKeyStrategy keyStrategy;
  private final MemoryGateway memoryGateway;
  private final ModelGateway modelGateway;
  private final ConversationTransformer transformer;

  public ConversationUseCase(
      MemoryKeyStrategy keyStrategy,
      MemoryGateway memoryGateway,
      ModelGateway modelGateway,
      ConversationTransformer transformer) {
    this.keyStrategy = keyStrategy;
    this.memoryGateway = memoryGateway;
    this.modelGateway = modelGateway;
    this.transformer = transformer;
  }

  public List<ConversationMessage> say(AuthenticatedUser user, String conversationId, String text) {
    String key = keyStrategy.keyFor(user, conversationId);
    String prompt = promptWithHistory(key, text);
    memoryGateway.append(key, transformer.toStored(new ConversationMessage(user.username(), text)));
    String reply = modelGateway.complete(prompt).text();
    memoryGateway.append(key, transformer.toStored(new ConversationMessage("copilot", reply)));
    return read(user, conversationId);
  }

  private String promptWithHistory(String key, String text) {
    String history =
        memoryGateway.read(key).orElse(List.of()).stream()
            .map(StoredMessage::text)
            .collect(Collectors.joining("\n"));
    return history.isEmpty() ? text : history + "\n" + text;
  }

  public List<ConversationMessage> read(AuthenticatedUser user, String conversationId) {
    String key = keyStrategy.keyFor(user, conversationId);
    return memoryGateway
        .read(key)
        .orElseThrow(() -> new ConversationNotFoundException(conversationId))
        .stream()
        .map(transformer::toDomain)
        .toList();
  }
}
