import json
import logging
from typing import Optional

from config.mysql_config import session_scope
from entity.model.resume_analyze_model import ResumeAnalyzeModel
from entity.model.resume_model import ResumeModel

logger = logging.getLogger(__name__)

class ResumeMapper:
    """
    根据简历id查询简历数据
    """
    async def select_by_id(self, resume_id: int) -> Optional[ResumeModel]:
        with (session_scope() as session):
            return session.query(ResumeModel).filter(ResumeModel.id == resume_id).first()

    async def update_analyze_status(self, resume_id: int, analyze_status: int, analyze_error_msg: str | None = None):
        with session_scope() as session:
            session.query(ResumeModel).filter(ResumeModel.id == resume_id).update({
                ResumeModel.analyze_status: analyze_status,
                ResumeModel.analyze_error_msg: analyze_error_msg,
            })
            session.commit()

    async def upsert_resume_analyze(self, resume_id: int, analyze_data: dict):
        with session_scope() as session:
            analyze_record = session.query(ResumeAnalyzeModel).filter(
                ResumeAnalyzeModel.resume_id == resume_id
            ).first()
            if not analyze_record:
                analyze_record = ResumeAnalyzeModel(resume_id=resume_id)

            analyze_record.overall_score = float(analyze_data.get("overallScore")) if analyze_data.get("overallScore") is not None else None

            score_detail = analyze_data.get("scoreDetail") or {}
            analyze_record.project_score = float(score_detail.get("projectScore")) if score_detail.get("projectScore") is not None else None
            analyze_record.skill_match_score = float(score_detail.get("skillMatchScore")) if score_detail.get("skillMatchScore") is not None else None
            analyze_record.content_score = float(score_detail.get("contentScore")) if score_detail.get("contentScore") is not None else None
            analyze_record.structure_score = float(score_detail.get("structureScore")) if score_detail.get("structureScore") is not None else None
            analyze_record.expression_score = float(score_detail.get("expressionScore")) if score_detail.get("expressionScore") is not None else None

            analyze_record.summary = analyze_data.get("summary")
            analyze_record.strengths = json.dumps(analyze_data.get("strengths") or [], ensure_ascii=False)
            analyze_record.suggetions = json.dumps(analyze_data.get("suggestions") or [], ensure_ascii=False)

            session.add(analyze_record)
            session.commit()
