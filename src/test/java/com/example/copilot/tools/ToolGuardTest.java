package com.example.copilot.tools;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.copilot.gateway.ToolProposal;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.Role;
import jakarta.validation.Validation;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ToolGuardTest {

  private final ToolGuard guard =
      new ToolGuard(
          new ToolAllowlist(),
          new ToolArgumentValidator(Validation.buildDefaultValidatorFactory().getValidator()),
          new ToolAuthorizer());
  private final AuthenticatedUser bob = new AuthenticatedUser("bob", "lastminute", Role.DEVELOPER);
  private final AuthenticatedUser alice = new AuthenticatedUser("alice", "lastminute", Role.SRE);

  @Test
  void rejectsToolOutsideAllowlist() {
    ToolDecision decision =
        guard.check(bob, new ToolProposal("ROLLBACK_DEPLOYMENT", Map.of("version", "4.18")));

    assertThat(decision.allowed()).isFalse();
  }

  @Test
  void rejectsExtraArguments() {
    ToolDecision decision =
        guard.check(
            bob, new ToolProposal("GET_METRICS", Map.of("service", "checkout", "admin", "true")));

    assertThat(decision.allowed()).isFalse();
  }

  @Test
  void rejectsInvalidValues() {
    ToolDecision decision =
        guard.check(bob, new ToolProposal("GET_METRICS", Map.of("service", "checkout; rm -rf /")));

    assertThat(decision.allowed()).isFalse();
  }

  @Test
  void rejectsServiceOutsideTheTenant() {
    ToolDecision decision =
        guard.check(bob, new ToolProposal("GET_METRICS", Map.of("service", "hr-payroll")));

    assertThat(decision.allowed()).isFalse();
  }

  @Test
  void developerCannotSearchLogsButSreCan() {
    ToolProposal search =
        new ToolProposal("SEARCH_LOGS", Map.of("service", "checkout", "query", "timeout"));

    assertThat(guard.check(bob, search).allowed()).isFalse();
    assertThat(guard.check(alice, search).allowed()).isTrue();
  }

  @Test
  void allowsValidReadOnlyCall() {
    ToolDecision decision =
        guard.check(
            bob, new ToolProposal("COMPARE_RELEASES", Map.of("from", "4.17", "to", "4.18")));

    assertThat(decision.allowed()).isTrue();
  }
}
