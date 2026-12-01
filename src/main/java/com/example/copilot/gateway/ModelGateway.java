package com.example.copilot.gateway;

public interface ModelGateway {

  ModelResponse complete(String prompt);
}
