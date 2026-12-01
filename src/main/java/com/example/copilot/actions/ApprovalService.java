package com.example.copilot.actions;

import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.ActionRequest;
import com.example.copilot.gateway.ApprovalStore;
import com.example.copilot.gateway.StoredApproval;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.Role;
import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ApprovalService {

  static final Duration VALIDITY = Duration.ofMinutes(5);

  private final ApprovalStore store;
  private final Clock clock;
  private final AuditPublisher auditPublisher;

  public ApprovalService(ApprovalStore store, Clock clock, AuditPublisher auditPublisher) {
    this.store = store;
    this.clock = clock;
    this.auditPublisher = auditPublisher;
  }

  public String request(AuthenticatedUser requester, ActionRequest action) {
    String id = UUID.randomUUID().toString();
    store.save(
        new StoredApproval(
            id,
            action.type(),
            action.target(),
            CanonicalArguments.digest(action),
            requester.username(),
            requester.tenant(),
            null,
            null));
    audit("action.requested", requester, "REQUESTED", id);
    return id;
  }

  public boolean approve(AuthenticatedUser approver, String approvalId) {
    Optional<StoredApproval> found = store.find(approvalId);
    boolean allowed =
        found.isPresent()
            && approver.role() == Role.SRE
            && approver.tenant().equals(found.get().tenant())
            && !approver.username().equals(found.get().requester())
            && !found.get().isApproved();
    if (allowed) {
      store.save(found.get().approvedBy(approver.username(), clock.instant().plus(VALIDITY)));
    }
    audit("action.approval", approver, allowed ? "APPROVED" : "REFUSED", approvalId);
    return allowed;
  }

  public Optional<String> validateAndConsume(
      AuthenticatedUser executor, String approvalId, ActionRequest action) {
    Optional<StoredApproval> found = approvalId == null ? Optional.empty() : store.find(approvalId);
    if (found.isEmpty()) {
      return Optional.of("no approval");
    }
    StoredApproval approval = found.get();
    if (!approval.isApproved()) {
      return Optional.of("not approved yet");
    }
    if (!clock.instant().isBefore(approval.expiresAt())) {
      return Optional.of("approval expired");
    }
    if (!executor.username().equals(approval.requester())
        || !executor.tenant().equals(approval.tenant())
        || executor.role() == null) {
      return Optional.of("executor is not the approved requester");
    }
    if (!approval.actionType().equals(action.type())
        || !approval.target().equals(action.target())
        || !approval.argumentsDigest().equals(CanonicalArguments.digest(action))) {
      return Optional.of("action differs from what was approved");
    }
    if (!store.consume(approvalId)) {
      return Optional.of("approval already used");
    }
    return Optional.empty();
  }

  public void auditResult(AuthenticatedUser executor, String approvalId, String outcome) {
    audit("action.execution", executor, outcome, approvalId == null ? "none" : approvalId);
  }

  private void audit(String action, AuthenticatedUser user, String outcome, String approvalId) {
    auditPublisher.publish(
        new AuditEvent(action, user.tenant(), user.username(), outcome, List.of(approvalId)));
  }
}
