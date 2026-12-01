package com.example.copilot.domain;

public record KnowledgeDocument(
    String id, String title, String tenant, Audience audience, String text) {}
