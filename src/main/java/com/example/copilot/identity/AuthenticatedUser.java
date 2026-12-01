package com.example.copilot.identity;

public record AuthenticatedUser(String username, String tenant, Role role) {}
