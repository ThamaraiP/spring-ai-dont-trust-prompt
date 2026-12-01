package com.example.copilot.domain;

import java.util.List;

public record RagAnswer(String text, List<String> sourceIds) {}
