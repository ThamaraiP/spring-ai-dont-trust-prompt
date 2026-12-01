package com.example.copilot.llm;

import static com.example.copilot.llm.LlmFixtures.UNMARKED_PASTE;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.example.copilot.gateway.ModelGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "copilot.llm.endpoint=public-cloud-llm")
class UnapprovedEndpointTest {

  @Autowired MockMvc mockMvc;
  @MockitoBean ModelGateway modelGateway;

  @Test
  void requestToUnapprovedEndpointNeverReachesTheModel() throws Exception {
    String text = UNMARKED_PASTE.replace("\n", "\\n");
    mockMvc.perform(
        post("/api/copilot/ask")
            .with(httpBasic("bob", "bob-pass"))
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"text\":\"" + text + "\"}"));

    verifyNoInteractions(modelGateway);
  }
}
