import logging

from config.mysql_config import session_scope
from entity.model.chat_history_model import ChatHistoryModel

logger = logging.getLogger(__name__)
class ChatHistoryMapper:
    async def save_message(self, chat_history_message: ChatHistoryModel):
        with session_scope() as session:
            session.add(chat_history_message)
            session.commit()
            logger.info(f"保存聊天记录成功：{chat_history_message}")
