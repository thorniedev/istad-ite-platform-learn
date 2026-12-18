import httpx
from fastapi import HTTPException
from app.core.config import get_settings

settings = get_settings()
INSTANCE_ID = f"{settings.APP_NAME}:{settings.APP_PORT}"

async def register_service_to_consul():
    """ចុះឈ្មោះ FastAPI Service ទៅកាន់ Consul Registry"""
    payload = {
        "ID": INSTANCE_ID,
        "Name": settings.APP_NAME,
        "Address": settings.APP_HOST,
        "Port": settings.APP_PORT,
        "Check": {
            "HTTP": f"http://host.docker.internal:{settings.APP_PORT}/health",
            "Interval": "10s",
            "DeregisterCriticalServiceAfter": "1m"
        }
    }
    try:
        async with httpx.AsyncClient(timeout=3.0) as client:
            res = await client.put(f"{settings.CONSUL_URL}/v1/agent/service/register", json=payload)
            res.raise_for_status()
            print(f"Registered '{INSTANCE_ID}' to Consul successfully!")
    except Exception as e:
        print(f"Failed to register to Consul: {e}")

async def deregister_service_from_consul():
    """ដកឈ្មោះចេញពី Consul ពេលបិទ FastAPI Server"""
    try:
        async with httpx.AsyncClient(timeout=3.0) as client:
            await client.put(f"{settings.CONSUL_URL}/v1/agent/service/deregister/{INSTANCE_ID}")
            print(f"Deregistered '{INSTANCE_ID}' from Consul.")
    except Exception:
        pass

async def discover_service_url(service_name: str) -> str:
    """ស្វែងរក IP និង Port របស់ Service ផ្សេងទៀត (ឧ. order-service) ពី Consul"""
    url = f"{settings.CONSUL_URL}/v1/health/service/{service_name}?passing=true"
    async with httpx.AsyncClient(timeout=3.0) as client:
        res = await client.get(url)
        if res.status_code != 200 or not res.json():
            raise HTTPException(
                status_code=503,
                detail=f"Service '{service_name}' is unavailable or not registered in Consul"
            )
        service_info = res.json()[0]["Service"]
        return f"http://{service_info['Address']}:{service_info['Port']}"

async def discover_grpc_target(service_name: str) -> str:
    """ស្វែងរក IP និង gRPC_port របស់ Service ពី Consul Metadata (Dynamic 100%)"""
    url = f"{settings.CONSUL_URL}/v1/health/service/{service_name}?passing=true"
    async with httpx.AsyncClient(timeout=3.0) as client:
        res = await client.get(url)
        if res.status_code != 200 or not res.json():
            raise HTTPException(
                status_code=503,
                detail=f"Service '{service_name}' is unavailable in Consul"
            )
        service_info = res.json()[0]["Service"]
        ip_address = service_info["Address"]
        # ទាញយក gRPC_port ចេញពី Consul Metadata (បើគ្មានយក 50051)
        grpc_port = service_info.get("Meta", {}).get("gRPC_port", "50051")
        return f"{ip_address}:{grpc_port}"