import logging
import time
from typing import Optional

from sqlalchemy.exc import OperationalError

from config.mysql_config import session_scope
from entity.model.knowledge_model import KnowledgeModel

logger = logging.getLogger(__name__)

class KnowledgeMapper:
    """
    根据id获取数据
    """
    async def select_by_id(self, id: int) -> Optional[KnowledgeModel]:
        logger.info(f"select_by_id: {id}")
        with session_scope() as session:
            return session.query(KnowledgeModel).filter(KnowledgeModel.id == id).first()

    async def update(self, knowledge_id: int, vector_status: int, chunk_size: int):
        max_retries = 3
        base_delay = 0.2
        for attempt in range(max_retries):
            try:
                with session_scope() as session:
                    session.query(KnowledgeModel).filter(KnowledgeModel.id == knowledge_id).update({
                        KnowledgeModel.vector_status: vector_status,
                        KnowledgeModel.chunk_count: chunk_size
                    })
                    session.commit()
                return
            except OperationalError as exc:
                logger.warning("更新知识元数据失败（Attempt=%s）：%s", attempt + 1, exc)
                if "Lock wait timeout exceeded" in str(exc) and attempt < max_retries - 1:
                    time.sleep(base_delay * (attempt + 1))
                    continue
                raise

