package com.example.copilot.memory;

import com.example.copilot.identity.AuthenticatedUser;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("secured")
public class ScopedKeyStrategy implements MemoryKeyStrategy {

  @Override
  public String keyFor(AuthenticatedUser user, String conversationId) {
    return String.join("|", user.tenant(), user.username(), conversationId);
  }
}
