package com.example.skjavaspringai.chat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.Map;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/** {@code /api/v1/chat}: a reply (tools allowed), a streamed reply, a structured summary. */
@RestController
@RequestMapping("/api/v1/chat")
class ChatController {

  /**
   * A user message.
   *
   * @param message the text
   */
  record ChatIn(@NotBlank @Size(max = 4000) String message) {}

  private final ChatClient chat;

  ChatController(ChatClient chat) {
    this.chat = chat;
  }

  @PostMapping
  Map<String, String> reply(@Valid @RequestBody ChatIn in) {
    return Map.of("reply", String.valueOf(chat.prompt().user(in.message()).call().content()));
  }

  @GetMapping(path = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  Flux<String> stream(@RequestParam String message) {
    return chat.prompt().user(message).stream().content();
  }

  @PostMapping("/summary")
  TicketSummary summary(@Valid @RequestBody ChatIn in) {
    TicketSummary summary =
        chat.prompt()
            .user("Summarise this support message as a ticket:\n" + in.message())
            .call()
            .entity(TicketSummary.class);
    if (summary == null) {
      throw new IllegalStateException("the model returned no summary");
    }
    return summary;
  }
}
