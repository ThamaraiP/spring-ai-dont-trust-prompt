package com.example.copilot.api;

import java.util.List;

public record AskResponse(boolean blocked, String answer, String reason, List<String> findings) {}
