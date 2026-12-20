from fastapi import APIRouter, Depends, status

from app.repository.users import UserRepository
from app.schemas.user_schema import UserCreate, UserResponse, UserUpdate
from app.services.user_service import UserService

router = APIRouter(prefix="/api/v1/users", tags=["Users"])

def get_user_service() -> UserService:
    return UserService(UserRepository())


@router.post("", response_model=UserResponse, status_code=status.HTTP_201_CREATED)
def create_user(
        payload: UserCreate,
        service: UserService = Depends(get_user_service),
):
    return service.create_user(payload)


@router.get("", response_model=list[UserResponse])
def get_all_users(
        service: UserService = Depends(get_user_service),
):
    return service.get_all_users()


@router.get("/{user_id}", response_model=UserResponse)
def get_user_by_id(
        user_id: int,
        service: UserService = Depends(get_user_service),
):
    return service.get_user_by_id(user_id)


@router.patch("/{user_id}", response_model=UserResponse)
def update_user(
        user_id: int,
        payload: UserUpdate,
        service: UserService = Depends(get_user_service),
):
    return service.update_user(user_id, payload)


@router.delete("/{user_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_user(
        user_id: int,
        service: UserService = Depends(get_user_service),
):
    service.delete_user(user_id)