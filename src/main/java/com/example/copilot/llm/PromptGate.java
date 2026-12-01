package com.example.copilot.llm;

import com.example.copilot.domain.CopilotQuestion;
import com.example.copilot.domain.DataClass;
import com.example.copilot.domain.GateDecision;
import java.util.EnumSet;
import java.util.Set;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("secured")
public class PromptGate {

  private final PromptMinimizer minimizer;
  private final DataClassifier classifier;
  private final SecretDetector secretDetector;
  private final PiiRedactor piiRedactor;
  private final PolicyEngine policyEngine;

  public PromptGate(
      PromptMinimizer minimizer,
      DataClassifier classifier,
      SecretDetector secretDetector,
      PiiRedactor piiRedactor,
      PolicyEngine policyEngine) {
    this.minimizer = minimizer;
    this.classifier = classifier;
    this.secretDetector = secretDetector;
    this.piiRedactor = piiRedactor;
    this.policyEngine = policyEngine;
  }

  public GateDecision evaluate(CopilotQuestion question) {
    String minimized = minimizer.minimize(question.text());
    Set<DataClass> findings = EnumSet.noneOf(DataClass.class);
    DataClass classification = classifier.classify(minimized);
    findings.add(classification);
    if (classification == DataClass.RESTRICTED) {
      return policyEngine.decide(classification, findings, question.endpoint(), "");
    }
    String text = minimized;
    if (secretDetector.containsSecret(text)) {
      findings.add(DataClass.SECRET);
      text = secretDetector.redact(text);
    }
    String withoutPii = piiRedactor.redact(text);
    if (!withoutPii.equals(text)) {
      findings.add(DataClass.PII);
    }
    return policyEngine.decide(classification, findings, question.endpoint(), withoutPii);
  }
}
