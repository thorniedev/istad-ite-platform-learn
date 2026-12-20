import httpx
from fastapi import HTTPException, status

from app.core.config import get_settings


def _get_instance_id() -> str:
    settings = get_settings()
    return f"{settings.APP_NAME}:{settings.APP_PORT}"

async def register_service_to_consul() -> None:
    settings = get_settings()
    instance_id = _get_instance_id()

    payload = {
        "ID": instance_id,
        "Name": settings.APP_NAME,
        "Address": settings.APP_HOST,
        "Port": settings.APP_PORT,
        "Check": {
            "HTTP": f"http://{settings.CONSUL_HEALTH_HOST}:{settings.APP_PORT}/health",
            "Interval": "10s",
            "Timeout": "5s",
            "DeregisterCriticalServiceAfter": "1m",
        },
    }
    try:
        async with httpx.AsyncClient(timeout=3.0) as client:
            res = await client.put(
                f"{settings.CONSUL_URL}/v1/agent/service/register",
                json=payload,
            )
            res.raise_for_status()
            print(f"Registered '{instance_id}' to Consul successfully!")
    except Exception as e:
        print(f"Failed to register to Consul (running standalone): {e}")

async def deregister_service_from_consul() -> None:
    settings = get_settings()
    instance_id = _get_instance_id()

    try:
        async with httpx.AsyncClient(timeout=3.0) as client:
            await client.put(
                f"{settings.CONSUL_URL}/v1/agent/service/deregister/{instance_id}"
            )
            print(f"Deregistered '{instance_id}' from Consul.")
    except Exception:
        pass

async def discover_service_url(service_name: str) -> str:
    """ស្វែងរក IP និង Port របស់ Service ផ្សេង (Example. config-server) ពី Consul"""
    settings = get_settings()
    url = f"{settings.CONSUL_URL}/v1/health/service/{service_name}?passing=true"

    async with httpx.AsyncClient(timeout=3.0) as client:
        res = await client.get(url)
        if res.status_code != 200 or not res.json():
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail=f"Service '{service_name}' មិនដំណើរការ ឬមិនទាន់ចុះឈ្មោះក្នុង Consul ទេ",
            )
        service_info = res.json()[0]["Service"]
        return f"http://{service_info['Address']}:{service_info['Port']}"