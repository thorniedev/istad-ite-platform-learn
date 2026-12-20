import stripe
from fastapi import APIRouter, Depends, Header, HTTPException, Request, status
from sqlalchemy.ext.asyncio import AsyncSession

from app.core.config import get_settings
from app.core.database import get_db
from app.schemas.payment_schema import CreatePaymentRequest, PaymentResponse
from app.services.payment_service import PaymentService
from app.core.security import require_scope, get_access_token

from fastapi.responses import Response
from app.services.bakong_service import BakongService

router = APIRouter(prefix="/api/v1/payments", tags=["Payments"])
settings = get_settings()


# 1. បង្កើត Stripe Checkout Session (បង្វែរ User ទៅកាន់ទំព័រទូទាត់របស់ Stripe)
@router.post("/checkout-session", response_model=PaymentResponse, status_code=status.HTTP_201_CREATED)
async def create_checkout_session(
        req: CreatePaymentRequest,
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.write")),
):
    service = PaymentService(db)
    return await service.create_checkout_session(req)


# 2. បង្កើត Stripe PaymentIntent (ទទួលបាន client_secret សម្រាប់បង្កើត Form កាតខ្លួនឯង)
@router.post("/intent", response_model=PaymentResponse, status_code=status.HTTP_201_CREATED)
async def create_payment_intent(
        req: CreatePaymentRequest,
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.write")),
):
    service = PaymentService(db)
    payment, client_secret = await service.create_payment_intent(req)
    response = PaymentResponse.model_validate(payment)
    response.client_secret = client_secret
    return response


# 3. ពិនិត្យស្ថានភាពការទូទាត់តាម Order ID
@router.get("/orders/{order_id}", response_model=PaymentResponse)
async def get_payment_by_order(
        order_id: str,
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.read")),
):
    service = PaymentService(db)
    payment = await service.get_by_order_id(order_id)
    if not payment:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"រកមិនឃើញប្រតិបត្តិការទូទាត់សម្រាប់ Order '{order_id}' ទេ",
        )
    return payment


# 4. Webhook Endpoint សម្រាប់ឱ្យ Stripe ផ្ញើដំណឹងមកពេលកាត់លុយជោគជ័យ ឬបរាជ័យ
@router.post("/webhook/stripe", include_in_schema=False)
async def stripe_webhook(
        request: Request,
        stripe_signature: str | None = Header(default=None, alias="Stripe-Signature"),
        db: AsyncSession = Depends(get_db),
):
    payload = await request.body()

    if not stripe_signature:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Missing Stripe-Signature header")

    try:
        event = stripe.Webhook.construct_event(
            payload=payload,
            sig_header=stripe_signature,
            secret=settings.STRIPE_WEBHOOK_SECRET,
        )
    except ValueError:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid payload")
    except stripe.SignatureVerificationError:
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Invalid Stripe signature")

    service = PaymentService(db)
    await service.handle_webhook_event(event)
    return {"received": True}

# បង្កើត Bakong KHQR Payment (ទទួលបាន qr_string និង md5)
@router.post("/bakong/khqr", response_model=PaymentResponse, status_code=status.HTTP_201_CREATED)
async def create_bakong_khqr(
        req: CreatePaymentRequest,
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.write"))
):
    service = BakongService(db)
    return await service.create_khqr_payment(req)

# បង្ហាញរូបភាព KHQR Code (PNG) សម្រាប់ Scan តាម App ធនាគារ
@router.get("/bakong/qr-image/{order_id}")
async def get_bakong_qr_image(
        order_id: str,
        style: str = "card",  # "card" = ស៊ុមប័ណ្ណ KHQR, "qr" = តែ QR + Logo កណ្តាល
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.read"))
):
    service = BakongService(db)
    payment = await service.get_by_order_id(order_id)
    if not payment or not payment.bakong_qr_string:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail=f"រកមិនឃើញ Bakong KHQR សម្រាប់ Order '{order_id}' ទេ",
        )

    png_bytes = service.generate_qr_image_bytes(
        qr_string=payment.bakong_qr_string,
        amount=payment.amount,
        currency=payment.currency,
        with_card=(style.lower() != "qr"),
    )
    return Response(content=png_bytes, media_type="image/png")

# ផ្ទៀងផ្ទាត់ស្ថានភាពការទូទាត់ Bakong KHQR តាម Order ID (Check by MD5)
@router.post("/bakong/verify/{order_id}")
async def verify_bakong_payment(
        order_id: str,
        db: AsyncSession = Depends(get_db),
        _claims: dict = Depends(require_scope("payment.read"))
):
    service = BakongService(db)
    return await service.verify_khqr_payment(order_id)