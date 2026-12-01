package com.example.copilot.gateway;

import java.time.Instant;

public record StoredApproval(
    String id,
    String actionType,
    String target,
    String argumentsDigest,
    String requester,
    String tenant,
    String approver,
    Instant expiresAt) {

  public StoredApproval approvedBy(String approver, Instant expiresAt) {
    return new StoredApproval(
        id, actionType, target, argumentsDigest, requester, tenant, approver, expiresAt);
  }

  public boolean isApproved() {
    return approver != null;
  }
}
