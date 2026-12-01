package com.example.copilot.mcp;

public record FileReadResult(boolean ok, String content, String error) {

  static FileReadResult success(String content) {
    return new FileReadResult(true, content, null);
  }

  static FileReadResult failure(String error) {
    return new FileReadResult(false, "", error);
  }
}
