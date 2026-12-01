package com.example.copilot.api;

import java.util.List;

public record AgentRunResponse(List<ToolOutcomeView> outcomes) {}
