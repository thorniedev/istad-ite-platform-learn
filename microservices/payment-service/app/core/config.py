from functools import lru_cache
import httpx
import stripe
# from PIL.Image import item
from pydantic_settings import BaseSettings, SettingsConfigDict
# from sentry_sdk.integrations import httpx


class Settings(BaseSettings):

    APP_NAME: str = "payment-service"
    APP_PROFILE: str = "dev"
    APP_HOST: str = "127.0.0.1"
    APP_PORT: int = 8090
    CONSUL_URL: str = "http://127.0.0.1:8500"
    CONSUL_HEALTH_HOST: str = "host.docker.internal"

    IAM_ISSUER_URL: str = "http://localhost:9000"
    IAM_CLIENT_ID: str = ""
    IAM_CLIENT_SECRET: str = "eM3faNCf_MPMR-pjejjp3imcbqNSVtJ83cge5-dKFWY"

    DATABASE_URL: str = ""
    STRIPE_SECRET_KEY: str = ""
    STRIPE_WEBHOOK_SECRET: str = ""
    BAKONG_API_TOKEN: str = ""
    BAKONG_ACCOUNT_ID: str = ""

    FRONTEND_SUCCESS_URL: str = "http://localhost:3000/payment/success"
    FRONTEND_CANCEL_URL: str = "http://localhost:3000/payment/cancel"
    BAKONG_API_URL: str = "https://api-bakong.nbc.gov.kh/v1"
    BAKONG_MERCHANT_NAME: str = "ISTAD Coffee"
    BAKONG_MERCHANT_CITY: str = "Phnom Penh"
    BAKONG_PHONE_NUMBER: str = ""

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


@lru_cache
def get_settings() -> Settings:
    return Settings()

SECRET_KEYS = (
    "DATABASE_URL",
    "STRIPE_SECRET_KEY",
    "STRIPE_WEBHOOK_SECRET",
    "BAKONG_API_TOKEN",
    "BAKONG_ACCOUNT_ID",
)

async def load_secrets_from_config_server() -> None:

    from app.clients.consul_client import discover_service_url
    from app.core.security import get_access_token

    settings = get_settings()
    try:
        # 1. រក IP និង Port របស់ config-server តាម Consul
        config_server_url = await discover_service_url("config-server")

        # 2. សុំ M2M Token (scope=config.read) ពី iam-service
        token = await get_access_token(scope="config.read")

        # 3. ហៅទៅ config-server ដោយភ្ជាប់ Bearer Token
        url = f"{config_server_url}/{settings.APP_NAME}/{settings.APP_PROFILE}"
        async with httpx.AsyncClient(timeout=5.0) as client:
            res = await client.get(url, headers={"Authorization": f"Bearer {token}"})
            res.raise_for_status()
        loaded_keys: list[str] = []
        sources = res.json().get("propertySources", [])
        # អានបញ្ច្រាស (reversed) ដើម្បីឱ្យប្រភពអាទិភាពខ្ពស់បំផុត (payment-service,dev) Override លើ application
        for item in reversed(sources):
            #props = source.get("source", {})
            props = item.get("source", {})
            for key in SECRET_KEYS:
                if key in props and props[key]:
                    setattr(settings, key, str(props[key]))
                    if key not in loaded_keys:
                        loaded_keys.append(key)
        # Update Stripe SDK key ភ្លាមៗបន្ទាប់ពីទាញបានពី Vault
        if settings.STRIPE_SECRET_KEY:
            stripe.api_key = settings.STRIPE_SECRET_KEY
        print(f"Loaded secrets from config-server ({url}): {loaded_keys}")

    except Exception as e:
        # បើ config-server មិនដំណើរការ -> ប្រើ Fallback ពី .env (ប្រសិនបើមាន)
        if settings.STRIPE_SECRET_KEY:
            stripe.api_key = settings.STRIPE_SECRET_KEY
        print(f"Config Server unavailable (using .env fallback): {e}")