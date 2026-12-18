import httpx
import jwt
from jwt import PyJWKClient
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from app.core.config import get_settings

settings = get_settings()
JWKS_URL = f"{settings.IAM_ISSUER_URL}/oauth2/jwks"
TOKEN_URL = f"{settings.IAM_ISSUER_URL}/oauth2/token"

jwks_client = PyJWKClient(JWKS_URL, cache_keys=True)
bearer_scheme = HTTPBearer()

# 1. ROLE: OAuth2 Resource Server (ផ្ទៀងផ្ទាត់ JWT ចូលមក FastAPI)
def verify_incoming_token(
        # ទទួល Object credentials ពី bearer_scheme រួចដកស្រង់អក្សរ JWT
        # តាម token = credentials.credentials
        credentials: HTTPAuthorizationCredentials = Depends(bearer_scheme)
) -> dict:
    token = credentials.credentials
    try:
        # អាន kid នៅក្នុង JWT Header ហើយស្វែងរក RSA Public Key ដែលមាន kid ត្រូវគ្នាពី JWKS Cache
        signing_key = jwks_client.get_signing_key_from_jwt(token)
        payload = jwt.decode(
            token,
            signing_key.key,
            algorithms=["RS256"],
            issuer=settings.IAM_ISSUER_URL,
            options={"verify_aud": False}
        )
        return payload
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Token has expired")
    except jwt.InvalidTokenError as e:
        raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail=f"Invalid JWT token: {e}")

# បន្ថែមមុខងារពិនិត្យ Scope ជាក់លាក់ (ដូច hasAuthority('SCOPE_...') ក្នុង Spring Security)
def require_scope(required_scope: str):
    def scope_checker(payload: dict = Depends(verify_incoming_token)) -> dict:
        scopes = payload.get("scope", [])
        if isinstance(scopes, str):
            scopes = scopes.split()
        if required_scope not in scopes:
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail=f"Missing required scope: {required_scope}"
            )
        return payload
    return scope_checker

# 2. ROLE: OAuth2 M2M Client (សុំ Token ពី IAM ដើម្បីហៅទៅ Service ផ្សេង)
async def get_m2m_access_token(scope: str = "order.read") -> str:
    async with httpx.AsyncClient(timeout=5.0) as client:
        res = await client.post(
            TOKEN_URL,
            auth=(settings.IAM_CLIENT_ID, settings.IAM_CLIENT_SECRET),
            data={"grant_type": "client_credentials", "scope": scope},
        )
        if res.status_code != 200:
            raise HTTPException(
                status_code=502,
                detail=f"Failed to obtain M2M token from IAM: {res.text}"
            )
        return res.json()["access_token"]