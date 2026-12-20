# repository/users

from itertools import count

USER: list[dict] = []
_id_counter = count(1)

class UserRepository:
    def find_all(self) -> list[dict]:
        return list(USER)

    def find_by_id(self, user_id: int) -> dict | None:
        for user in USER:
            if user["id"] == user_id:
                return user
        return None

    def find_by_email(self, email: str) -> dict | None:
        target = email.lower()
        for user in USER:
            if user["email"].lower() == target:
                return user
        return None

    def save(self, user_data: dict) -> dict:
        new_user = {"id": next(_id_counter), **user_data}
        USER.append(new_user)
        return new_user

    def update(self, user_id: int, update_data: dict) -> dict | None:
        user = self.find_by_id(user_id)
        if user is None:
            return None
        user.update(update_data)
        return user

    def delete(self, user_id: int) -> bool:
        user = self.find_by_id(user_id)
        if user is None:
            return False
        USER.remove(user)
        return True
