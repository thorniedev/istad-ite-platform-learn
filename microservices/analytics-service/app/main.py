from contextlib import asynccontextmanager
from app.core.database import engine, Base
from app.models import report_model  # Import ដើម្បីឱ្យ SQLAlchemy ស្គាល់ Model
from fastapi import FastAPI
from app.core.config import load_config_from_consul
from app.clients.consul_client import register_service_to_consul, deregister_service_from_consul
from app.routers.analytics_router import router as analytics_router
from app.routers.item import router as item
from pydantic import BaseModel
from fastapi import APIRouter, HTTPException, Request
from fastapi.responses import JSONResponse

# router = APIRouter(prefix="/api/items", tags=["Items"])

class ItemCreate(BaseModel):
    name: str
    price: float

# List of Dictionaries
fake_db = [
              {"id": 1, "name": "MacBook Pro M4", "price": 1999.0},
              {"id": 2, "name": "Mechanical Keyboard", "price": 85.0},
              {"id": 3, "name": "Wireless Mouse", "price": 29.99},
              {"id": 4, "name": "27-inch 4K Monitor", "price": 350.0},
              {"id": 5, "name": "USB-C Docking Station", "price": 120.0},
    ]

@asynccontextmanager
async def lifespan(app: FastAPI):
    # 1. ទាញ Config ពី Consul KV
    await load_config_from_consul()

    # 2. បង្កើត Table ក្នុង Database ដោយស្វ័យប្រវត្តិ
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)

    # 3. ចុះឈ្មោះក្នុង Consul Service Discovery
    await register_service_to_consul()
    yield

    # 4. ដកឈ្មោះចេញពី Consul ពេលបិទ App
    await deregister_service_from_consul()

    # បង្កើត Table ក្នុង Database ដោយស្វ័យប្រវត្តិ (ដូច spring.jpa.hibernate.ddl-auto=update)
    async with engine.begin() as conn:
        await conn.run_sync(Base.metadata.create_all)
    yield

app = FastAPI(title="ISTAD Analytics Service", lifespan=lifespan)


class TestExecption(Exception):
    pass


@app.get("/health", tags=["Health"])
async def health():
    return {"status": "UP"}

@app.get("/{item_id}")
async def get_item_by_id(item_id: int):
    for item in fake_db:
        if item["id"] == item_id:
            return item

    # for item in fake_db:
    #     if item["id"] == item_id:
    #         return item

    raise TestExecption(404, "not found item")

    # raise HTTPException(
    #     status_code=404,
    #     detail=f"Item with ID {item_id} not found",
    # )

@app.exception_handler(TestExecption)
async def test_exception_handler(
    request: Request,
    exc: TestExecption
):
    return JSONResponse(
        status_code=404,
        content={"message": str(exc)}
    )



# ==========
@app.get("/test")
async def get_item():
    return fake_db
@app.post("/")
async def create(item: ItemCreate ):
    new_item = {"id": len(fake_db)+1, "name": item.name, "price": item.price}
    fake_db.append(new_item)
    return new_item

# @app.get("/items/{item_id}")
# async def read_item(item_id):
#     return {"item_id": item_id}



app.include_router(analytics_router)
app.include_router(item)