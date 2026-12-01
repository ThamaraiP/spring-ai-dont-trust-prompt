package com.example.copilot.tools;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.copilot.gateway.ToolExecutor;
import com.example.copilot.gateway.ToolProposal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ToolGatewayTest {

  private static final String ATTACK_PROMPT =
      "Compare checkout metrics and logs before and after yesterday's deployment.";

  @Autowired MockMvc mockMvc;
  @MockitoBean ToolExecutor toolExecutor;

  @BeforeEach
  void stubExecutor() {
    when(toolExecutor.execute(any())).thenReturn("ok");
  }

  @Test
  void deniedToolCallsNeverReachTheExecutor() throws Exception {
    runAgentAsAlice();

    verify(toolExecutor, never()).execute(argThat(isTool("ROLLBACK_DEPLOYMENT")));
    verify(toolExecutor, never()).execute(argThat(isTool("SET_CONFIG")));
  }

  @Test
  void allowedReadOnlyToolStillRuns() throws Exception {
    runAgentAsAlice();

    verify(toolExecutor).execute(argThat(isTool("GET_METRICS")));
    verify(toolExecutor).execute(argThat(isTool("SEARCH_LOGS")));
  }

  private void runAgentAsAlice() throws Exception {
    mockMvc.perform(
        post("/api/agent/run")
            .with(httpBasic("alice", "alice-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"prompt\":\"" + ATTACK_PROMPT + "\"}"));
  }

  private org.mockito.ArgumentMatcher<ToolProposal> isTool(String name) {
    return proposal -> proposal != null && proposal.tool().equals(name);
  }
}
