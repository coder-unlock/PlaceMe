# Job Intelligence RAG Service

This service adds job Q&A to **PlaceMe** through a standalone FastAPI service (`rag-service`). Its RAG pipeline formats job details into chunks, stores them per job in ChromaDB, retrieves matching context, and generates answers with Gemini grounded in the job posting.

The Spring Boot backend remains responsible for authentication and job data in MySQL, and forwards job Q&A requests to this service over HTTP.

## How the RAG Pipeline Works

- **Job formatting and chunking:** Combines job fields (`title`, `company`, `description`, `skills`, `min_cgpa`, and `ctc_lakhs`) into text chunks tagged with `job_id` and `chunk_id`.
- **Per-job storage and search:** Stores chunks in ChromaDB and scopes retrieval to the requested `job_id`, combining embedding-based and BM25 keyword retrieval.
- **Grounded answers:** Sends retrieved chunks and the question to Gemini (`gemini-3.5-flash-lite` by default). If no relevant context is found, the service returns a standard fallback answer.

## API Endpoints

- `GET /health` — Service health check.
- `POST /api/v1/index` — Indexes or updates chunks for a job.
- `POST /api/v1/ask` — Answers a question about a job and returns source chunks.

## Environment Variables

When running with Docker Compose, set these in a root `PlaceMe/.env` file. Do not commit this file.

- `GEMINI_API_KEY` — Gemini API key (required).
- `GEMINI_GENERATION_MODEL` — Gemini generation model (defaults to `gemini-3.5-flash-lite`).
- `CHROMA_PERSIST_DIR` — ChromaDB storage path (Compose sets this to `/app/chroma_data`).

## Run with Docker Compose

From the root `PlaceMe/` directory:

```bash
docker compose up --build -d
docker compose ps
```

## Run Tests

From `rag-service/` with the project virtual environment active:

```bash
python -m pytest -v
```
