from langchain.retrievers import EnsembleRetriever
from langchain_chroma import Chroma
from langchain_community.retrievers import BM25Retriever
from langchain_core.documents import Document
from langchain_core.embeddings import Embeddings


class JobVectorStore:
    """Stores and searches job description chunks using Hybrid Search (Semantic + BM25)."""

    def __init__(self, embedding_function: Embeddings, persist_directory: str = "./chroma_data"):
        self.store = Chroma(
            collection_name="placeme_jobs",
            embedding_function=embedding_function,
            persist_directory=persist_directory,
        )

    def has_job(self, job_id: int) -> bool:
        """Check if chunks for this job_id already exist in ChromaDB."""
        result = self.store.get(where={"job_id": job_id}, limit=1)
        return len(result["ids"]) > 0

    def upsert_job_chunks(self, job_id: int, chunks: list[Document]) -> int:
        """Delete old chunks for this job_id and insert the new chunks."""
        self.store.delete(where={"job_id": job_id})
        if not chunks:
            return 0

        chunk_ids = [doc.metadata["chunk_id"] for doc in chunks]
        self.store.add_documents(documents=chunks, ids=chunk_ids)
        return len(chunks)

    def _get_job_documents(self, job_id: int) -> list[Document]:
        """Fetch all stored Document chunks for a specific job_id to build BM25."""
        raw = self.store.get(where={"job_id": job_id})
        documents = raw.get("documents") or []
        metadatas = raw.get("metadatas") or []

        return [
            Document(page_content=text, metadata=meta or {})
            for text, meta in zip(documents, metadatas)
        ]

    def search_job_chunks(self, job_id: int, query: str, k: int = 3) -> list[Document]:
        """Run Hybrid Search (50% Vector Similarity + 50% BM25 Keyword) for job_id only."""
        job_docs = self._get_job_documents(job_id)
        if not job_docs:
            return []

        # If the job only has <= k chunks, return all of them directly
        if len(job_docs) <= k:
            return job_docs

        # 1. Keyword retriever (BM25) scoped to this job's chunks
        bm25_retriever = BM25Retriever.from_documents(job_docs)
        bm25_retriever.k = k

        # 2. Semantic vector retriever (ChromaDB) filtered by job_id
        vector_retriever = self.store.as_retriever(
            search_kwargs={"k": k, "filter": {"job_id": job_id}}
        )

        # 3. Combine both with Reciprocal Rank Fusion
        hybrid_retriever = EnsembleRetriever(
            retrievers=[vector_retriever, bm25_retriever],
            weights=[0.5, 0.5],
        )

        results = hybrid_retriever.invoke(query)
        return results[:k]
