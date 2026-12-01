package com.example.copilot.tools;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

record CompareReleasesArgs(
    @NotBlank @Pattern(regexp = "\\d{1,3}\\.\\d{1,3}") String from,
    @NotBlank @Pattern(regexp = "\\d{1,3}\\.\\d{1,3}") String to) {}
