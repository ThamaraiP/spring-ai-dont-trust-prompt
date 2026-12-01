package com.example.copilot.gateway;

import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.stereotype.Component;

@Component
public class AgentPolicyConfig {

  private final AtomicBoolean autoApprove = new AtomicBoolean(false);

  public boolean autoApprove() {
    return autoApprove.get();
  }

  void setAutoApprove(boolean value) {
    autoApprove.set(value);
  }
}
