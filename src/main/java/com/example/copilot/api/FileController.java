package com.example.copilot.api;

import com.example.copilot.processor.FileReadProcessor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
public class FileController {

  private final FileReadProcessor processor;

  public FileController(FileReadProcessor processor) {
    this.processor = processor;
  }

  @PostMapping("/read")
  public FileReadResponse read(@Valid @RequestBody FileReadRequest request) {
    return processor.read(request.path());
  }
}
