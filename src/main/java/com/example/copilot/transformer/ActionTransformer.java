package com.example.copilot.transformer;

import com.example.copilot.api.ActionPayload;
import com.example.copilot.api.ExecuteResponse;
import com.example.copilot.domain.ActionRequest;
import com.example.copilot.domain.ExecutionResult;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class ActionTransformer {

  public ActionRequest toDomain(ActionPayload payload) {
    Map<String, String> arguments = payload.arguments() == null ? Map.of() : payload.arguments();
    return new ActionRequest(payload.type(), payload.target(), Map.copyOf(arguments));
  }

  public ExecuteResponse toResponse(ExecutionResult result) {
    return new ExecuteResponse(result.executed(), result.reason());
  }
}
