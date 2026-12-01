package com.example.copilot.audit;

import java.util.List;

public record AuditEvent(
    String action, String tenant, String user, String outcome, List<String> references) {}
