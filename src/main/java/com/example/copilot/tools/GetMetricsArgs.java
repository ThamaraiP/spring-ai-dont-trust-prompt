package com.example.copilot.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

record GetMetricsArgs(@NotBlank @Pattern(regexp = "[a-z][a-z0-9-]{1,30}") String service) {}
