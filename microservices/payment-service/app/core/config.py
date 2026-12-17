from functools import lru_cache
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    APP_NAME: str = "Stripe Payment API"
    DATABASE_URL: str = "postgresql+asyncpg://iteuser:qwerqwer@localhost:9543/payment_db"

    STRIPE_SECRET_KEY: str = ""
    STRIPE_WEBHOOK_SECRET: str = ""
    FRONTEND_SUCCESS_URL: str = "http://localhost:3000/payment/success"
    FRONTEND_CANCEL_URL: str = "http://localhost:3000/payment/cancel"

    # Bakong KHQR Settings
    BAKONG_API_URL: str = "https://api-bakong.nbc.gov.kh/v1"
    BAKONG_API_TOKEN: str = ""
    BAKONG_ACCOUNT_ID: str = "chanthon_kim@aclb"
    BAKONG_MERCHANT_NAME: str = "ISTAD Coffee"
    BAKONG_MERCHANT_CITY: str = "Phnom Penh"
    BAKONG_PHONE_NUMBER: str = ""

    # IAM Service
    IAM_ISSUER_URL: str = ""
    IAM_CLIENT_ID: str = ""
    IAM_CLIENT_SECRET: str = ""

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


@lru_cache
def get_settings() -> Settings:
    return Settings()