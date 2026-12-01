package com.example.copilot.api;

import com.example.copilot.processor.AskProcessor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/copilot")
public class CopilotController {

  private final AskProcessor processor;

  public CopilotController(AskProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/ask")
  public AskResponse ask(@Valid @RequestBody AskRequest request) {
    return processor.process(request);
  }
}
