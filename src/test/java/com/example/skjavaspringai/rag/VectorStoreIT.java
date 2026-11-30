package com.example.skjavaspringai.rag;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.skjavaspringai.RecordedModelTestBase;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * The one integration test (strategy v2): Flyway creates the PGVector table on a real Postgres;
 * store + search.
 */
@SpringBootTest(
    properties = {
      "spring.profiles.active=local",
      "spring.ai.vectorstore.pgvector.initialize-schema=false"
    })
@Testcontainers
@Import(RecordedModelTestBase.FakeEmbeddings.class)
class VectorStoreIT {

  @Container @ServiceConnection
  static final PostgreSQLContainer POSTGRES =
      new PostgreSQLContainer(
          DockerImageName.parse("pgvector/pgvector:pg18").asCompatibleSubstituteFor("postgres"));

  @Autowired VectorStore store;

  @Test
  void storeAndSearch() {
    store.add(List.of(new Document("Refunds within 30 days.", Map.of("title", "policy"))));
    var hits =
        store.similaritySearch(
            SearchRequest.builder().query("Refunds within 30 days.").topK(1).build());
    assertThat(hits).isNotEmpty();
  }
}
