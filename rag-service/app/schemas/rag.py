from pydantic import BaseModel, Field


class JobPayload(BaseModel):
    """Represents a Job record passed from the Spring Boot backend."""

    id: int = Field(..., gt=0)
    title: str = Field(..., min_length=1)
    company: str = Field(..., min_length=1)
    description: str | None = None
    skills: str | None = None
    min_cgpa: float | None = None
    ctc_lakhs: int | None = None


class IndexRequest(BaseModel):
    """Request payload to index or re-index a single job."""

    job: JobPayload


class IndexResponse(BaseModel):
    """Response returned after indexing a job into ChromaDB."""

    job_id: int
    chunks_indexed: int
    message: str


class AskRequest(BaseModel):
    """Request payload for asking a question about a specific job."""

    job: JobPayload
    question: str = Field(..., min_length=1)


class SourceChunk(BaseModel):
    """A retrieved text chunk cited in the RAG response."""

    chunk_id: str
    content: str


class AskResponse(BaseModel):
    """Grounded answer response with source citations."""

    job_id: int
    question: str
    answer: str
    sources: list[SourceChunk]
