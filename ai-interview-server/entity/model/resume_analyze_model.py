import datetime

from sqlalchemy import Column, Integer, DECIMAL, String

from entity.model.base.base import BaseEntityModel
from utils.id_generate_utils import IdGeneratorUtils


class ResumeAnalyzeModel(BaseEntityModel):
    __tablename__ = "ai_interview_resume_analyze"

    resume_id = Column(Integer, primary_key=True)
    overall_score = Column(DECIMAL(3, 2))
    content_score = Column(DECIMAL(3, 2))
    structure_score = Column(DECIMAL(3, 2))
    skill_match_score = Column(DECIMAL(3, 2))
    expression_score = Column(DECIMAL(3, 2))
    project_score = Column(DECIMAL(3, 2))
    summary = Column(String)
    strengths = Column(String)
    suggetions = Column(String)

    def __init__(self,
                 resume_id: int = IdGeneratorUtils.get_next_id(),
                 overall_score: float = None,
                 content_score: float = None,
                 structure_score: float = None,
                 skill_match_score: float = None,
                 expression_score: float = None,
                 project_score: float = None,
                 summary: str = None,
                 strengths: str = None,
                 suggetions: str = None,
                 create_time: datetime = datetime.datetime.now(),
                 update_time: datetime = datetime.datetime.now(),
                 data_version: int = 0
                 ):
        super().__init__(create_time, update_time, data_version)
        self.resume_id = resume_id
        self.overall_score = overall_score
        self.content_score = content_score
        self.structure_score = structure_score
        self.skill_match_score = skill_match_score
        self.expression_score = expression_score
        self.project_score = project_score
        self.summary = summary
        self.strengths = strengths
        self.suggetions = suggetions

