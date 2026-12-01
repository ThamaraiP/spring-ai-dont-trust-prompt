package com.example.copilot.transformer;

import com.example.copilot.api.FileReadResponse;
import com.example.copilot.domain.FileContent;
import com.example.copilot.gateway.McpToolResult;
import org.springframework.stereotype.Component;

@Component
public class FileContentTransformer {

  public FileContent toDomain(McpToolResult result) {
    return result.isError()
        ? new FileContent(false, "", result.text())
        : new FileContent(true, result.text(), "");
  }

  public FileReadResponse toResponse(FileContent content) {
    return new FileReadResponse(content.ok(), content.content(), content.message());
  }
}
