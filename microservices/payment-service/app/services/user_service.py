# service/user_service
from app.repository.users import USER

#from fastapi import HTTPException, status
from app.exception.errors import ConflictException, NotFoundException

from app.repository.users import UserRepository
from app.schemas.user_schema import UserCreate, UserUpdate
from app.exception.errors import ConflictException, NotFoundException


class UserService:
    def __init__(self, repo: UserRepository) -> None:
        self.repo = repo

    def create_user(self, payload: UserCreate) -> dict:
        if self.repo.find_by_email(payload.email):
            raise ConflictException(
                message="Email នេះមានរួចហើយ",
                error_code="USER_EMAIL_EXISTS",
            )
        return self.repo.save(payload.model_dump())
    def get_all_users(self) -> list[dict]:
        return self.repo.find_all()

    def get_user_by_id(self, user_id: int) -> dict:
        user = self.repo.find_by_id(user_id)
        if user is None:
            raise NotFoundException(
                message=f"រកមិនឃើញ User ដែលមាន id={user_id} ទេ",
                error_code="USER_NOT_FOUND",
            )
        return user

    def update_user(self, user_id: int, payload: UserUpdate) -> dict:
        user = self.get_user_by_id(user_id)
        update_data = payload.model_dump(exclude_unset=True, exclude_none=True)

        if not update_data:
            return user

        if "email" in update_data:
            existing = self.repo.find_by_email(update_data["email"])
            if existing and existing["id"] != user_id:
                raise ConflictException(
                    message="Email នេះត្រូវបានប្រើដោយ User ផ្សេងរួចហើយ",
                    error_code="USER_EMAIL_EXISTS",
                )

        updated = self.repo.update(user_id, update_data)
        if updated is None:
            raise NotFoundException(
                message=f"រកមិនឃើញ User ដែលមាន id={user_id} ទេ",
                error_code="USER_NOT_FOUND",
            )
        return updated

    def delete_user(self, user_id: int) -> None:
        deleted = self.repo.delete(user_id)
        if not deleted:
            raise NotFoundException(
                message=f"រកមិនឃើញ User ដែលមាន id={user_id} ទេ",
                error_code="USER_NOT_FOUND",
            )

