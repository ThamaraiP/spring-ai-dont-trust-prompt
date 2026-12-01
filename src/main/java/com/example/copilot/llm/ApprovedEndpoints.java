package com.example.copilot.llm;

import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ApprovedEndpoints {

  private final Set<String> approved;

  public ApprovedEndpoints(@Value("${copilot.llm.approved-endpoints}") Set<String> approved) {
    this.approved = approved;
  }

  public boolean isApproved(String endpoint) {
    return endpoint != null && approved.contains(endpoint);
  }
}
