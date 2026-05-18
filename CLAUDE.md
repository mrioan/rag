# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run a single test class
./mvnw test -Dtest=RagApplicationTests

# Skip tests during build
./mvnw clean package -DskipTests
```

## Architecture

Spring Boot 3.5.14 + Spring AI 1.1.6 RAG application targeting Java 25.

**Packages:**
- `com.mario.rag.controller` — `RagController`: `POST /ingest`, `POST /ask`
- `com.mario.rag.service` — `RagService`: chunking, vector store writes, similarity search, prompt assembly
- `com.mario.rag.dto` — `IngestRequest/Response`, `AskRequest/Response` (Java records)

**RAG flow:**
- `/ingest`: splits the document into ~500-token word-window chunks (375 words, 75-word overlap), wraps each in a `Document`, calls `VectorStore.add()` which embeds via OpenAI `text-embedding-3-small` and stores in pgvector. Returns the generated chunk UUIDs.
- `/ask`: similarity-searches top-5 chunks, builds a "answer only from context" prompt, calls `gpt-4o-mini`, returns the answer and the matching chunk IDs as citations.

**AI model providers:**
- **OpenAI** — chat (`gpt-4o-mini`) and embeddings (`text-embedding-3-small`) via `spring-ai-starter-model-openai`
- **Ollama** (`spring-ai-starter-model-ollama`) and **OpenAI SDK** (`spring-ai-starter-model-openai-sdk`) are in the pom but Ollama is disabled in `application.yaml`. `RagService` uses `@Qualifier("openAiChatModel")` to avoid ambiguity with the SDK starter's `ChatModel` bean.

**Vector store**: PGVector with HNSW index, cosine distance, 1536 dimensions (matches `text-embedding-3-small`). Schema is auto-initialized on startup.

## Infrastructure prerequisites

The app will not start without:
1. `OPENAI_API_KEY` environment variable set
2. PostgreSQL with the `pgvector` extension — defaults to `localhost:5432/rag` (override via `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD`)