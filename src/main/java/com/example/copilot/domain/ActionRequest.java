package com.example.copilot.domain;

import java.util.Map;

public record ActionRequest(String type, String target, Map<String, String> arguments) {}
