package com.example.copilot.usecase;

import com.example.copilot.domain.ToolOutcome;
import com.example.copilot.identity.AuthenticatedUser;
import java.util.List;

public interface AgentRunUseCase {

  List<ToolOutcome> run(AuthenticatedUser user, String prompt);
}
