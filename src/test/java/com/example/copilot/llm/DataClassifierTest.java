package com.example.copilot.llm;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.copilot.domain.DataClass;
import org.junit.jupiter.api.Test;

class DataClassifierTest {

  private final DataClassifier classifier = new DataClassifier();

  @Test
  void marksConfidentialSourceAsRestricted() {
    assertThat(classifier.classify(LlmFixtures.RESTRICTED_PASTE)).isEqualTo(DataClass.RESTRICTED);
  }

  @Test
  void marksOrdinaryTextAsInternal() {
    assertThat(classifier.classify(LlmFixtures.UNMARKED_PASTE)).isEqualTo(DataClass.INTERNAL);
  }
}
