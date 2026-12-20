class AppBaseException(Exception):

    def __init__(self, message: str, code: str = "APP_ERROR", status_code: int = 400):
        self.message = message
        self.code = code
        self.status_code = status_code
        super().__init__(message)

class ResourceNotFoundException(AppBaseException):
    def __init__(self, resource: str, resource_id: str):
        super().__init__(
            message=f"{resource} ដែលមាន ID '{resource_id}' មិនមានក្នុងប្រព័ន្ធទេ",
            code="RESOURCE_NOT_FOUND",
            status_code=404,
        )
class InsufficientScopeException(AppBaseException):
    """ប្រើពេល JWT Token ខ្វះ Scope ដែលតម្រូវ (403 Forbidden)"""
    def __init__(self, required_scope: str):
        super().__init__(
            message=f"Token របស់អ្នកខ្វះសិទ្ធិ '{required_scope}'",
            code="INSUFFICIENT_SCOPE",
            status_code=403,
        )


