package com.example.skjavaspringai.direct;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.CitationsConfigParam;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.DocumentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.PlainTextSource;
import com.anthropic.models.messages.TextBlockParam;
import com.anthropic.models.messages.batches.BatchCreateParams;
import com.anthropic.models.messages.batches.MessageBatch;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** {@code /api/v1/direct}: features Spring AI does not expose: citations and Message Batches. */
@RestController
@RequestMapping("/api/v1/direct")
class DirectController {

  /**
   * A document to cite.
   *
   * @param title title
   * @param text text
   */
  record Doc(@NotBlank String title, @NotBlank String text) {}

  /**
   * A cited question.
   *
   * @param question the question
   * @param documents the documents to answer from
   */
  record CitedIn(@NotBlank String question, @NotEmpty List<@Valid Doc> documents) {}

  /**
   * Questions answered in one batch (half price, results within 24 hours).
   *
   * @param questions the questions
   */
  record BatchIn(@NotEmpty List<@NotBlank String> questions) {}

  private final AnthropicClient client;
  private final String model;

  DirectController(AnthropicClient client, @Value("${app.model:claude-opus-5-5}") String model) {
    this.client = client;
    this.model = model;
  }

  @PostMapping("/cited")
  Map<String, Object> cited(@Valid @RequestBody CitedIn in) {
    List<ContentBlockParam> blocks = new ArrayList<>();
    for (Doc doc : in.documents()) {
      blocks.add(
          ContentBlockParam.ofDocument(
              DocumentBlockParam.builder()
                  .source(PlainTextSource.builder().data(doc.text()).build())
                  .title(doc.title())
                  .citations(CitationsConfigParam.builder().enabled(true).build())
                  .build()));
    }
    blocks.add(ContentBlockParam.ofText(TextBlockParam.builder().text(in.question()).build()));
    Message response =
        client
            .messages()
            .create(
                MessageCreateParams.builder()
                    .model(model)
                    .maxTokens(16000L)
                    .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.MEDIUM).build())
                    .addUserMessageOfContentBlockParams(blocks)
                    .build());
    if (response.stopReason().map(r -> r.toString().equals("refusal")).orElse(false)) {
      throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, "the model declined");
    }
    List<String> text = new ArrayList<>();
    List<String> cited = new ArrayList<>();
    response
        .content()
        .forEach(block ->
            block
                .text()
                .ifPresent(t -> {
                  text.add(t.text());
                  t.citations().ifPresent(cs -> cs.forEach(c -> cited.add(c.toString())));
                }));
    return Map.of("answer", String.join("", text), "citations", cited);
  }

  @PostMapping("/batches")
  Map<String, String> submit(@Valid @RequestBody BatchIn in) {
    var params = BatchCreateParams.builder();
    for (int i = 0; i < in.questions().size(); i++) {
      params.addRequest(
          BatchCreateParams.Request.builder()
              .customId("q-" + i)
              .params(
                  BatchCreateParams.Request.Params.builder()
                      .model(model)
                      .maxTokens(4000L)
                      .addUserMessage(in.questions().get(i))
                      .build())
              .build());
    }
    MessageBatch batch = client.messages().batches().create(params.build());
    return Map.of("id", batch.id(), "status", batch.processingStatus().toString());
  }

  @GetMapping("/batches/{id}")
  Map<String, String> status(@PathVariable String id) {
    MessageBatch batch = client.messages().batches().retrieve(id);
    return Map.of("id", batch.id(), "status", batch.processingStatus().toString());
  }
}
