from datetime import datetime
from pydantic import BaseModel, EmailStr, Field


# 1. Request Body សម្រាប់បង្កើតការទូទាត់ (Checkout Session ឬ PaymentIntent)
class CreatePaymentRequest(BaseModel):
    order_id: str = Field(..., examples=["ORD-2026-0001"])
    customer_email: EmailStr = Field(..., examples=["customer@example.com"])
    amount: float = Field(..., gt=0, description="ចំនួនទឹកប្រាក់ជាដុល្លារ (ឧ. 25.50)", examples=[25.50])
    currency: str = Field(default="usd", examples=["usd"])
    product_name: str = Field(default="Order Payment", examples=["MacBook Pro Sleeve"])


# 2. Response សម្រាប់បង្ហាញព័ត៌មានប្រតិបត្តិការទូទាត់
class PaymentResponse(BaseModel):
    id: str
    order_id: str
    customer_email: str
    amount: float
    currency: str
    status: str
    stripe_payment_intent_id: str | None = None
    stripe_session_id: str | None = None
    checkout_url: str | None = None
    client_secret: str | None = None
    failure_reason: str | None = None
    created_at: datetime

    provider: str = "STRIPE"
    bakong_qr_string: str | None = None
    bakong_md5: str | None = None

    model_config = {"from_attributes": True}