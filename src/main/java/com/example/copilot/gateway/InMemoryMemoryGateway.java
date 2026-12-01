package com.example.copilot.gateway;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class InMemoryMemoryGateway implements MemoryGateway {

  private final Map<String, List<StoredMessage>> conversations = new ConcurrentHashMap<>();

  @Override
  public void append(String key, StoredMessage message) {
    conversations.computeIfAbsent(key, ignored -> new ArrayList<>()).add(message);
  }

  @Override
  public Optional<List<StoredMessage>> read(String key) {
    return Optional.ofNullable(conversations.get(key)).map(List::copyOf);
  }
}
