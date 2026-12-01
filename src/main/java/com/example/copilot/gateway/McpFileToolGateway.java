package com.example.copilot.gateway;

import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

@Component
public class McpFileToolGateway implements FileToolGateway {

  private final ObjectProvider<List<McpSyncClient>> clients;

  public McpFileToolGateway(ObjectProvider<List<McpSyncClient>> clients) {
    this.clients = clients;
  }

  @Override
  public McpToolResult readFile(String path) {
    List<McpSyncClient> available = clients.getIfAvailable(List::of);
    if (available.isEmpty()) {
      return new McpToolResult(true, "mcp client is not enabled");
    }
    CallToolResult result =
        available.get(0).callTool(new CallToolRequest("read_file", Map.of("path", path)));
    String text =
        result.content().stream()
            .filter(TextContent.class::isInstance)
            .map(c -> ((TextContent) c).text())
            .collect(Collectors.joining("\n"));
    return new McpToolResult(Boolean.TRUE.equals(result.isError()), text);
  }
}
