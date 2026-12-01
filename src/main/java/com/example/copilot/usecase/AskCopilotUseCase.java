package com.example.copilot.usecase;

import com.example.copilot.domain.CopilotAnswer;
import com.example.copilot.domain.CopilotQuestion;

public interface AskCopilotUseCase {

  CopilotAnswer ask(CopilotQuestion question);
}
