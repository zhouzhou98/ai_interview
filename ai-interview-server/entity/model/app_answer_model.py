import datetime

from sqlalchemy import Column, Integer, String, DECIMAL

from entity.model.base.base import BaseModel
from utils.id_generate_utils import IdGeneratorUtils


class AppAnswerModel(BaseModel):
    __tablename__ = "ai_interview_app_answer"

    app_result_id = Column(Integer)
    question_idx = Column(Integer)
    question = Column(String)
    category = Column(String)
    answer = Column(String)
    score = Column(DECIMAL(11, 2))
    feedback = Column(String)
    key_point = Column(String)

    def __init__(
            self,
            id: int = IdGeneratorUtils.get_next_id(),
            app_result_id: int = None,
            question_idx: int = None,
            question: str = None,
            category: str = None,
            answer: str = None,
            score: float = None,
            feedback: str = None,
            key_point: str = None,
            create_time: datetime = datetime.datetime.now(),
            update_time: datetime = datetime.datetime.now(),
            data_version: int = 0
    ):
        super().__init__(id, create_time, update_time, data_version)
        self.app_result_id = app_result_id
        self.question_idx = question_idx
        self.question = question
        self.category = category
        self.answer = answer
        self.score = score
        self.feedback = feedback
        self.key_point = key_point
