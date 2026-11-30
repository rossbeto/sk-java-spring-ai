-- Spring AI's PGVector table (initialize-schema is off: the schema is a reviewed migration).
CREATE EXTENSION IF NOT EXISTS vector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE TABLE vector_store (
    id        UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    content   TEXT,
    metadata  JSON,
    embedding VECTOR(384)
);
CREATE INDEX vector_store_embedding_hnsw ON vector_store USING hnsw (embedding vector_cosine_ops);
