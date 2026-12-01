package com.example.copilot.transformer;

import com.example.copilot.api.MessageView;
import com.example.copilot.domain.ConversationMessage;
import com.example.copilot.gateway.StoredMessage;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ConversationTransformer {

  public ConversationMessage toDomain(StoredMessage stored) {
    return new ConversationMessage(stored.author(), stored.text());
  }

  public StoredMessage toStored(ConversationMessage message) {
    return new StoredMessage(message.author(), message.text());
  }

  public List<MessageView> toViews(List<ConversationMessage> messages) {
    return messages.stream().map(m -> new MessageView(m.author(), m.text())).toList();
  }
}
