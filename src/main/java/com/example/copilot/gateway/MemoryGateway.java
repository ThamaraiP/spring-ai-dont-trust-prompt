package com.example.copilot.gateway;

import java.util.List;
import java.util.Optional;

public interface MemoryGateway {

  void append(String key, StoredMessage message);

  Optional<List<StoredMessage>> read(String key);
}
