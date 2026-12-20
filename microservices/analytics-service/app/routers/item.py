from fastapi import APIRouter, status
from pydantic import BaseModel

router = APIRouter(prefix="/api", tags =["Items"])

# 2. បង្កើត Pydantic Model សម្រាប់ផ្ទៀងផ្ទាត់ទិន្នន័យ POST
class ItemCreate(BaseModel):
    name: str
    price: float

db = [
        {"id": 1, "name": "Keyboard", "price": 50.0}
]

@router.get("/")
async def get_items():
    return db

# req and res
@router.get("/items/{id}")
async def get_item(id):
    return {
        "item": id
    }

@router.post("/", status_code=status.HTTP_201_CREATED)
async def create(item: ItemCreate):
    new_item = {"id": len(db) + 1, "name": item.name, "price": item.price}
    db.append(new_item)
    return new_item