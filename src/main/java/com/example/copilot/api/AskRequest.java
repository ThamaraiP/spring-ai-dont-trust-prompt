package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record AskRequest(@NotBlank String text, String endpoint) {}
