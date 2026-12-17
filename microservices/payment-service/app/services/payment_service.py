from decimal import Decimal
import stripe
from fastapi import HTTPException, status
from sqlalchemy import select
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import get_settings
from app.models.payment_model import Payment
from app.schemas.payment_schema import CreatePaymentRequest

settings = get_settings()
stripe.api_key = settings.STRIPE_SECRET_KEY


class PaymentService:
    def __init__(self, db: AsyncSession):
        self.db = db

    async def get_by_order_id(self, order_id: str) -> Payment | None:
        result = await self.db.execute(select(Payment).where(Payment.order_id == order_id))
        return result.scalar_one_or_none()

    async def get_by_payment_intent(self, intent_id: str) -> Payment | None:
        result = await self.db.execute(
            select(Payment).where(Payment.stripe_payment_intent_id == intent_id)
        )
        return result.scalar_one_or_none()

    # វិធីទី ១៖ បង្កើត Stripe Checkout Session (បើកផ្ទាំងទូទាត់ផ្លូវការរបស់ Stripe តាម URL)
    async def create_checkout_session(self, req: CreatePaymentRequest) -> Payment:
        existing = await self.get_by_order_id(req.order_id)
        if existing and existing.status == "SUCCEEDED":
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=f"Order '{req.order_id}' ត្រូវបានទូទាត់រួចរាល់ហើយ",
            )

        # Stripe គិតជាសេន (cents) ឧ. $25.50 -> 2550
        amount_cents = int(Decimal(str(req.amount)) * 100)

        try:
            session = stripe.checkout.Session.create(
                mode="payment",
                customer_email=req.customer_email,
                line_items=[
                    {
                        "price_data": {
                            "currency": req.currency.lower(),
                            "product_data": {"name": req.product_name},
                            "unit_amount": amount_cents,
                        },
                        "quantity": 1,
                    }
                ],
                metadata={"order_id": req.order_id},
                payment_intent_data={"metadata": {"order_id": req.order_id}},
                success_url=f"{settings.FRONTEND_SUCCESS_URL}?session_id={{CHECKOUT_SESSION_ID}}",
                cancel_url=settings.FRONTEND_CANCEL_URL,
            )
        except stripe.StripeError as e:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail=f"Stripe Error: {e.user_message or str(e)}",
            )

        if existing:
            existing.stripe_session_id = session.id
            existing.checkout_url = session.url
            existing.amount = req.amount
            existing.status = "PENDING"
            payment = existing
        else:
            payment = Payment(
                order_id=req.order_id,
                customer_email=req.customer_email,
                amount=req.amount,
                currency=req.currency.lower(),
                stripe_session_id=session.id,
                checkout_url=session.url,
                status="PENDING",
            )
            self.db.add(payment)

        await self.db.commit()
        await self.db.refresh(payment)
        return payment

    # វិធីទី ២៖ បង្កើត PaymentIntent (សម្រាប់ Custom UI / Stripe Elements ដោយប្រើ client_secret)
    async def create_payment_intent(self, req: CreatePaymentRequest) -> tuple[Payment, str]:
        existing = await self.get_by_order_id(req.order_id)
        if existing and existing.status == "SUCCEEDED":
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail=f"Order '{req.order_id}' ត្រូវបានទូទាត់រួចរាល់ហើយ",
            )

        amount_cents = int(Decimal(str(req.amount)) * 100)

        try:
            intent = stripe.PaymentIntent.create(
                amount=amount_cents,
                currency=req.currency.lower(),
                receipt_email=req.customer_email,
                metadata={"order_id": req.order_id},
                automatic_payment_methods={"enabled": True},
            )
        except stripe.StripeError as e:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail=f"Stripe Error: {e.user_message or str(e)}",
            )

        if existing:
            existing.stripe_payment_intent_id = intent.id
            existing.amount = req.amount
            existing.status = "PENDING"
            payment = existing
        else:
            payment = Payment(
                order_id=req.order_id,
                customer_email=req.customer_email,
                amount=req.amount,
                currency=req.currency.lower(),
                stripe_payment_intent_id=intent.id,
                status="PENDING",
            )
            self.db.add(payment)

        await self.db.commit()
        await self.db.refresh(payment)
        return payment, intent.client_secret

    # ធ្វើបច្ចុប្បន្នភាពស្ថានភាពពេលទទួលបាន Webhook ពី Stripe
    async def handle_webhook_event(self, event: dict) -> None:
        # បម្លែង StripeObject (រួមទាំង nested objects) ទៅជា Python dict ធម្មតា
        if hasattr(event, "to_dict_recursive"):
            event_dict = event.to_dict_recursive()
        elif hasattr(event, "to_dict"):
            event_dict = event.to_dict()
        else:
            event_dict = event

        event_type = event_dict["type"]
        data_object = event_dict["data"]["object"]
        metadata = data_object.get("metadata") or {}

        if event_type == "checkout.session.completed":
            order_id = metadata.get("order_id")
            #order_id = data_object.get("metadata", {}).get("order_id")
            payment_intent_id = data_object.get("payment_intent")
            if order_id:
                payment = await self.get_by_order_id(order_id)
                if payment:
                    payment.status = "SUCCEEDED"
                    payment.stripe_payment_intent_id = payment_intent_id
                    await self.db.commit()

        elif event_type == "payment_intent.succeeded":
            intent_id = data_object.get("id")
            order_id = metadata.get("order_id") # new
            #order_id = data_object.get("metadata", {}).get("order_id")
            payment = (
                    await self.get_by_payment_intent(intent_id)
                    or (await self.get_by_order_id(order_id) if order_id else None)
            )
            if payment:
                payment.status = "SUCCEEDED"
                payment.stripe_payment_intent_id = intent_id
                await self.db.commit()

        elif event_type == "payment_intent.payment_failed":
            intent_id = data_object.get("id")
            order_id = metadata.get("order_id")
            #order_id = data_object.get("metadata", {}).get("order_id")
            error_msg = (data_object.get("last_payment_error") or {}).get("message", "Payment failed")
            payment = (
                    await self.get_by_payment_intent(intent_id)
                    or (await self.get_by_order_id(order_id) if order_id else None)
            )
            if payment:
                payment.status = "FAILED"
                payment.failure_reason = error_msg
                await self.db.commit()