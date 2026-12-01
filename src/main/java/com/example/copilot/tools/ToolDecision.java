package com.example.copilot.tools;

public record ToolDecision(boolean allowed, String reason) {

  static ToolDecision allow() {
    return new ToolDecision(true, "allowed");
  }

  static ToolDecision deny(String reason) {
    return new ToolDecision(false, reason);
  }
}
