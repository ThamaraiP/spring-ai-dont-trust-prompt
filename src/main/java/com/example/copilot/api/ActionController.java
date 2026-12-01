package com.example.copilot.api;

import com.example.copilot.processor.ActionProcessor;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/actions")
public class ActionController {

  private final ActionProcessor processor;

  public ActionController(ActionProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/requests")
  public ApprovalResponse request(@Valid @RequestBody ActionPayload payload) {
    return new ApprovalResponse(processor.request(payload), "PENDING");
  }

  @PostMapping("/requests/{id}/approve")
  public ResponseEntity<ApprovalResponse> approve(@PathVariable String id) {
    if (processor.approve(id)) {
      return ResponseEntity.ok(new ApprovalResponse(id, "APPROVED"));
    }
    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApprovalResponse(id, "REFUSED"));
  }

  @PostMapping("/execute")
  public ResponseEntity<ExecuteResponse> execute(@Valid @RequestBody ExecuteRequest request) {
    ExecuteResponse response = processor.execute(request);
    HttpStatus status = response.executed() ? HttpStatus.OK : HttpStatus.FORBIDDEN;
    return ResponseEntity.status(status).body(response);
  }
}
