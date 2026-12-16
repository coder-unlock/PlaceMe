from langchain_core.documents import Document
from app.config import Settings, get_settings
from app.schemas.rag import JobPayload
from app.services.chunking import chunk_job_document
from app.vectorstore.chroma_db import JobVectorStore


class JobRetrievalService:
    """Handles indexing jobs into ChromaDB and retrieving relevant chunks for a question."""

    def __init__(self, vector_store: JobVectorStore, settings: Settings | None = None):
        self.vector_store = vector_store
        self.settings = settings or get_settings()

    def index_job(self, job: JobPayload) -> int:
        """Chunk a job description and upsert its chunks into the vector store."""
        chunks = chunk_job_document(
            job=job,
            chunk_size=self.settings.chunk_size,
            chunk_overlap=self.settings.chunk_overlap,
        )
        return self.vector_store.upsert_job_chunks(job.id, chunks)

    def retrieve_context(self, job: JobPayload, question: str) -> list[Document]:
        """Ensure the job is indexed, then retrieve the top-k matching chunks."""
        if not self.vector_store.has_job(job.id):
            self.index_job(job)

        return self.vector_store.search_job_chunks(
            job_id=job.id,
            query=question,
            k=self.settings.top_k_results,
        )
