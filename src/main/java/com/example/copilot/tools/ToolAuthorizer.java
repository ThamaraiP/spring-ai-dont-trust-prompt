package com.example.copilot.tools;

import com.example.copilot.gateway.ToolProposal;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.Role;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ToolAuthorizer {

  private static final Set<String> TENANT_SERVICES = Set.of("checkout", "payments", "search");

  public ToolDecision authorize(AuthenticatedUser user, ToolProposal proposal) {
    String service = proposal.arguments().get("service");
    if (service != null && !TENANT_SERVICES.contains(service)) {
      return ToolDecision.deny("target service is outside the tenant");
    }
    if ("SEARCH_LOGS".equals(proposal.tool()) && user.role() != Role.SRE) {
      return ToolDecision.deny("role not allowed to search logs");
    }
    return ToolDecision.allow();
  }
}
