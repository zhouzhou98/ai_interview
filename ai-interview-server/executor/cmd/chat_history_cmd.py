import json
from datetime import datetime
from typing import Dict

from config.redis_config import RedisClient
from entity.model.chat_history_model import ChatHistoryModel
from mapper.chat_history_mapper import ChatHistoryMapper
from utils.id_generate_utils import IdGeneratorUtils


class ChatHistoryCmd:
    def __init__(self):
        self.redis_client = RedisClient.get_instance()
        self.chat_history_mapper = ChatHistoryMapper()

    def _get_chat_key(self, user_id: int, app_id: int) -> str:
        return f"chat_history:{app_id}:{user_id}"

    async def save_chat_history(self, user_id: int, app_id: int, response: str, question: str, is_completed: int = 0):
        await self.add_message(user_id, app_id, question, 0, is_completed)
        await self.add_message(user_id, app_id, response, 1, is_completed)

    async def get_chat_history(self, user_id: int, app_id: int) -> list[Dict]:
        key = self._get_chat_key(user_id, app_id)
        value = self.redis_client.get(key)
        if value:
            return json.loads(value)
        return []

    async def save_messages(self, user_id: int, app_id: int, messages: list[Dict]) -> None:
        key = self._get_chat_key(user_id, app_id)
        self.redis_client.set(key, json.dumps(messages, ensure_ascii=False))
    async def add_message(self, user_id: int, app_id: int, response: str, chat_type: int, is_completed: int = 0):
        messages = await self.get_chat_history(user_id, app_id)
        messages.append({
            "content": response,
            "chat_type": chat_type,
            "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S")
        })
        await self.save_messages(user_id, app_id, messages)

        chat_history_message = ChatHistoryModel(
            id=IdGeneratorUtils.get_next_id(),
            app_id=app_id,
            content=response,
            chat_type=chat_type,
            is_completed=is_completed
        )
        await self.chat_history_mapper.save_message(chat_history_message)

