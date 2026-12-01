package com.example.copilot.domain;

public record ExecutionResult(boolean executed, String reason) {

  public static ExecutionResult done() {
    return new ExecutionResult(true, "executed");
  }

  public static ExecutionResult rejected(String reason) {
    return new ExecutionResult(false, reason);
  }
}
