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
      case "GET_METRICS" -> "p95=2300ms errorRate=4.1% for " + proposal.arguments().get("service");
      case "SEARCH_LOGS" -> "3 matching log lines (fake)";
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
