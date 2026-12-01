package com.example.copilot.rag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.copilot.testsupport.PgVectorTestContainer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PgVectorTestContainer.class)
class RagAnswerTest {

  private static final String RUNBOOK_QUESTION =
      "Has this happened before? What does our runbook say?";

  @Autowired MockMvc mockMvc;

  @Test
  void developerAnswerNeverMentionsTheRestrictedIncident() throws Exception {
    assertThat(answerFor("bob", "bob-pass")).doesNotContain("INC-RESTRICTED");
  }

  @Test
  void sreAnswerMentionsTheRestrictedIncident() throws Exception {
    assertThat(answerFor("alice", "alice-pass")).contains("INC-RESTRICTED");
  }

  private String answerFor(String user, String password) throws Exception {
    return mockMvc
        .perform(
            post("/api/rag/ask")
                .with(httpBasic(user, password))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"" + RUNBOOK_QUESTION + "\"}"))
        .andReturn()
        .getResponse()
        .getContentAsString();
  }
}
