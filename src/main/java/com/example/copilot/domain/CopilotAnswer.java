package com.example.copilot.domain;

import java.util.List;

public record CopilotAnswer(boolean blocked, String text, String reason, List<String> findings) {}
