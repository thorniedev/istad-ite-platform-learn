import grpc
from fastapi import HTTPException
from app.clients.consul_client import discover_grpc_target
# from app.grpc_stubs import product_pb2, product_pb2_grpc
from kh.edu.istad.product.v1 import product_pb2, product_pb2_grpc

class ProductGrpcClient:
    async def get_product_by_id(self, product_id: str) -> dict:
        grpc_target = await discover_grpc_target("product-service")
        print(f"Calling gRPC product-service at: {grpc_target}")

        async with grpc.aio.insecure_channel(grpc_target) as channel:
            stub = product_pb2_grpc.ProductGrpcServiceStub(channel)
            try:
                request = product_pb2.GetProductByIdRequest(product_id=product_id)
                response = await stub.GetProductById(request)
                return {
                    "product_id": response.product_id,
                    "name": response.name,
                    "price": response.price,
                    "quantity": response.quantity,
                }
            except grpc.aio.AioRpcError as e:
                print(f"RPC Failed [{e.code().name}]: {e.details()}")
                if e.code() == grpc.StatusCode.NOT_FOUND:
                    raise HTTPException(status_code=404, detail=e.details())
                raise HTTPException(
                    status_code=502,
                    detail=f"gRPC Error [{e.code().name}] at {grpc_target}: {e.details()}",
                )

#=== this old implement with local ./proto
# import grpc
# from fastapi import HTTPException
# from app.clients.consul_client import discover_grpc_target
# from app.grpc_stubs import product_pb2, product_pb2_grpc
#
# class ProductGrpcClient:
#     async def get_product_by_id(self, product_id: str) -> dict:
#         grpc_target = await discover_grpc_target("product-service")
#         print(f"Calling gRPC product-service at: {grpc_target}")
#
#         async with grpc.aio.insecure_channel(grpc_target) as channel:
#             stub = product_pb2_grpc.ProductGrpcServiceStub(channel)
#             try:
#                 # ប្រើ GetProductByIdRequest ឱ្យត្រូវតាម .proto ថ្មីរបស់អ្នក
#                 request = product_pb2.GetProductByIdRequest(product_id=product_id)
#                 response = await stub.GetProductById(request)
#                 return {
#                     "product_id": response.product_id,
#                     "name": response.name,
#                     "price": response.price,
#                     "quantity": response.quantity,
#                 }
#             except grpc.RpcError as e:
#                 print(f"RPC Failed [{e.code().name}]: {e.details()}")
#                 if e.code() == grpc.StatusCode.NOT_FOUND:
#                     raise HTTPException(status_code=404, detail=e.details())
#                 raise HTTPException(
#                     status_code=502,
#                     detail=f"gRPC Error [{e.code().name}] at {grpc_target}: {e.details()}"
#                 )