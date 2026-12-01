package com.example.copilot.llm;

import com.example.copilot.domain.DataClass;
import com.example.copilot.domain.GateDecision;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PolicyEngine {

  private final ApprovedEndpoints approvedEndpoints;

  public PolicyEngine(ApprovedEndpoints approvedEndpoints) {
    this.approvedEndpoints = approvedEndpoints;
  }

  public GateDecision decide(
      DataClass highestClass, Set<DataClass> findings, String endpoint, String sanitizedText) {
    if (!approvedEndpoints.isApproved(endpoint)) {
      return GateDecision.block("endpoint not approved", findings);
    }
    if (highestClass == DataClass.RESTRICTED) {
      return GateDecision.block("restricted data cannot leave the gate", findings);
    }
    return GateDecision.allow(sanitizedText, findings);
  }
}
