package com.example.copilot.llm;

import ai.philterd.phileas.PhileasConfiguration;
import ai.philterd.phileas.model.filtering.TextFilterResult;
import ai.philterd.phileas.policy.Policy;
import ai.philterd.phileas.services.context.DefaultContextService;
import ai.philterd.phileas.services.disambiguation.vector.InMemoryVectorService;
import ai.philterd.phileas.services.filters.filtering.PlainTextFilterService;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Lazy
@Profile("secured")
public class PiiRedactor {

  private static final String POLICY =
      """
      DETECT PHEYE LABELS ('name') WITH REDACT;
      REDACT EMAIL_ADDRESS WITH REDACT;
      REDACT PHONE_NUMBER WITH REDACT;
      """;

  static final String NAME_PLACEHOLDER = "[NAME]";
  private static final String PHILEAS_NAME_PLACEHOLDER = "{{{REDACTED-name}}}";

  private final PlainTextFilterService filterService;
  private final Policy policy;

  public PiiRedactor(@Value("${copilot.pheye.model-path}") String modelPath) {
    this.filterService =
        new PlainTextFilterService(
            new PhileasConfiguration(new Properties()),
            new DefaultContextService(),
            new InMemoryVectorService(),
            null);
    this.policy = Policy.fromPhiSQL(POLICY);
    policy
        .getIdentifiers()
        .getPhEyes()
        .forEach(phEye -> phEye.getPhEyeConfiguration().setModelPath(modelPath));
  }

  public String redact(String text) {
    try {
      TextFilterResult result = filterService.filter(policy, "copilot", text);
      return result.getFilteredText().replace(PHILEAS_NAME_PLACEHOLDER, NAME_PLACEHOLDER);
    } catch (Exception e) {
      throw new IllegalStateException("PII redaction failed", e);
    }
  }
}
