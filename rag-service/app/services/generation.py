from langchain_core.documents import Document
from langchain_core.language_models.chat_models import BaseChatModel
from langchain_core.output_parsers import StrOutputParser
from langchain_core.prompts import ChatPromptTemplate
from langchain_google_genai import ChatGoogleGenerativeAI
from app.config import Settings, get_settings

FALLBACK_ANSWER = "I couldn't find sufficient information about this in the job description."

SYSTEM_PROMPT = """You are a helpful placement assistant for PlaceMe.
Answer the user's question using ONLY the provided job description context below.

Strict rules:
1. Do NOT invent, assume, or extrapolate skills, CGPA requirements, salaries, company policies, or benefits that are not explicitly stated in the context.
2. If the context does not contain enough information to answer the question, respond with this exact sentence:
"I couldn't find sufficient information about this in the job description."
3. Keep the answer clear, accurate, and concise."""

USER_PROMPT = """Context from the job description:
{context}

Question: {question}"""


def get_chat_model(settings: Settings | None = None) -> BaseChatModel:
    """Create a configured ChatGoogleGenerativeAI instance."""
    cfg = settings or get_settings()
    if not cfg.gemini_api_key:
        raise ValueError("GEMINI_API_KEY is not set. Configure it in your environment or .env file.")

    return ChatGoogleGenerativeAI(
        model=cfg.gemini_generation_model,
        google_api_key=cfg.gemini_api_key,
        temperature=0,
    )


class AnswerGenerationService:
    """Generates grounded answers from retrieved job description chunks using LangChain."""

    def __init__(self, llm: BaseChatModel):
        self.prompt = ChatPromptTemplate.from_messages([
            ("system", SYSTEM_PROMPT),
            ("human", USER_PROMPT),
        ])
        self.chain = self.prompt | llm | StrOutputParser()

    def generate_answer(self, question: str, chunks: list[Document]) -> str:
        """Build a context block from retrieved chunks and invoke the LangChain chain."""
        if not chunks:
            return FALLBACK_ANSWER

        context_blocks = [
            f"[{doc.metadata.get('chunk_id', 'chunk')}]\n{doc.page_content}"
            for doc in chunks
        ]
        context_text = "\n\n---\n\n".join(context_blocks)

        answer = self.chain.invoke({
            "context": context_text,
            "question": question.strip(),
        })
        return answer.strip() or FALLBACK_ANSWER
