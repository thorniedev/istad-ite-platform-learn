from fastapi import APIRouter, Depends, status
# from app.clients.product_grpc_client import ProductGrpcClient
from app.schemas.report_schema import CreateAnalyticsRequest, AnalyticsResponse
from app.services.analytics_service import AnalyticsService
from app.core.config import Settings, get_settings
from app.core.security import verify_incoming_token
from app.clients.order_http_client import OrderHttpClient
from app.clients.product_grpc_client import ProductGrpcClient

router = APIRouter(prefix="/api/v1/analytics", tags=["Analytics"])

@router.get("/config")
async def read_consul_config(settings: Settings = Depends(get_settings)):
    return {
        "app_name": settings.APP_NAME,
        "environment": settings.ENVIRONMENT,
        "config_message": settings.CONFIG_MESSAGE
    }

# តេស្ត Resource Server: ពិនិត្យតែ Token ត្រឹមត្រូវ (200 OK បើមាន Token, 401 បើគ្មាន)
# Endpoint នេះការពារដោយ Spring IAM JWT (ត្រូវមាន Token ទើបចូលបាន)
@router.get("/me")
async def read_current_token_info(user_payload: dict = Depends(verify_incoming_token)):
    return {
        "authenticated": True,
        #"test" : hello,
        "subject": user_payload.get("sub"),
        "scopes": user_payload.get("scope"),
        "issuer": user_payload.get("iss")
    }

@router.post("/records", response_model=AnalyticsResponse, status_code=status.HTTP_201_CREATED)
async def create_analytics(
        req: CreateAnalyticsRequest,
        _: dict = Depends(verify_incoming_token),  # ការពារដោយ OAuth2
        service: AnalyticsService = Depends(AnalyticsService)
):
    return await service.create_record(req)

@router.get("/records", response_model=list[AnalyticsResponse])
async def list_analytics(
        _: dict = Depends(verify_incoming_token),  # ការពារដោយ OAuth2
        service: AnalyticsService = Depends(AnalyticsService)
):
    return await service.get_all_records()

# @router.get("/summary")
# async def read_summary(
#         service: AnalyticsService = Depends(AnalyticsService)
# ):
#     return await service.get_dashboard_summary()

# 6.3. តេស្តហៅទៅ Spring Boot order-service តាម REST + Consul Discovery
# តេស្ត Resource Server (ពិនិត្យ Scope) + OAuth2 Client (ហៅទៅ order-service)
@router.get("/external/orders/{order_id}")
async def fetch_external_order(
        order_id: str,
        _: dict = Depends(verify_incoming_token),  # ការពារដោយ OAuth2
        order_client: OrderHttpClient = Depends(OrderHttpClient)
):
    return await order_client.get_order_by_id(order_id)

# 6.4. តេស្តហៅទៅ Spring Boot product-service តាម gRPC
@router.get("/external/products/{product_id}")
async def fetch_external_product_grpc(
        product_id: str,
        _: dict = Depends(verify_incoming_token),
        grpc_client: ProductGrpcClient = Depends(ProductGrpcClient)
):
    return await grpc_client.get_product_by_id(product_id)