package com.example.copilot.memory;

import com.example.copilot.identity.AuthenticatedUser;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("vulnerable")
public class ConversationIdOnlyKeyStrategy implements MemoryKeyStrategy {

  @Override
  public String keyFor(AuthenticatedUser user, String conversationId) {
    return conversationId;
  }
}
