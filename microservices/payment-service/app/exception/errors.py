from typing import Any

from fastapi import status

from app.exception.base import AppException

class NotFoundException(AppException):
    def __init__(
            self,
            message: str = "Resource not found",
            error_code: str = "NOT_FOUND",
            details: Any = None,
    ) -> None:
        super().__init__(
            message=message,
            status_code=status.HTTP_404_NOT_FOUND,
            error_code=error_code,
            details=details,
        )

class ConflictException(AppException):
    def __init__(
            self,
            message: str = "Resource already exists",
            error_code: str = "CONFLICT",
            details: Any = None,
    ) -> None:
        super().__init__(
            message=message,
            status_code=status.HTTP_409_CONFLICT,
            error_code=error_code,
            details=details,
        )

class BadRequestException(AppException):
    def __init__(
            self,
            message: str = "Bad request",
            error_code: str = "BAD_REQUEST",
            details: Any = None,
    ) -> None:
        super().__init__(
            message=message,
            status_code=status.HTTP_400_BAD_REQUEST,
            error_code=error_code,
            details=details,
        )

class UnauthorizedException(AppException):
    def __init__(
            self,
            message: str = "Unauthorized",
            error_code: str = "UNAUTHORIZED",
            details: Any = None,
    ) -> None:
        super().__init__(
            message=message,
            status_code=status.HTTP_401_UNAUTHORIZED,
            error_code=error_code,
            details=details,
        )

