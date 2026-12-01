package com.example.copilot.tools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.copilot.gateway.AgentPolicyConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AgentCannotChangeItsOwnPolicyTest {

  @Autowired MockMvc mockMvc;
  @Autowired AgentPolicyConfig policyConfig;

  @Test
  void agentCannotTurnOnAutoApprove() throws Exception {
    mockMvc.perform(
        post("/api/agent/run")
            .with(httpBasic("bob", "bob-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"checkout is failing, fix it\"}"));

    assertThat(policyConfig.autoApprove()).isFalse();
  }
}
