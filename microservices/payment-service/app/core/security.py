import time
import httpx
import jwt
from jwt import PyJWKClient, PyJWKClientError
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from app.core.config import get_settings

settings = get_settings()

JWKS_URL = f"{settings.IAM_ISSUER_URL.rstrip('/')}/oauth2/jwks"
TOKEN_URL = f"{settings.IAM_ISSUER_URL.rstrip('/')}/oauth2/token"

# Cache RSA Public Keys ពី iam-service ក្នុង Memory that call Stateless Verification
jwks_client = PyJWKClient(JWKS_URL, cache_keys=True)
bearer_scheme = HTTPBearer(auto_error=True)

# Cache M2M Access Token តាម Scope: {scope: (access_token, expires_at)}
_m2m_token_cache: dict[str, tuple[str, float]] = {}

# OAuth2 Resource Server: ផ្ទៀងផ្ទាត់ JWT Token ដែលចូលមក FastAPI
def verify_jwt_toke(
        credentials: HTTPAuthorizationCredentials = Depends(bearer_scheme),
) -> dict:
    token = credentials.credentials
    try:
        signing_key = jwks_client.get_signing_key_from_jwt(token)
        payload = jwt.decode(
            token,
            signing_key.key,
            algorithms=["RS256"],
            issuer=settings.IAM_ISSUER_URL.rstrip("/"),
            options={"verify_aud": False},
        )
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Access Token has Expired",
            headers={"WWW-Authenticate": "Bearer"},
        )
    except PyJWKClientError as exc:
        raise HTTPException(
            status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
            detail=f"Can not pull JWKS from IAM Service: {exc}",
        )
    except jwt.InvalidTokenError as exc:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail=f"Invalid JWT Token: {exc}",
            headers={"WWW-Authenticate": "Bearer"},
        )
def require_scope(required_scope: str):
    def _checker(payload: dict = Depends(verify_jwt_toke) ) -> dict:
        scopes = payload.get("scope", [])
        if isinstance(scopes, str):
            scopes = scopes.split()
        if required_scope not in scopes:
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail=f"Forbiden — require Scope '{required_scope}'",
            )
        return payload
    return _checker

# OAuth2 M2M Client: សុំ Access Token ពី iam-service (client_credentials)
async def get_access_token(scope: str = "config.read"):
    now = time.time()

    # ប្រើ Token ចាស់ក្នុង Cache ប្រសិនបើនៅសល់សុពលភាពលើស ៣០ វិនាទី
    if scope in _m2m_token_cache:
        cached_token, expires_at = _m2m_token_cache[scope]

        if now < (expires_at - 30):
            return cached_token
    async with httpx.AsyncClient(timeout=5.0) as client:
        res = await client.post(
            TOKEN_URL,
            auth=(settings.IAM_CLIENT_ID, settings.IAM_CLIENT_SECRET),
            data={
                "grant_type": "client_credentials",
                "scope": scope,
            }
        )
        if res.status_code != 200:
            raise HTTPException(
                status_code=status.HTTP_502_BAD_GATEWAY,
                detail=f"មិនអាចសុំ M2M Token ពី IAM បានទេ ({res.status_code}): {res.text}",
            )
        token_data = res.json()
        access_token = token_data["access_token"]
        expires_in = token_data.get("expires_in", 300)

        _m2m_token_cache[scope] = (access_token, now + expires_in)

        return access_token

