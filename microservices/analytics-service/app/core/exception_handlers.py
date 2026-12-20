from datetime import datetime, timezone
import grpc
from fastapi import FastAPI, HTTPException, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from app.core.exceptions import AppBaseException

def _build_error_response(status_code: int, code: str, message: str, path: str, details=None) -> JSONResponse:
    body = {
        "success": False,
        "status": status_code,
        "code": code,
        "message": message,
        "path": path,
        "timestamp": datetime.now(timezone.utc).isoformat(),
    }