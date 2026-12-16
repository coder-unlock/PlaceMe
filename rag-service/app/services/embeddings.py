from langchain_core.embeddings import Embeddings
from langchain_google_genai import GoogleGenerativeAIEmbeddings
from app.config import Settings, get_settings


def get_embedding_model(settings: Settings | None = None) -> Embeddings:
    """Create a configured LangChain GoogleGenerativeAIEmbeddings instance."""
    cfg = settings or get_settings()
    if not cfg.gemini_api_key:
        raise ValueError("GEMINI_API_KEY is not set. Configure it in your environment or .env file.")

    model_name = cfg.gemini_embedding_model
    if not model_name.startswith("models/"):
        model_name = f"models/{model_name}"

    return GoogleGenerativeAIEmbeddings(
        model=model_name,
        google_api_key=cfg.gemini_api_key,
    )
