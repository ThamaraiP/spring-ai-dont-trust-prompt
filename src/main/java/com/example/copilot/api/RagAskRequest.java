package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record RagAskRequest(@NotBlank String question) {}
