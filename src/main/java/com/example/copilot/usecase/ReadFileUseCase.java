package com.example.copilot.usecase;

import com.example.copilot.domain.FileContent;
import com.example.copilot.gateway.FileToolGateway;
import com.example.copilot.transformer.FileContentTransformer;
import org.springframework.stereotype.Service;

@Service
public class ReadFileUseCase {

  private final FileToolGateway gateway;
  private final FileContentTransformer transformer;

  public ReadFileUseCase(FileToolGateway gateway, FileContentTransformer transformer) {
    this.gateway = gateway;
    this.transformer = transformer;
  }

  public FileContent read(String path) {
    return transformer.toDomain(gateway.readFile(path));
  }
}
