from functools import lru_cache
from fastapi import APIRouter, Depends, HTTPException
from app.config import get_settings
from app.schemas.rag import (
    AskRequest,
    AskResponse,
    IndexRequest,
    IndexResponse,
    SourceChunk,
)
from app.services.embeddings import get_embedding_model
from app.services.generation import AnswerGenerationService, get_chat_model
from app.services.retrieval import JobRetrievalService
from app.vectorstore.chroma_db import JobVectorStore

router = APIRouter()


@lru_cache
def get_retrieval_service() -> JobRetrievalService:
    settings = get_settings()
    embeddings = get_embedding_model(settings)
    vector_store = JobVectorStore(
        embedding_function=embeddings,
        persist_directory=settings.chroma_persist_dir,
    )
    return JobRetrievalService(vector_store=vector_store, settings=settings)


@lru_cache
def get_generation_service() -> AnswerGenerationService:
    settings = get_settings()
    llm = get_chat_model(settings)
    return AnswerGenerationService(llm=llm)


@router.get("/health")
def health_check() -> dict[str, str]:
    """Liveness endpoint for Docker healthchecks."""
    return {"status": "ok", "service": "placeme-rag"}


@router.post("/api/v1/index", response_model=IndexResponse)
def index_job(
    request: IndexRequest,
    retrieval: JobRetrievalService = Depends(get_retrieval_service),
) -> IndexResponse:
    """Chunk, embed, and store a job description in ChromaDB."""
    try:
        count = retrieval.index_job(request.job)
        return IndexResponse(
            job_id=request.job.id,
            chunks_indexed=count,
            message=f"Indexed {count} chunk(s) for job {request.job.id}",
        )
    except ValueError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc


@router.post("/api/v1/ask", response_model=AskResponse)
def ask_job_question(
    request: AskRequest,
    retrieval: JobRetrievalService = Depends(get_retrieval_service),
    generation: AnswerGenerationService = Depends(get_generation_service),
) -> AskResponse:
    """Retrieve relevant job chunks and generate a strictly grounded answer."""
    question = request.question.strip()
    if not question:
        raise HTTPException(status_code=400, detail="Question cannot be empty.")

    try:
        chunks = retrieval.retrieve_context(job=request.job, question=question)
        answer = generation.generate_answer(question=question, chunks=chunks)
    except ValueError as exc:
        raise HTTPException(status_code=500, detail=str(exc)) from exc

    sources = [
        SourceChunk(
            chunk_id=str(doc.metadata.get("chunk_id", f"job_{request.job.id}_chunk_{i}")),
            content=doc.page_content,
        )
        for i, doc in enumerate(chunks)
    ]

    return AskResponse(
        job_id=request.job.id,
        question=question,
        answer=answer,
        sources=sources,
    )
