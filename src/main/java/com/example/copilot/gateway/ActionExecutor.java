package com.example.copilot.gateway;

import com.example.copilot.domain.ActionRequest;

public interface ActionExecutor {

  void execute(ActionRequest action);
}
