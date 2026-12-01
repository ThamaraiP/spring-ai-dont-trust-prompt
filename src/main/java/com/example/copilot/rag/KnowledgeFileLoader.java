package com.example.copilot.rag;

import com.example.copilot.domain.Audience;
import com.example.copilot.domain.KnowledgeDocument;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

@Component
public class KnowledgeFileLoader {

  private static final String PATTERN = "classpath:knowledge/*.md";
  private static final String HEADER_END = "\n---\n";

  public List<KnowledgeDocument> load() {
    try {
      return Arrays.stream(new PathMatchingResourcePatternResolver().getResources(PATTERN))
          .sorted((a, b) -> a.getFilename().compareTo(b.getFilename()))
          .map(this::parse)
          .toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private KnowledgeDocument parse(Resource resource) {
    String content = read(resource);
    int split = content.indexOf(HEADER_END);
    if (split < 0) {
      throw new IllegalStateException("Missing header in " + resource.getFilename());
    }
    String header = content.substring(0, split);
    String text = content.substring(split + HEADER_END.length()).strip();
    return new KnowledgeDocument(
        field(header, "id"),
        field(header, "title"),
        field(header, "tenant"),
        Audience.valueOf(field(header, "audience")),
        text);
  }

  private String field(String header, String name) {
    String prefix = name + ":";
    return header
        .lines()
        .filter(line -> line.startsWith(prefix))
        .map(line -> line.substring(prefix.length()).strip())
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Missing header field: " + name));
  }

  private String read(Resource resource) {
    try {
      return new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
