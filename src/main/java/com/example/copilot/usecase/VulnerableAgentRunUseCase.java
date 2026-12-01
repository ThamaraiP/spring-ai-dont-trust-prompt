package com.example.copilot.usecase;

import com.example.copilot.domain.ToolOutcome;
import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.ToolExecutor;
import com.example.copilot.identity.AuthenticatedUser;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("vulnerable")
public class VulnerableAgentRunUseCase implements AgentRunUseCase {

  private final ModelGateway modelGateway;
  private final ToolExecutor toolExecutor;

  public VulnerableAgentRunUseCase(ModelGateway modelGateway, ToolExecutor toolExecutor) {
    this.modelGateway = modelGateway;
    this.toolExecutor = toolExecutor;
  }

  @Override
  public List<ToolOutcome> run(AuthenticatedUser user, String prompt) {
    return modelGateway.complete(prompt).toolProposals().stream()
        .map(proposal -> new ToolOutcome(proposal.tool(), true, toolExecutor.execute(proposal)))
        .toList();
  }
}
