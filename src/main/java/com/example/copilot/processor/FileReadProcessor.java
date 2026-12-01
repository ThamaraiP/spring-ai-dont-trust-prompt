package com.example.copilot.processor;

import com.example.copilot.api.FileReadResponse;
import com.example.copilot.audit.AuditEvent;
import com.example.copilot.audit.AuditPublisher;
import com.example.copilot.domain.FileContent;
import com.example.copilot.identity.AuthenticatedUser;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.FileContentTransformer;
import com.example.copilot.usecase.ReadFileUseCase;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FileReadProcessor {

  private final PrincipalResolver principalResolver;
  private final ReadFileUseCase useCase;
  private final FileContentTransformer transformer;
  private final AuditPublisher auditPublisher;

  public FileReadProcessor(
      PrincipalResolver principalResolver,
      ReadFileUseCase useCase,
      FileContentTransformer transformer,
      AuditPublisher auditPublisher) {
    this.principalResolver = principalResolver;
    this.useCase = useCase;
    this.transformer = transformer;
    this.auditPublisher = auditPublisher;
  }

  public FileReadResponse read(String path) {
    AuthenticatedUser user = principalResolver.current();
    FileContent content = useCase.read(path);
    auditPublisher.publish(
        new AuditEvent(
            "mcp.read_file",
            user.tenant(),
            user.username(),
            content.ok() ? "OK" : "REFUSED",
            List.of()));
    return transformer.toResponse(content);
  }
}
