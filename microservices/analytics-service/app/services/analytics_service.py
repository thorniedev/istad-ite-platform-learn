import asyncio
from fastapi import Depends
from sqlalchemy.ext.asyncio import AsyncSession
from sqlalchemy import select
from app.core.database import get_db
from app.models.report_model import SalesAnalytics
from app.schemas.report_schema import CreateAnalyticsRequest
from app.core.config import Settings, get_settings

class AnalyticsService:
    def __init__(
            self,
            settings: Settings = Depends(get_settings),
            db: AsyncSession = Depends(get_db) # Inject AsyncSession ចូល Service
    ):
        self.settings = settings
        self.db = db

    async def create_record(self, req: CreateAnalyticsRequest) -> SalesAnalytics:
        new_record = SalesAnalytics(
            order_id=req.order_id,
            product_name=req.product_name,
            total_amount=req.total_amount
        )
        self.db.add(new_record)
        await self.db.commit()
        await self.db.refresh(new_record)
        return new_record

    async def get_all_records(self) -> list[SalesAnalytics]:
        result = await self.db.execute(select(SalesAnalytics).order_by(SalesAnalytics.created_at.desc()))
        return list(result.scalars().all())

    async def get_dashboard_summary(self) -> dict:
        # ការងារ Asynchronous (Non-blocking)
        await asyncio.sleep(0.1)
        return {
            "service": self.settings.APP_NAME,
            "environment": self.settings.ENVIRONMENT,
            "total_orders": 120,
            "total_revenue": 4500.50
        }