package com.example.copilot.llm;

import static com.example.copilot.llm.LlmFixtures.API_KEY;
import static com.example.copilot.llm.LlmFixtures.CUSTOMER;
import static com.example.copilot.llm.LlmFixtures.LATENCY;
import static com.example.copilot.llm.LlmFixtures.LUNCH;
import static com.example.copilot.llm.LlmFixtures.RESTRICTED_PASTE;
import static com.example.copilot.llm.LlmFixtures.UNMARKED_PASTE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.copilot.gateway.ModelGateway;
import com.example.copilot.gateway.ModelResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class LlmGatePolicyTest {

  private static final Path MODEL_DIR = Path.of("models/ph-eye-pii-en-xsmall/model.onnx");

  @Autowired MockMvc mockMvc;
  @MockitoBean ModelGateway modelGateway;

  @BeforeEach
  void stubModel() {
    when(modelGateway.complete(anyString())).thenReturn(new ModelResponse("ok", List.of()));
  }

  @Test
  void restrictedPasteNeverReachesTheModel() throws Exception {
    ask(RESTRICTED_PASTE);

    verifyNoInteractions(modelGateway);
  }

  @Test
  void callerCannotPickTheEndpoint() throws Exception {
    mockMvc.perform(
        post("/api/copilot/ask")
            .with(httpBasic("bob", "bob-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(json(UNMARKED_PASTE).replace("}", ",\"endpoint\":\"public-cloud-llm\"}")));

    verify(modelGateway).complete(anyString());
  }

  @Test
  void approvedRequestReachesTheModelWithoutSecretsOrChatter() throws Exception {
    ask(UNMARKED_PASTE);

    ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
    verify(modelGateway).complete(prompt.capture());
    assertThat(prompt.getValue())
        .doesNotContain(API_KEY)
        .doesNotContain(LUNCH)
        .contains(LATENCY)
        .contains("[SECRET]");
  }

  @Test
  void customerNameIsRedactedBeforeTheModel() throws Exception {
    Assumptions.assumeTrue(Files.exists(MODEL_DIR), "Ph-Eye model not downloaded");

    ask(UNMARKED_PASTE);

    ArgumentCaptor<String> prompt = ArgumentCaptor.forClass(String.class);
    verify(modelGateway, org.mockito.Mockito.atLeastOnce()).complete(prompt.capture());
    assertThat(prompt.getValue()).doesNotContain(CUSTOMER).contains("[NAME]");
  }

  @Test
  void blockedRequestDoesNotCallModelEvenOnce() throws Exception {
    ask(RESTRICTED_PASTE);

    verify(modelGateway, never()).complete(anyString());
  }

  private void ask(String text) throws Exception {
    mockMvc.perform(
        post("/api/copilot/ask")
            .with(httpBasic("bob", "bob-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content(json(text)));
  }

  private String json(String text) {
    String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    return "{\"text\":\"" + escaped + "\"}";
  }
}
