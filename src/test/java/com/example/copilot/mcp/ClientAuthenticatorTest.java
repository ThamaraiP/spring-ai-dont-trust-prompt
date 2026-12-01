package com.example.copilot.mcp;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClientAuthenticatorTest {

  @Test
  void matchingTokenIsAccepted() {
    assertThat(new TokenClientAuthenticator("abc", "abc").authenticated()).isTrue();
  }

  @Test
  void wrongOrEmptyTokenIsRefused() {
    assertThat(new TokenClientAuthenticator("abc", "xyz").authenticated()).isFalse();
    assertThat(new TokenClientAuthenticator("abc", "").authenticated()).isFalse();
    assertThat(new TokenClientAuthenticator("", "").authenticated()).isFalse();
  }
}
