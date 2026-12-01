package com.example.copilot.memory;

import com.example.copilot.identity.AuthenticatedUser;

public interface MemoryKeyStrategy {

  String keyFor(AuthenticatedUser user, String conversationId);
}
