package com.example.copilot.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record ExecuteRequest(
    String approvalId, Boolean approved, @NotNull @Valid ActionPayload action) {}
