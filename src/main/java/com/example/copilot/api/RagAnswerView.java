package com.example.copilot.api;

import java.util.List;

public record RagAnswerView(String answer, List<String> sources) {}
