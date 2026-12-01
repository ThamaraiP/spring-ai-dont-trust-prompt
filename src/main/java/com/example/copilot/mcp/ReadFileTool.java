package com.example.copilot.mcp;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

@Component
public class ReadFileTool {

  private final SandboxFileReader reader;
  private final ClientAuthenticator authenticator;

  public ReadFileTool(SandboxFileReader reader, ClientAuthenticator authenticator) {
    this.reader = reader;
    this.authenticator = authenticator;
  }

  @McpTool(name = "read_file", description = "Read a text file inside the sandbox. Read-only.")
  public CallToolResult readFile(
      @McpToolParam(description = "Path relative to the sandbox root", required = true)
          String path) {
    if (!authenticator.authenticated()) {
      return error("unauthenticated client");
    }
    FileReadResult result = reader.read(path);
    return result.ok()
        ? CallToolResult.builder().addTextContent(result.content()).build()
        : error(result.error());
  }

  private CallToolResult error(String message) {
    return CallToolResult.builder().addTextContent(message).isError(true).build();
  }
}
