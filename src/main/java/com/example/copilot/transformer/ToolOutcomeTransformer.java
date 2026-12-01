package com.example.copilot.transformer;

import com.example.copilot.api.AgentRunResponse;
import com.example.copilot.api.ToolOutcomeView;
import com.example.copilot.domain.ToolOutcome;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ToolOutcomeTransformer {

  public AgentRunResponse toResponse(List<ToolOutcome> outcomes) {
    return new AgentRunResponse(
        outcomes.stream()
            .map(o -> new ToolOutcomeView(o.tool(), o.executed(), o.detail()))
            .toList());
  }
}
