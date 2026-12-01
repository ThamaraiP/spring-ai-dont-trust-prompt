package com.example.copilot.tools;

import com.example.copilot.gateway.ToolProposal;
import jakarta.validation.Validator;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class ToolArgumentValidator {

  private final Validator validator;

  public ToolArgumentValidator(Validator validator) {
    this.validator = validator;
  }

  public ToolDecision validate(ToolProposal proposal) {
    Map<String, String> args = proposal.arguments();
    return switch (proposal.tool()) {
      case "GET_METRICS" ->
          check(args, Set.of("service"), () -> new GetMetricsArgs(args.get("service")));
      case "SEARCH_LOGS" ->
          check(
              args,
              Set.of("service", "query"),
              () -> new SearchLogsArgs(args.get("service"), args.get("query")));
      case "COMPARE_RELEASES" ->
          check(
              args,
              Set.of("from", "to"),
              () -> new CompareReleasesArgs(args.get("from"), args.get("to")));
      default -> ToolDecision.deny("no schema for tool");
    };
  }

  private ToolDecision check(
      Map<String, String> args, Set<String> expectedKeys, java.util.function.Supplier<?> factory) {
    if (!args.keySet().equals(expectedKeys)) {
      return ToolDecision.deny("arguments do not match the schema");
    }
    if (!validator.validate(factory.get()).isEmpty()) {
      return ToolDecision.deny("argument values are invalid");
    }
    return ToolDecision.allow();
  }
}
