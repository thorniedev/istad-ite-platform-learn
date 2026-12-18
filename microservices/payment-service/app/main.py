from contextlib import asynccontextmanager
from fastapi import FastAPI

from app.core.config import get_settings
from app.core.database import Base, engine
from app.models import payment_model  # noqa: F401 (ត្រូវ Import ដើម្បីឱ្យ SQLAlchemy ស្គាល់ Model)
from app.routers.payment_router import router as payment_router

settings = get_settings()


@asynccontextmanager
async def lifespan(app: FastAPI):
    # បង្កើត Table ក្នុង Database ដោយស្វ័យប្រវត្តិពេលចាប់ផ្តើម
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield

app = FastAPI(title=settings.APP_NAME, lifespan=lifespan)

@app.get("/health", tags=["Health"])
async def health_check():
    return {"status": "UP", "service": settings.APP_NAME}

app.include_router(payment_router)