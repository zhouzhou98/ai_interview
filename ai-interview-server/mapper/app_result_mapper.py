import logging
from typing import Optional

from config.mysql_config import session_scope
from entity.model.app_result_model import AppResultModel

logger = logging.getLogger(__name__)

class AppResultMapper:
    async def select_by_id(self, app_result_id: int) -> Optional[AppResultModel]:
        logger.info(f"select_by_id: {app_result_id}")
        with session_scope() as session:
            return session.query(AppResultModel).filter(AppResultModel.id == app_result_id).first()

    # 数据更新
    async def update_data(self, app_result: AppResultModel):
        logger.info(f"update_data: {app_result.id}")
        with session_scope() as session:
            updated = (
                session.query(AppResultModel)
                .filter(AppResultModel.id == app_result.id)
                .update(
                    {
                        AppResultModel.status: app_result.status,
                        AppResultModel.overall_score: app_result.overall_score,
                        AppResultModel.overall_feedback: app_result.overall_feedback,
                        AppResultModel.strength: app_result.strength,
                        AppResultModel.suggetion: getattr(app_result, "suggetion", None)
                        or getattr(app_result, "suggestion", None),
                        AppResultModel.reference_answer: app_result.reference_answer,
                        AppResultModel.evaluate_status: app_result.evaluate_status,
                        AppResultModel.categroy_score: app_result.categroy_score,
                        AppResultModel.improvement: app_result.improvement,
                    }
                )
            )
            session.commit()
            if updated == 0:
                logger.warning("ai_interview_app_result record not found for update")

    async def update_data_status(self, id: int, evaluate_status: int, error_msg: str):
        with session_scope() as session:
            updated = (
                session.query(AppResultModel)
                .filter(AppResultModel.id == id)
                .update(
                    {
                        AppResultModel.evaluate_status: evaluate_status,
                        AppResultModel.evaluate_error: error_msg,
                    }
                )
            )
            session.commit()
            if updated == 0:
                logger.warning("ai_interview_app_result record not found for update")
