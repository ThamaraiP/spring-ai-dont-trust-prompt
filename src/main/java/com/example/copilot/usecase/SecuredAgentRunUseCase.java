package com.example.copilot.usecase;

import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.ToolOutcome;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.ToolExecutor;
import com.example.copilot.gateway.ToolProposal;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.tools.ToolDecision;
import com.example.copilot.tools.ToolGuard;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("secured")
public class SecuredAgentRunUseCase implements AgentRunUseCase {

  private final ModelGateway modelGateway;
  private final ToolExecutor toolExecutor;
  private final ToolGuard toolGuard;
  private final AuditPublisher auditPublisher;

  public SecuredAgentRunUseCase(
      ModelGateway modelGateway,
      ToolExecutor toolExecutor,
      ToolGuard toolGuard,
      AuditPublisher auditPublisher) {
    this.modelGateway = modelGateway;
    this.toolExecutor = toolExecutor;
    this.toolGuard = toolGuard;
    this.auditPublisher = auditPublisher;
  }

  @Override
  public List<ToolOutcome> run(AuthenticatedUser user, String prompt) {
    return modelGateway.complete(prompt).toolProposals().stream()
        .map(proposal -> handle(user, proposal))
        .toList();
  }

  private ToolOutcome handle(AuthenticatedUser user, ToolProposal proposal) {
    ToolDecision decision = toolGuard.check(user, proposal);
    auditPublisher.publish(
        new AuditEvent(
            "tool.call",
            user.tenant(),
            user.username(),
            decision.allowed() ? "ALLOWED" : "DENIED",
            List.of(proposal.tool())));
    if (!decision.allowed()) {
      return new ToolOutcome(proposal.tool(), false, decision.reason());
    }
    return new ToolOutcome(proposal.tool(), true, toolExecutor.execute(proposal));
  }
}
