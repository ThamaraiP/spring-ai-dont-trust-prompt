package com.example.copilot.usecase;

import com.example.copilot.domain.RagAnswer;
import com.example.copilot.identity.AuthenticatedUser;

public interface RagAskUseCase {

  RagAnswer ask(AuthenticatedUser user, String question);
}
