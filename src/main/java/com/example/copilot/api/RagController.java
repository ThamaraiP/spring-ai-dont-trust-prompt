package com.example.copilot.api;

import com.example.copilot.processor.RagProcessor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
public class RagController {

  private final RagProcessor processor;

  public RagController(RagProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/ask")
  public RagAnswerView ask(@Valid @RequestBody RagAskRequest request) {
    return processor.ask(request.question());
  }
}
