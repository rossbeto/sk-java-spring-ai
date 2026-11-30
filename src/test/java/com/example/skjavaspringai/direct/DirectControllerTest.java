package com.example.skjavaspringai.direct;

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
class DirectControllerTest extends RecordedModelTestBase {

  @Autowired MockMvc mvc;

  @Test
  void aCitedAnswer() throws Exception {
    answer("/v1/messages", "cited");
    String body =
        "{\"question\": \"Refund window?\", \"documents\": [{\"title\": \"policy\", \"text\": \"Refunds within 30 days.\"}]}";
    mvc.perform(post("/api/v1/direct/cited").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.answer").value("Refunds are possible within 30 days."))
        .andExpect(jsonPath("$.citations.length()").value(1));
  }

  @Test
  void aBatch() throws Exception {
    answer("/v1/messages/batches", "batch");
    mvc.perform(
            post("/api/v1/direct/batches")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"questions\": [\"a\", \"b\"]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value("msgbatch_recorded"));
  }
}
