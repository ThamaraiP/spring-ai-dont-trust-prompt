package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;

public record FileReadRequest(@NotBlank String path) {}
