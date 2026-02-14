import logging
from typing import Optional

from config.mysql_config import session_scope
from entity.model.app_answer_model import AppAnswerModel

logger = logging.getLogger(__name__)

class AppAnswerMapper:
    async def select_by_app_result_id(self, app_result_id: int) -> Optional[list[AppAnswerModel]]:
        with (session_scope() as session):
            # 根据question_idx顺序排序
            return session.query(AppAnswerModel
                                       ).filter(AppAnswerModel.app_result_id == app_result_id
                                       ).order_by(AppAnswerModel.question_idx
                                       ).all()

    async def update_data(
          self,
          question_idx: int,
          app_result_id: int,
          question_ctx: str,
          key_point: str,
          score: int,
          feedback: str,
          reference_answer: str
    ):
        with session_scope() as session:
            updated = (
                session.query(AppAnswerModel)
                .filter(
                    AppAnswerModel.app_result_id == app_result_id,
                    AppAnswerModel.question_idx == question_idx,
                )
                .update(
                    {
                        AppAnswerModel.question: question_ctx,
                        AppAnswerModel.key_point: key_point,
                        AppAnswerModel.score: score,
                        AppAnswerModel.feedback: feedback,
                        AppAnswerModel.reference_answer: reference_answer,
                    }
                )
            )
            session.commit()
            if updated == 0:
                logger.warning("ai_interview_app_answer record not found for update")
