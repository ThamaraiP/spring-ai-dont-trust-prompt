package com.example.copilot.usecase;

import com.example.copilot.domain.ActionRequest;
import com.example.copilot.domain.ExecutionResult;
import com.example.copilot.identity.AuthenticatedUser;

public interface ExecuteActionUseCase {

  ExecutionResult execute(
      AuthenticatedUser user, String approvalId, boolean approvedFlag, ActionRequest action);
}
