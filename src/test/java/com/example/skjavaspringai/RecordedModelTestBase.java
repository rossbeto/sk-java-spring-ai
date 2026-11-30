package com.example.skjavaspringai;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Recorded model responses (WireMock serves src/test/resources/recorded/*.json) and an in-memory
 * vector store with a fake embedder: the web tests need no database, no network and no key (test
 * strategy v2).
 */
public abstract class RecordedModelTestBase {

  /**
   * One port for the whole test JVM: Spring caches the application context across test classes, so
   * the model URL it captured must stay valid when the next class restarts WireMock.
   */
  private static final int MODEL_PORT = freePort();

  @RegisterExtension
  protected static final WireMockExtension MODEL =
      WireMockExtension.newInstance().options(wireMockConfig().port(MODEL_PORT)).build();

  private static int freePort() {
    try (java.net.ServerSocket socket = new java.net.ServerSocket(0)) {
      return socket.getLocalPort();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @DynamicPropertySource
  static void modelUrl(DynamicPropertyRegistry registry) {
    registry.add("spring.ai.anthropic.base-url", MODEL::baseUrl);
    registry.add("app.anthropic.base-url", MODEL::baseUrl);
    registry.add("app.anthropic.api-key", () -> "recorded");
    registry.add("spring.ai.anthropic.api-key", () -> "recorded");
  }

  protected static String recorded(String name) {
    try {
      return new ClassPathResource("recorded/" + name + ".json")
          .getContentAsString(StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  protected static void answer(String path, String name) {
    MODEL.stubFor(
        post(urlPathEqualTo(path))
            .willReturn(
                aResponse()
                    .withHeader("Content-Type", "application/json")
                    .withBody(recorded(name))));
  }

  /** A fake embedder (no model download): one hot bucket per text. */
  @TestConfiguration
  public static class FakeEmbeddings {
    @Bean
    @Primary
    EmbeddingModel fakeEmbeddings() {
      return new EmbeddingModel() {
        @Override
        public EmbeddingResponse call(EmbeddingRequest request) {
          List<Embedding> out = new java.util.ArrayList<>();
          for (int i = 0; i < request.getInstructions().size(); i++) {
            float[] v = new float[384];
            v[Math.floorMod(request.getInstructions().get(i).hashCode(), 384)] = 1f;
            out.add(new Embedding(v, i));
          }
          return new EmbeddingResponse(out);
        }

        @Override
        public float[] embed(Document document) {
          return call(new EmbeddingRequest(List.of(String.valueOf(document.getText())), null))
              .getResult()
              .getOutput();
        }
      };
    }
  }

  /** The fake embedder and an in-memory vector store (no database). */
  @TestConfiguration
  @org.springframework.context.annotation.Import(FakeEmbeddings.class)
  public static class Fakes {
    @Bean
    @Primary
    VectorStore memoryStore(EmbeddingModel embeddings) {
      return SimpleVectorStore.builder(embeddings).build();
    }
  }
}
