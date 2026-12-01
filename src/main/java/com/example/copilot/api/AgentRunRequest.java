package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record AgentRunRequest(@NotBlank String prompt) {}
