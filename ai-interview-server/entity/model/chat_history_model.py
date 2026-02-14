import datetime
from sqlalchemy import Column, Integer, String

from entity.model.base.base import BaseModel
from utils.id_generate_utils import IdGeneratorUtils


class ChatHistoryModel(BaseModel):
    __tablename__ = "ai_interview_chat_history"
    app_id = Column(Integer)
    content = Column(String)
    chat_type = Column(Integer)
    is_completed = Column(Integer, default=0)

    def __init__(self,
         id: int = IdGeneratorUtils.get_next_id(),
         app_id: int = None,
         content: str = None,
         chat_type: int = 0,
         is_completed: int = 0,
         created_at: datetime = datetime.datetime.now(),
         updated_at: datetime = datetime.datetime.now(),
         data_version: int = 0
    ):
        super().__init__(id, created_at, updated_at, data_version)
        self.app_id = app_id
        self.content = content
        self.chat_type = chat_type
        self.is_completed = is_completed
