import datetime

from sqlalchemy import Column, Integer, String, DECIMAL, DateTime

from entity.model.base.base import BaseModel
from utils.id_generate_utils import IdGeneratorUtils


class AppResultModel(BaseModel):
    __tablename__ = "ai_interview_app_result"

    app_id = Column(Integer)
    resume_id = Column(Integer)
    total_question = Column(Integer)
    current_question_idx = Column(Integer)
    status = Column(Integer)
    question = Column(String)
    overall_score = Column(DECIMAL(11, 2))
    overall_feedback = Column(String)
    strength = Column(String)
    suggetion = Column(String)
    reference_answer = Column(String)
    evaluate_status = Column(Integer, default=0)
    evaluate_error = Column(String)
    completed_at = Column(DateTime)
    categroy_score = Column(String)
    improvement = Column(String)

    def __init__(
         self,
         id: int = IdGeneratorUtils.get_next_id(),
         app_id: int = None,
         resume_id: int = None,
         total_question: int = None,
         current_question_idx: int = None,
         status: int = None,
         question: str = None,
         overall_score: float = None,
         overall_feedback: str = None,
         strength: str = None,
         suggetion: str = None,
         reference_answer: str = None,
         evaluate_status: int = None,
         evaluate_error: str = None,
         completed_at: datetime = None,
         categroy_score: str = None,
         improvement: str = None,
         created_at: datetime = datetime.datetime.now(),
         updated_at: datetime = datetime.datetime.now(),
         data_version: int = 0
    ):
        super().__init__(id, created_at, updated_at, data_version)
        self.app_id = app_id
        self.resume_id = resume_id
        self.total_question = total_question
        self.current_question_idx = current_question_idx
        self.status = status
        self.question = question
        self.overall_score = overall_score
        self.overall_feedback = overall_feedback
        self.strength = strength
        self.suggetion = suggetion
        self.reference_answer = reference_answer
        self.evaluate_status = evaluate_status
        self.evaluate_error = evaluate_error
        self.completed_at = completed_at
        self.categroy_score = categroy_score
        self.improvement = improvement