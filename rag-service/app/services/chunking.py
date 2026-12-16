from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter
from app.schemas.rag import JobPayload


def format_job_document(job: JobPayload) -> str:
    """Combine structured Job fields into a unified, readable text document."""
    lines = [
        f"Job Title: {job.title.strip()}",
        f"Company: {job.company.strip()}",
    ]

    if job.skills and job.skills.strip():
        lines.append(f"Required Skills: {job.skills.strip()}")
    if job.min_cgpa is not None:
        lines.append(f"Minimum CGPA: {job.min_cgpa}")
    if job.ctc_lakhs is not None:
        lines.append(f"CTC (Lakhs): {job.ctc_lakhs}")

    description = (job.description or "").strip()
    if description:
        lines.append(f"Job Description:\n{description}")

    return "\n".join(lines)


def chunk_job_document(
    job: JobPayload,
    chunk_size: int = 400,
    chunk_overlap: int = 80,
) -> list[Document]:
    """Format a JobPayload and split it into LangChain Document chunks with metadata."""
    full_text = format_job_document(job)
    if not full_text.strip():
        return []

    splitter = RecursiveCharacterTextSplitter(
        chunk_size=chunk_size,
        chunk_overlap=chunk_overlap,
        separators=["\n\n", "\n", ". ", " ", ""],
    )
    raw_chunks = splitter.split_text(full_text)

    return [
        Document(
            page_content=chunk_text,
            metadata={
                "job_id": job.id,
                "chunk_id": f"job_{job.id}_chunk_{idx}",
                "chunk_index": idx,
                "company": job.company.strip(),
                "title": job.title.strip(),
            },
        )
        for idx, chunk_text in enumerate(raw_chunks)
    ]
