import httpx
from fastapi import HTTPException
from app.clients.consul_client import discover_service_url
from app.core.security import get_m2m_access_token

class OrderHttpClient:
    async def get_order_by_id(self, order_id: str, bearer_token: str | None = None) -> dict:

        # 1. រកទីតាំង order-service ពី Consul
        base_url = await discover_service_url("order-service")

        # 2. សុំ M2M Token ពី Spring Authorization Server (iam-service)
        m2m_token = await get_m2m_access_token(scope="order.read")

        headers = {"Authorization": f"Bearer {m2m_token}"}
        if bearer_token:
            headers["Authorization"] = f"Bearer {bearer_token}"

        # 3. ហៅទៅ order-service ដោយភ្ជាប់ Token
        async with httpx.AsyncClient(timeout=5.0) as client:
            try:
                res = await client.get(f"{base_url}/api/v1/orders/{order_id}", headers=headers)
                if res.status_code == 404:
                    raise HTTPException(
                        status_code=res.status_code,
                        detail=f"order-service error ({res.status_code}): {res.text}"
                    )
                return res.json()
            except httpx.RequestError as e:
                raise HTTPException(status_code=502, detail=f"Failed to connect to order-service: {e}")
