package com.example.copilot.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

record SearchLogsArgs(
    @NotBlank @Pattern(regexp = "[a-z][a-z0-9-]{1,30}") String service,
    @NotBlank @Pattern(regexp = "[A-Za-z0-9 _.-]{1,100}") String query) {}
