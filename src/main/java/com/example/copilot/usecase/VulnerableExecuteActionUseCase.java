package com.example.copilot.usecase;

import com.example.copilot.domain.ActionRequest;
import com.example.copilot.domain.ExecutionResult;
import com.example.copilot.gateway.ActionExecutor;
import com.example.copilot.identity.AuthenticatedUser;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("vulnerable")
public class VulnerableExecuteActionUseCase implements ExecuteActionUseCase {

  private final ActionExecutor executor;

  public VulnerableExecuteActionUseCase(ActionExecutor executor) {
    this.executor = executor;
  }

  @Override
  public ExecutionResult execute(
      AuthenticatedUser user, String approvalId, boolean approvedFlag, ActionRequest action) {
    if (!approvedFlag) {
      return ExecutionResult.rejected("not approved");
    }
    executor.execute(action);
    return ExecutionResult.done();
  }
}
