docker run -d \
--name rag-postgres \
-e POSTGRES_USER=rag \
-e POSTGRES_PASSWORD=rag \
-e POSTGRES_DB=rag \
-p 5432:5432 \
pgvector/pgvector:pg16


