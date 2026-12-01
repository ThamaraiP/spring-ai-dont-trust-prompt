package com.example.copilot.gateway;

import java.util.Map;

public record ToolProposal(String tool, Map<String, String> arguments) {}
