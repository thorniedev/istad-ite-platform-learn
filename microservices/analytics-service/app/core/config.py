from functools import lru_cache
from pydantic_settings import BaseSettings, SettingsConfigDict

import base64
import json
import httpx

class Settings(BaseSettings):
    APP_NAME: str = "analytics-service"
    APP_HOST: str = "127.0.0.1"
    APP_PORT: int = 8089
    ENVIRONMENT: str = "development"
    DATABASE_URL: str = "postgresql+asyncpg://iteuser:qwerqwer@localhost:9543/analytics_db"
    CONSUL_URL: str = "http://127.0.0.1:8500"
    PRODUCT_GRPC_TARGET: str = "localhost:9095"

    IAM_ISSUER_URL: str = "http://localhost:9000"
    IAM_JWKS_URL: str = "http://localhost:9000/oauth2/jwks"
    IAM_TOKEN_URL: str = "http://localhost:9000/oauth2/token"
    IAM_CLIENT_ID: str = "analytics-service-client"
    IAM_CLIENT_SECRET: str = ""

    # តម្លៃនេះនឹងត្រូវ Update ដោយស្វ័យប្រវត្តិបើមានក្នុង Consul KV
    CONFIG_MESSAGE: str = "Local Default Message"

    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    # ប្រើ @lru_cache ដើម្បី Cache Object ទុកប្រើរួមគ្នា (Singleton Pattern ដូច @Bean ក្នុង Spring)
@lru_cache
def get_settings() -> Settings:
    return Settings()

async def load_config_from_consul():
    """ទាញ Config ពី Consul KV (ប្រសិនបើ Consul កំពុងបើក)"""
    settings = get_settings()
    kv_url = f"{settings.CONSUL_URL}/v1/kv/config/{settings.APP_NAME}/data"
    try:
        async with httpx.AsyncClient(timeout=3.0) as client:
            res = await client.get(kv_url)
            if res.status_code == 200:
                encoded_value = res.json()[0]["Value"]
                decoded_json = json.loads(base64.b64decode(encoded_value).decode("utf-8"))
                if "message" in decoded_json:
                    settings.CONFIG_MESSAGE = decoded_json["message"]
                print(f"Loaded config from Consul KV: {decoded_json}")
    except Exception as e:
        print(f"Consul KV not available (using local .env): {e}")