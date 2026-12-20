import logging
from datetime import datetime, timezone
from typing import Any

from fastapi import FastAPI, Request, status
from fastapi.encoders import jsonable_encoder
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from starlette.exceptions import HTTPException as StarletteHTTPException


from app.exception.base import AppException

logger = logging.getLogger(__name__)

def _error_response(
        request: Request,
        status_code: int,
        error_code: str,
        message: str,
        details: Any = None,
        headers: dict[str, str] | None = None,
) -> JSONResponse:
    return JSONResponse(
        status_code=status_code,
        headers=headers,
        content=jsonable_encoder(
            {
                "success": False,
                "status_code": status_code,
                "error_code": error_code,
                "message": message,
                "path": request.url.path,
                "timestamp": datetime.now(timezone.utc).isoformat(),
                "details": details,
            }
        ),
    )

async def app_exception_handler(
        request: Request, exc: AppException
) -> JSONResponse:
    return _error_response(
        request=request,
        status_code=exc.status_code,
        error_code=exc.error_code,
        message=exc.message,
        details=exc.details,
    )

async def http_exception_handler(
        request: Request, exc: StarletteHTTPException
) -> JSONResponse:
    return _error_response(
        request=request,
        status_code=exc.status_code,
        error_code="HTTP_ERROR",
        message=str(exc.detail),
        headers=exc.headers,
    )



async def validation_exception_handler(
        request: Request, exc: RequestValidationError
) -> JSONResponse:
    return _error_response(
        request=request,
        status_code=422,
        error_code="VALIDATION_ERROR",
        message="ទិន្នន័យដែលផ្ញើមកមិនត្រឹមត្រូវទេ",
        details=exc.errors(),
    )


async def unhandled_exception_handler(
        request: Request, exc: Exception
) -> JSONResponse:
    logger.error("Unhandled error on %s %s", request.method, request.url.path, exc_info=exc)
    return _error_response(
        request=request,
        status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
        error_code="INTERNAL_SERVER_ERROR",
        message="មានបញ្ហាខាងក្នុងម៉ាស៊ីនមេ (Internal server error)",
    )


def register_exception_handlers(app: FastAPI) -> None:
    app.add_exception_handler(AppException, app_exception_handler)
    app.add_exception_handler(StarletteHTTPException, http_exception_handler)
    app.add_exception_handler(RequestValidationError, validation_exception_handler)
    app.add_exception_handler(Exception, unhandled_exception_handler)

