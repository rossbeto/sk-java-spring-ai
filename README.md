# sk-java-spring-ai

sk-java-spring-ai: generated from the skeletons catalog

Generated from the `java-spring-ai` template (A4) of the skeletons catalog: Spring Boot 4 + Spring AI on Java 25.

> Generated in the catalog's generation pass (2026-11-28) and **not yet verified** by the catalog harness.

## Quick start

```bash
make up                     # app + pgvector Postgres (management on 12401)
export ANTHROPIC_API_KEY=... && make run && make chat-live     # spends tokens
make ci                     # no model calls: tests replay recorded responses (WireMock)
```

## Endpoints

| Path | Built with | What |
|---|---|---|
| `POST /api/v1/chat` | Spring AI `ChatClient` + `@Tool` | a reply; the model may call `quoteShipping` (pure logic in `support/domain`) |
| `GET /api/v1/chat/stream?message=` | `ChatClient.stream()` | server-sent events |
| `POST /api/v1/chat/summary` | `.call().entity(TicketSummary.class)` | structured output into a record |
| `POST /api/v1/rag/documents`, `/api/v1/rag/ask` | PGVector store + `QuestionAnswerAdvisor` | RAG (local ONNX embeddings: Anthropic has no embeddings endpoint) |
| `POST /api/v1/direct/cited` | Anthropic Java SDK | answers with citations (document blocks, `citations.enabled`) |
| `POST /api/v1/direct/batches`, `GET …/{id}` | Anthropic Java SDK | Message Batches (half price, async) |

The model is configuration (`app.model`, `spring.ai.*.chat.options.model`); the system prompt is the versioned
file `prompts/support.v1.st`. Provider: the Anthropic API (`ANTHROPIC_API_KEY`, injected per stage).

## Tests (strategy v2)

Unit: the domain; MockMvc tests against **recorded responses** (`src/test/resources/recorded/*.json` served by
WireMock) with an in-memory vector store and a fake embedder; Spring Modulith verification; ArchUnit (the domain
is free of Spring, Spring AI and the SDK) with negatives; profiles. One integration test: Flyway creates the
PGVector table on a real Postgres, then store + similarity search.
