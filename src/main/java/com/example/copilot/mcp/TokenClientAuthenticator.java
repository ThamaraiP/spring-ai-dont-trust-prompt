package com.example.copilot.mcp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("secured")
public class TokenClientAuthenticator implements ClientAuthenticator {

  private final byte[] expected;
  private final byte[] presented;

  public TokenClientAuthenticator(
      @Value("${copilot.mcp.expected-token}") String expected,
      @Value("${copilot.mcp.client-token}") String presented) {
    this.expected = expected.getBytes(StandardCharsets.UTF_8);
    this.presented = presented.getBytes(StandardCharsets.UTF_8);
  }

  @Override
  public boolean authenticated() {
    return expected.length > 0 && MessageDigest.isEqual(expected, presented);
  }
}
