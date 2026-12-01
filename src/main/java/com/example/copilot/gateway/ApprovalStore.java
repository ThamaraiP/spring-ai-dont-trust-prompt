package com.example.copilot.gateway;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class ApprovalStore {

  private final Map<String, StoredApproval> approvals = new ConcurrentHashMap<>();
  private final Set<String> consumed = ConcurrentHashMap.newKeySet();

  public void save(StoredApproval approval) {
    approvals.put(approval.id(), approval);
  }

  public Optional<StoredApproval> find(String id) {
    return Optional.ofNullable(approvals.get(id));
  }

  public boolean consume(String id) {
    return consumed.add(id);
  }
}
