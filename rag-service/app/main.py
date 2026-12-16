from fastapi import FastAPI
from app.api.routes import router

app = FastAPI(
    title="PlaceMe Job Description Intelligence Service",
    description="Internal RAG microservice for grounded Q&A over PlaceMe job descriptions.",
    version="1.0.0",
)

app.include_router(router)
