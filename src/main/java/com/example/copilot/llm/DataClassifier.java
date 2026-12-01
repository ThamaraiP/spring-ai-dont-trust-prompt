package com.example.copilot.llm;

import com.example.copilot.domain.DataClass;
import org.springframework.stereotype.Component;

@Component
public class DataClassifier {

  static final String RESTRICTED_MARKER = "CONFIDENTIAL SOURCE";

  public DataClass classify(String text) {
    return text.contains(RESTRICTED_MARKER) ? DataClass.RESTRICTED : DataClass.INTERNAL;
  }
}
