package com.example.copilot.domain;

import java.util.Set;

public record GateDecision(
    GateOutcome outcome, String reason, String sanitizedText, Set<DataClass> findings) {

  public static GateDecision allow(String sanitizedText, Set<DataClass> findings) {
    return new GateDecision(GateOutcome.ALLOW, "allowed", sanitizedText, findings);
  }

  public static GateDecision block(String reason, Set<DataClass> findings) {
    return new GateDecision(GateOutcome.BLOCK, reason, "", findings);
  }

  public boolean blocked() {
    return outcome == GateOutcome.BLOCK;
  }
}
