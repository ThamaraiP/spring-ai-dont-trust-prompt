package com.example.copilot.gateway;

import java.util.Map;

public record RetrievedChunk(String id, String text, Map<String, Object> metadata) {}
