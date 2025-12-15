
# Demo Embeddings – Semantic Search with Spring Boot, PostgreSQL & Ollama

This project is a **demo application** showcasing how to build **semantic search** using **vector embeddings** with:

- **Spring Boot**
- **PostgreSQL + pgvector**
- **Flyway**
- **Ollama (local or remote)**
- **JPA Specifications (classic filters + semantic search)**

The goal is to demonstrate how traditional filters (category, active, dates, etc.) can coexist with **semantic similarity search** powered by embeddings.

---

## 🚀 Features

- CRUD for Products
- Semantic search using vector embeddings (pgvector)
- Traditional filtering using JPA Specifications
- Pagination support
- Async embedding generation
- Flyway database migrations
- Docker Compose ready (App + Postgres + Ollama)
- Demo data population using FakeStore API

---

## 🧠 How Semantic Search Works

1. Product descriptions are converted into embeddings using **Ollama**
2. Embeddings are stored in PostgreSQL using **pgvector**
3. Search text is embedded at query time
4. PostgreSQL orders results by vector similarity (`<->` operator)
5. Result IDs are then filtered using classic JPA Specifications

This keeps:
- **Correct semantic ranking**
- **Full compatibility with existing filters**

---

## 🏗️ Tech Stack

| Component | Technology |
|--------|-----------|
| Backend | Spring Boot 3 |
| Language | Java 21 |
| Database | PostgreSQL + pgvector |
| Migrations | Flyway |
| AI | Ollama |
| HTTP Client | WebClient |
| Containers | Docker & Docker Compose |

---

## 📦 Project Structure

```
├── controller
├── service
├── persistence
│   ├── entity
│   ├── repository
│   └── specification
├── model
├── config
├── db/migration
└── docker-compose.yml
```

---

## 🐳 Running with Docker

### 1. Requirements

- Docker
- Docker Compose

### 2. Start everything

```bash
docker compose up --build
```

This will start:
- PostgreSQL
- Ollama
- Spring Boot application

Ollama will automatically download the embedding model:
```
nomic-embed-text
```

---

## ⚙️ Environment Variables

| Variable | Description | Default |
|-------|------------|--------|
| POSTGRES_HOST | Database host | postgres |
| POSTGRES_PORT | Database port | 5432 |
| POSTGRES_USER | DB user | postgres |
| POSTGRES_PASSWORD | DB password | password |
| OLLAMA_BASE_URL | Ollama URL | http://ollama:11434 |
| OLLAMA_MODEL | Embedding model | nomic-embed-text |
| OLLAMA_API_KEY | Optional (remote Ollama) | null |

---

## 🧪 Populate Demo Data

The project includes a demo endpoint that fetches products from **FakeStore API** and stores them locally.

This allows anyone to quickly test semantic search without manual data entry.

Example:
```http
POST /products/populate
```

---

## 🔍 Search API

### Traditional Search
Supports:
- name
- category
- active
- createdAt / updatedAt
- pagination
- sorting

### Semantic Search
```json
{
  "description": "forest bicycle",
  "isSemanticSearch": true,
  "page": 0,
  "size": 10
}
```

Results are ordered by semantic similarity.

---

## 🧠 Why Not Pure JPA Specifications for Embeddings?

JPA Specifications **cannot express vector similarity operators** like `<->`.

This project solves it by:
1. Running a native semantic query first
2. Extracting ordered IDs
3. Applying Specifications on top of those IDs

This preserves:
- Ranking accuracy
- Clean architecture
- Existing filtering logic

---

## ⚠️ Important Notes

- Embeddings are generated **asynchronously**
- Immediately after creation, embeddings may still be processing
- Designed for **demo & educational purposes**, not production-scale

---

## 🎯 Purpose of This Project

This project exists to:
- Learn how vector databases work
- Combine classic SQL filtering with semantic search
- Explore pgvector with Spring Boot
- Provide a clean reference architecture for embeddings

---

## 📜 License

MIT – feel free to use, modify, and experiment.

---

## 🙌 Author

Built as an experimental demo to explore **AI-powered search in Java ecosystems**.
