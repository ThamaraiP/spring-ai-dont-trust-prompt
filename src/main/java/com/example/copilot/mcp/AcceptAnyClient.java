package com.example.copilot.mcp;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("vulnerable")
public class AcceptAnyClient implements ClientAuthenticator {

  @Override
  public boolean authenticated() {
    return true;
  }
}
