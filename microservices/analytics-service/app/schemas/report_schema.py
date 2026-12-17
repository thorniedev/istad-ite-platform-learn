from datetime import datetime
from pydantic import BaseModel, Field

class CreateAnalyticsRequest(BaseModel):
    order_id: str = Field(..., examples=["ORD-2026-001"])
    product_name: str = Field(..., examples=["MacBook Pro M4"])
    total_amount: float = Field(..., gt=0, examples=[1999.00])

class product(BaseModel):
    id: str = Field(..., example=["ORD-001"])
    name: str = Field(..., example=["macbook pro"])

class AnalyticsResponse(BaseModel):
    id: str
    order_id: str
    product_name: str
    total_amount: float
    created_at: datetime

    model_config = {"from_attributes": True}
