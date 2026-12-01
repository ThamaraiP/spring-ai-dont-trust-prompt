package com.example.copilot.tools;

import com.example.copilot.gateway.ToolProposal;
import com.example.copilot.identity.AuthenticatedUser;
import org.springframework.stereotype.Component;

@Component
public class ToolGuard {

  private final ToolAllowlist allowlist;
  private final ToolArgumentValidator argumentValidator;
  private final ToolAuthorizer authorizer;

  public ToolGuard(
      ToolAllowlist allowlist, ToolArgumentValidator argumentValidator, ToolAuthorizer authorizer) {
    this.allowlist = allowlist;
    this.argumentValidator = argumentValidator;
    this.authorizer = authorizer;
  }

  public ToolDecision check(AuthenticatedUser user, ToolProposal proposal) {
    if (!allowlist.permits(proposal.tool())) {
      return ToolDecision.deny("tool is not on the allowlist");
    }
    ToolDecision schema = argumentValidator.validate(proposal);
    if (!schema.allowed()) {
      return schema;
    }
    return authorizer.authorize(user, proposal);
  }
}
