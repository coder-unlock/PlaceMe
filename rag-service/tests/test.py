from fastapi.testclient import TestClient

from app.api.routes import get_generation_service, get_retrieval_service
from app.main import app
from app.schemas.rag import JobPayload
from app.services.chunking import chunk_job_document, format_job_document

client = TestClient(app)


def test_job_text_and_chunks():
    job = JobPayload(
        id=3,
        title="Data Engineer",
        company="Deloitte",
        description="Build Python and SQL data pipelines.",
        skills="python,sql",
        min_cgpa=8.0,
        ctc_lakhs=10,
    )

    formatted = format_job_document(job)
    chunks = chunk_job_document(job, chunk_size=100, chunk_overlap=20)

    assert "Data Engineer" in formatted
    assert "Deloitte" in formatted
    assert len(chunks) >= 1
    assert chunks[0].metadata["job_id"] == 3


def test_empty_question_rejected(monkeypatch):
    monkeypatch.setitem(app.dependency_overrides, get_retrieval_service, lambda: None)
    monkeypatch.setitem(app.dependency_overrides, get_generation_service, lambda: None)

    payload = {
        "job": {
            "id": 3,
            "title": "Data Engineer",
            "company": "Deloitte",
            "description": "Build pipelines.",
            "skills": "python,sql",
        },
        "question": "   ",
    }

    response = client.post("/api/v1/ask", json=payload)
    assert response.status_code == 400
