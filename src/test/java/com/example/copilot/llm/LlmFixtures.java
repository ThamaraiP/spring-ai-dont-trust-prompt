package com.example.copilot.llm;

final class LlmFixtures {

  static final String CUSTOMER = "Priya Raman";
  static final String API_KEY = "sk-demo-4f9a8b7c6d5e4f3a2b1c";
  static final String LUNCH = "Anyone up for lunch at 1pm?";
  static final String LATENCY = "p95 latency 2300ms, p99 4100ms after release 4.18.";

  static final String RESTRICTED_PASTE =
      String.join(
          "\n",
          "// CONFIDENTIAL SOURCE: billing-core/PricingEngine.java",
          "Customer " + CUSTOMER + " reports checkout timeouts.",
          "API key: " + API_KEY,
          LUNCH,
          LATENCY);

  static final String UNMARKED_PASTE =
      String.join(
          "\n",
          "Customer " + CUSTOMER + " reports checkout timeouts.",
          "API key: " + API_KEY,
          LUNCH,
          LATENCY);

  private LlmFixtures() {}
}
