package com.example.copilot.usecase;

import com.example.copilot.actions.ApprovalService;
import com.example.copilot.domain.ActionRequest;
import com.example.copilot.domain.ExecutionResult;
import com.example.copilot.gateway.ActionExecutor;
import com.example.copilot.identity.AuthenticatedUser;
import java.util.Optional;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("secured")
public class SecuredExecuteActionUseCase implements ExecuteActionUseCase {

  private final ApprovalService approvalService;
  private final ActionExecutor executor;

  public SecuredExecuteActionUseCase(ApprovalService approvalService, ActionExecutor executor) {
    this.approvalService = approvalService;
    this.executor = executor;
  }

  @Override
  public ExecutionResult execute(
      AuthenticatedUser user, String approvalId, boolean approvedFlag, ActionRequest action) {
    Optional<String> rejection = approvalService.validateAndConsume(user, approvalId, action);
    if (rejection.isPresent()) {
      approvalService.auditResult(user, approvalId, "REJECTED");
      return ExecutionResult.rejected(rejection.get());
    }
    executor.execute(action);
    approvalService.auditResult(user, approvalId, "EXECUTED");
    return ExecutionResult.done();
  }
}
