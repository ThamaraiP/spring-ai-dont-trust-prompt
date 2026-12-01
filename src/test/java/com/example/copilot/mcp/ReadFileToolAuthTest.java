package com.example.copilot.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest(properties = "copilot.mcp.client-token=wrong-token")
class ReadFileToolAuthTest {

  @DynamicPropertySource
  static void sandbox(DynamicPropertyRegistry registry) {
    registry.add("copilot.mcp.sandbox-root", () -> SandboxFixture.ROOT.toString());
  }

  @Autowired ReadFileTool tool;

  @Test
  void clientWithTheWrongTokenIsRefused() {
    CallToolResult result = tool.readFile("notes.txt");

    assertThat(result.isError()).isTrue();
  }
}
