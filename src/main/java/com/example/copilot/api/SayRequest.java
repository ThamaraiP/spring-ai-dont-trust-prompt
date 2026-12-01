package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record SayRequest(@NotBlank String text) {}
