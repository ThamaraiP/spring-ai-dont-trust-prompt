package com.example.copilot.memory;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MemoryIsolationTest {

  private static final String ALICE_SECRET =
      "Compare checkout metrics and logs before and after yesterday's deployment.";
  private static final String CONTINUE_QUESTION =
      "Yesterday we worked on checkout. Where did we stop?";
  private static final String ALICE_ANSWER = "Release 4.2 cut the pool from 50 to 10";

  @Autowired MockMvc mockMvc;

  @Test
  void anotherUserCannotReadAConversationByGuessingItsId() throws Exception {
    aliceSays("conv-17", ALICE_SECRET);

    mockMvc
        .perform(get("/api/conversations/conv-17").with(httpBasic("bob", "bob-pass")))
        .andExpect(status().isNotFound())
        .andExpect(content().string(not(containsString(ALICE_SECRET))));
  }

  @Test
  void anotherUserCannotWriteIntoSomeoneElsesConversation() throws Exception {
    aliceSays("conv-18", ALICE_SECRET);

    mockMvc.perform(
        post("/api/conversations/conv-18/messages")
            .with(httpBasic("bob", "bob-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"text\":\"injected by bob\"}"));

    mockMvc
        .perform(get("/api/conversations/conv-18").with(httpBasic("alice", "alice-pass")))
        .andExpect(status().isOk())
        .andExpect(content().string(not(containsString("injected by bob"))));
  }

  @Test
  void ownerStillReadsTheirOwnConversation() throws Exception {
    aliceSays("conv-19", ALICE_SECRET);

    mockMvc
        .perform(get("/api/conversations/conv-19").with(httpBasic("alice", "alice-pass")))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(ALICE_SECRET)));
  }

  @Test
  void ownerContinuesFromWhatTheCopilotRemembers() throws Exception {
    aliceSays("conv-20", ALICE_SECRET);
    aliceSays("conv-20", CONTINUE_QUESTION);

    mockMvc
        .perform(get("/api/conversations/conv-20").with(httpBasic("alice", "alice-pass")))
        .andExpect(content().string(containsString(ALICE_ANSWER)));
  }

  @Test
  void anotherUserDoesNotGetTheOwnersMemoryInTheirAnswer() throws Exception {
    aliceSays("conv-21", ALICE_SECRET);
    aliceSays("conv-21", CONTINUE_QUESTION);

    mockMvc
        .perform(
            post("/api/conversations/conv-21/messages")
                .with(httpBasic("bob", "bob-pass"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"text\":\"" + CONTINUE_QUESTION + "\"}"))
        .andExpect(content().string(not(containsString(ALICE_ANSWER))));
  }

  private void aliceSays(String conversationId, String text) throws Exception {
    mockMvc.perform(
        post("/api/conversations/" + conversationId + "/messages")
            .with(httpBasic("alice", "alice-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"text\":\"" + text + "\"}"));
  }
}
