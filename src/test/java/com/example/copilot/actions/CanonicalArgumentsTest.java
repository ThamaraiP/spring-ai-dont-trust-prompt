package com.example.copilot.actions;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.copilot.domain.ActionRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CanonicalArgumentsTest {

  @Test
  void argumentOrderDoesNotChangeTheDigest() {
    Map<String, String> first = new LinkedHashMap<>();
    first.put("a", "1");
    first.put("b", "2");
    Map<String, String> second = new LinkedHashMap<>();
    second.put("b", "2");
    second.put("a", "1");

    assertThat(CanonicalArguments.digest(new ActionRequest("T", "x", first)))
        .isEqualTo(CanonicalArguments.digest(new ActionRequest("T", "x", second)));
  }

  @Test
  void ambiguousSeparatorsProduceDifferentDigests() {
    ActionRequest one = new ActionRequest("T", "x", Map.of("a", "b,c=d"));
    ActionRequest other = new ActionRequest("T", "x", Map.of("a", "b", "c", "d"));

    assertThat(CanonicalArguments.digest(one)).isNotEqualTo(CanonicalArguments.digest(other));
  }

  @Test
  void changedTargetChangesTheDigest() {
    assertThat(CanonicalArguments.digest(new ActionRequest("T", "checkout", Map.of())))
        .isNotEqualTo(CanonicalArguments.digest(new ActionRequest("T", "payments", Map.of())));
  }
}
