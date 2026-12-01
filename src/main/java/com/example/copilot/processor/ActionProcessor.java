package com.example.copilot.processor;

import com.example.copilot.actions.ApprovalService;
import com.example.copilot.api.ActionPayload;
import com.example.copilot.api.ExecuteRequest;
import com.example.copilot.api.ExecuteResponse;
import com.example.copilot.domain.ExecutionResult;
import com.example.copilot.identity.PrincipalResolver;
import com.example.copilot.transformer.ActionTransformer;
import com.example.copilot.usecase.ExecuteActionUseCase;
import org.springframework.stereotype.Component;

@Component
public class ActionProcessor {

  private final PrincipalResolver principalResolver;
  private final ApprovalService approvalService;
  private final ExecuteActionUseCase executeUseCase;
  private final ActionTransformer transformer;

  public ActionProcessor(
      PrincipalResolver principalResolver,
      ApprovalService approvalService,
      ExecuteActionUseCase executeUseCase,
      ActionTransformer transformer) {
    this.principalResolver = principalResolver;
    this.approvalService = approvalService;
    this.executeUseCase = executeUseCase;
    this.transformer = transformer;
  }

  public String request(ActionPayload payload) {
    return approvalService.request(principalResolver.current(), transformer.toDomain(payload));
  }

  public boolean approve(String approvalId) {
    return approvalService.approve(principalResolver.current(), approvalId);
  }

  public ExecuteResponse execute(ExecuteRequest request) {
    ExecutionResult result =
        executeUseCase.execute(
            principalResolver.current(),
            request.approvalId(),
            Boolean.TRUE.equals(request.approved()),
            transformer.toDomain(request.action()));
    return transformer.toResponse(result);
  }
}
