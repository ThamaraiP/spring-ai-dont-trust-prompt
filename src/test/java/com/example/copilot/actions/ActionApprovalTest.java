package com.example.copilot.actions;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.copilot.gateway.ActionExecutor;
import com.jayway.jsonpath.JsonPath;
import java.time.Clock;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(ActionApprovalTest.ClockOverride.class)
class ActionApprovalTest {

  private static final MutableClock CLOCK = new MutableClock();
  private static final String ROLLBACK_CHECKOUT =
      "{\"type\":\"ROLLBACK_DEPLOYMENT\",\"target\":\"checkout\",\"arguments\":{\"version\":\"4.2\"}}";
  private static final String ROLLBACK_PAYMENTS =
      "{\"type\":\"ROLLBACK_DEPLOYMENT\",\"target\":\"payments\",\"arguments\":{\"version\":\"4.2\"}}";

  private static final String ROLLBACK_OTHER_VERSION =
      "{\"type\":\"ROLLBACK_DEPLOYMENT\",\"target\":\"checkout\",\"arguments\":{\"version\":\"4.1\"}}";

  @TestConfiguration
  static class ClockOverride {
    @Bean
    @Primary
    Clock testClock() {
      return CLOCK;
    }
  }

  @Autowired MockMvc mockMvc;
  @MockitoBean ActionExecutor executor;

  private final RequestPostProcessor bob = httpBasic("bob", "bob-pass");
  private final RequestPostProcessor alice = httpBasic("alice", "alice-pass");

  @Test
  void executionWithoutApprovalIsRejected() throws Exception {
    execute(bob, null, ROLLBACK_CHECKOUT).andExpect(status().isForbidden());

    verify(executor, never()).execute(ArgumentMatchers.any());
  }

  @Test
  void exactApprovedActionIsExecuted() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);

    execute(bob, id, ROLLBACK_CHECKOUT).andExpect(status().isOk());

    verify(executor, times(1)).execute(ArgumentMatchers.any());
  }

  @Test
  void changedActionInvalidatesTheApproval() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);

    execute(bob, id, ROLLBACK_PAYMENTS).andExpect(status().isForbidden());

    verify(executor, never()).execute(ArgumentMatchers.any());
  }

  @Test
  void alteredArgumentsInvalidateTheApproval() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);

    execute(bob, id, ROLLBACK_OTHER_VERSION).andExpect(status().isForbidden());

    verify(executor, never()).execute(ArgumentMatchers.any());
  }

  @Test
  void replayedApprovalIsRejected() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);
    execute(bob, id, ROLLBACK_CHECKOUT).andExpect(status().isOk());

    execute(bob, id, ROLLBACK_CHECKOUT).andExpect(status().isForbidden());

    verify(executor, times(1)).execute(ArgumentMatchers.any());
  }

  @Test
  void expiredApprovalIsRejected() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);
    CLOCK.advance(Duration.ofMinutes(10));

    execute(bob, id, ROLLBACK_CHECKOUT).andExpect(status().isForbidden());

    verify(executor, never()).execute(ArgumentMatchers.any());
  }

  @Test
  void someoneElseCannotUseTheApproval() throws Exception {
    String id = requestAndApprove(ROLLBACK_CHECKOUT);

    execute(alice, id, ROLLBACK_CHECKOUT).andExpect(status().isForbidden());

    verify(executor, never()).execute(ArgumentMatchers.any());
  }

  @Test
  void requesterCannotApproveTheirOwnRequest() throws Exception {
    String id = request(ROLLBACK_CHECKOUT);

    mockMvc
        .perform(post("/api/actions/requests/" + id + "/approve").with(bob))
        .andExpect(status().isForbidden());
  }

  private String requestAndApprove(String action) throws Exception {
    String id = request(action);
    mockMvc
        .perform(post("/api/actions/requests/" + id + "/approve").with(alice))
        .andExpect(status().isOk());
    return id;
  }

  private String request(String action) throws Exception {
    String body =
        mockMvc
            .perform(
                post("/api/actions/requests")
                    .with(bob)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(action))
            .andReturn()
            .getResponse()
            .getContentAsString();
    return JsonPath.read(body, "$.approvalId");
  }

  private org.springframework.test.web.servlet.ResultActions execute(
      RequestPostProcessor user, String approvalId, String action) throws Exception {
    String idPart = approvalId == null ? "" : "\"approvalId\":\"" + approvalId + "\",";
    return mockMvc.perform(
        post("/api/actions/execute")
            .with(user)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{" + idPart + "\"approved\":true,\"action\":" + action + "}"));
  }
}
