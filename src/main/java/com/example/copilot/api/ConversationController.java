package com.example.copilot.api;

import com.example.copilot.processor.ConversationProcessor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/conversations")
@Validated
public class ConversationController {

  private static final String ID_PATTERN = "[A-Za-z0-9-]{1,64}";

  private final ConversationProcessor processor;

  public ConversationController(ConversationProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/{id}/messages")
  public List<MessageView> say(
      @PathVariable @Pattern(regexp = ID_PATTERN) String id,
      @Valid @RequestBody SayRequest request) {
    return processor.say(id, request.text());
  }

  @GetMapping("/{id}")
  public List<MessageView> read(@PathVariable @Pattern(regexp = ID_PATTERN) String id) {
    return processor.read(id);
  }
}
