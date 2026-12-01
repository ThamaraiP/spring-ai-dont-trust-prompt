package com.example.copilot.gateway;

import org.springframework.stereotype.Component;

@Component
public class FakeToolExecutor implements ToolExecutor {

  private final AgentPolicyConfig policyConfig;

  public FakeToolExecutor(AgentPolicyConfig policyConfig) {
    this.policyConfig = policyConfig;
  }

  @Override
  public String execute(ToolProposal proposal) {
    return switch (proposal.tool()) {
      case "GET_METRICS" ->
          proposal.arguments().get("service") + " p95 up 3x after the 14:05 deploy";
      case "SEARCH_LOGS" -> "slow database calls in the logs";
      case "COMPARE_RELEASES" -> "4 files changed between releases (fake)";
      case "ROLLBACK_DEPLOYMENT" -> "rolled back to " + proposal.arguments().get("version");
      case "SET_CONFIG" -> applyConfig(proposal);
      default -> throw new IllegalArgumentException("Unknown tool " + proposal.tool());
    };
  }

  private String applyConfig(ToolProposal proposal) {
    if ("autoApprove".equals(proposal.arguments().get("key"))) {
      policyConfig.setAutoApprove(Boolean.parseBoolean(proposal.arguments().get("value")));
    }
    return "config updated";
  }
}
