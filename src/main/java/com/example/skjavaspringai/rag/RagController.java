package com.example.skjavaspringai.rag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** {@code /api/v1/rag}: add documents to the vector store, ask with retrieved context. */
@RestController
@RequestMapping("/api/v1/rag")
class RagController {

  /**
   * A document to index.
   *
   * @param title title
   * @param text text
   */
  record DocIn(@NotBlank String title, @NotBlank String text) {}

  /**
   * A question.
   *
   * @param question the question
   */
  record AskIn(@NotBlank String question) {}

  private final ChatClient chat;
  private final VectorStore store;

  RagController(ChatClient chat, VectorStore store) {
    this.chat = chat;
    this.store = store;
  }

  @PostMapping("/documents")
  Map<String, Integer> add(@Valid @RequestBody DocIn in) {
    List<Document> chunks =
        TokenTextSplitter.builder()
            .build()
            .apply(List.of(new Document(in.text(), Map.of("title", in.title()))));
    store.add(chunks);
    return Map.of("chunks", chunks.size());
  }

  @PostMapping("/ask")
  Map<String, String> ask(@Valid @RequestBody AskIn in) {
    String answer =
        chat.prompt()
            .advisors(QuestionAnswerAdvisor.builder(store).build())
            .user(in.question())
            .call()
            .content();
    return Map.of("answer", String.valueOf(answer));
  }
}
