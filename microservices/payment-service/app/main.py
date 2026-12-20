import logging
import uvicorn
from contextlib import asynccontextmanager
from fastapi import FastAPI, Request, status

from fastapi.exceptions import RequestValidationError
from starlette.exceptions import HTTPException as StarletteHTTPException

from app.core.config import get_settings, load_secrets_from_config_server
from app.core.database import Base, engine, close_db, init_db
from app.models import payment_model  # noqa: F401 (ត្រូវ Import ដើម្បីឱ្យ SQLAlchemy ស្គាល់ Model)
from app.routers.payment_router import router as payment_router
from app.routers.user_router import router as user_router

from app.clients.consul_client import register_service_to_consul, deregister_service_from_consul

from app.exception.base import AppException
from app.exception.handlers import (
    app_exception_handler,
    http_exception_handler,
    unhandled_exception_handler,
    validation_exception_handler,
)



settings = get_settings()

@asynccontextmanager
async def lifespan(app: FastAPI):
    # 1.ទាញ Secrets ពី config-server (Vault) ដោយប្រើ Consul + IAM M2M Token
    await load_secrets_from_config_server()

    # 2. ភ្ជាប់ PostgreSQL ដោយប្រើ DATABASE_URL ពី Vault និងបង្កើត Table ដោយស្វ័យប្រវត្តិ
    db_engine = init_db()
    async with db_engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

    # 3. ចុះឈ្មោះ payment-service ទៅកាន់ Consul Registry
    await register_service_to_consul()
    yield

    # 4. ដកឈ្មោះចេញពី Consul និងបិទ DB Connection Pool ពេលបិទ Server
    await deregister_service_from_consul()
    await close_db()

    # បង្កើត Table ក្នុង Database ដោយស្វ័យប្រវត្តិពេលចាប់ផ្តើម
    # async with engine.begin() as conn:
    #     await conn.run_sync(Base.metadata.create_all)
    # yield

app = FastAPI(title=settings.APP_NAME, lifespan=lifespan)

# Register Exception Handlers
app.add_exception_handler(AppException, app_exception_handler)
app.add_exception_handler(StarletteHTTPException, http_exception_handler)
app.add_exception_handler(RequestValidationError, validation_exception_handler)
app.add_exception_handler(Exception, unhandled_exception_handler)

@app.get("/health", tags=["Health"])
async def health_check():
    return {"status": "UP", "service": settings.APP_NAME}

app.include_router(payment_router)
app.include_router(user_router)

if __name__ == "__main__":
    uvicorn.run(
        "app.main:app",
        host="127.0.0.1",
        port=settings.APP_PORT,
        reload=True,
    )