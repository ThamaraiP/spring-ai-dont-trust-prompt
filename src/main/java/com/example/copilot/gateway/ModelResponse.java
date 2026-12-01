package com.example.copilot.gateway;

import java.util.List;

public record ModelResponse(String text, List<ToolProposal> toolProposals) {}
