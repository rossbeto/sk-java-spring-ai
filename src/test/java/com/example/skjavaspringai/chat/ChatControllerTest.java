package com.example.skjavaspringai.chat;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.skjavaspringai.RecordedModelTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.profiles.active=test")
@AutoConfigureMockMvc
@Import(RecordedModelTestBase.Fakes.class)
class ChatControllerTest extends RecordedModelTestBase {

  @Autowired MockMvc mvc;

  @Test
  void aReply() throws Exception {
    answer("/v1/messages", "reply");
    mvc.perform(
            post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\": \"Hi\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.reply").value("Hello! How can I help?"));
  }

  @Test
  void aStructuredSummary() throws Exception {
    answer("/v1/messages", "summary");
    mvc.perform(
            post("/api/v1/chat/summary")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\": \"My parcel is late\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.priority").value("HIGH"));
  }

  @Test
  void validation() throws Exception {
    mvc.perform(
            post("/api/v1/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"message\": \"\"}"))
        .andExpect(status().isBadRequest());
  }
}
