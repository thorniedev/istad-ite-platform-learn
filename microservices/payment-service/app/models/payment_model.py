import uuid
from datetime import datetime, timezone
from sqlalchemy import DateTime, Numeric, String, Text, func
from sqlalchemy.orm import Mapped, mapped_column
from app.core.database import Base


class Payment(Base):
    __tablename__ = "payments"

    id: Mapped[str] = mapped_column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    order_id: Mapped[str] = mapped_column(String(100), unique=True, index=True, nullable=False)
    customer_email: Mapped[str] = mapped_column(String(255), nullable=False)
    amount: Mapped[float] = mapped_column(Numeric(10, 2), nullable=False)
    currency: Mapped[str] = mapped_column(String(10), default="usd", nullable=False)

    # Stripe identifiers
    stripe_payment_intent_id: Mapped[str | None] = mapped_column(String(255), unique=True, nullable=True)
    stripe_session_id: Mapped[str | None] = mapped_column(String(255), unique=True, nullable=True)
    checkout_url: Mapped[str | None] = mapped_column(String(1000), nullable=True)

    # Status: PENDING | SUCCEEDED | FAILED
    status: Mapped[str] = mapped_column(String(30), default="PENDING", nullable=False)
    failure_reason: Mapped[str | None] = mapped_column(String(500), nullable=True)

    created_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True), default=lambda: datetime.now(timezone.utc)
    )
    updated_at: Mapped[datetime] = mapped_column(
        DateTime(timezone=True),
        default=lambda: datetime.now(timezone.utc),
        onupdate=lambda: datetime.now(timezone.utc),
    )

    # បន្ថែម ៣ Columns នេះសម្រាប់ Multi-Provider (Stripe + Bakong)
    provider: Mapped[str] = mapped_column(String(20), default="STRIPE", nullable=False)
    bakong_qr_string: Mapped[str | None] = mapped_column(Text, nullable=True)
    bakong_md5: Mapped[str | None] = mapped_column(String(64), index=True, nullable=True)