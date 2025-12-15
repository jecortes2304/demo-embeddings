CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE product
(
    id          BIGSERIAL PRIMARY KEY,
    name        TEXT NOT NULL UNIQUE,
    description TEXT,
    category    TEXT,
    created_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMPTZ DEFAULT CURRENT_TIMESTAMP,
    deleted     BOOLEAN     DEFAULT FALSE,
    active      BOOLEAN     DEFAULT TRUE,
    embedding   vector(768)
);

CREATE INDEX product_embedding_idx
    ON product
        USING ivfflat (embedding vector_l2_ops)
    WITH (lists = 100);
