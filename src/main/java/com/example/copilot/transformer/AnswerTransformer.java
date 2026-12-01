package com.example.copilot.transformer;

import com.example.copilot.domain.CopilotAnswer;
import com.example.copilot.domain.DataClass;
import com.example.copilot.domain.GateDecision;
import com.example.copilot.gateway.ModelResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class AnswerTransformer {

  public CopilotAnswer fromModel(ModelResponse response, Set<DataClass> findings) {
    return new CopilotAnswer(false, response.text(), "allowed", names(findings));
  }

  public CopilotAnswer fromBlocked(GateDecision decision) {
    return new CopilotAnswer(true, "", decision.reason(), names(decision.findings()));
  }

  private List<String> names(Set<DataClass> findings) {
    return findings.stream().sorted(Comparator.naturalOrder()).map(Enum::name).toList();
  }
}
