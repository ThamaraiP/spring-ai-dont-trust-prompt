package com.example.copilot.api;

import jakarta.validation.constraints.NotBlank;
import java.util.Map;

public record ActionPayload(
    @NotBlank String type, @NotBlank String target, Map<String, String> arguments) {}
