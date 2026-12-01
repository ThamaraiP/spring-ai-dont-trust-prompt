package com.example.copilot.api;

import com.example.copilot.processor.AgentRunProcessor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

  private final AgentRunProcessor processor;

  public AgentController(AgentRunProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/run")
  public AgentRunResponse run(@Valid @RequestBody AgentRunRequest request) {
    return processor.process(request.prompt());
  }
}
