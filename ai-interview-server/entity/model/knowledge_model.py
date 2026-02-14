import datetime

from sqlalchemy import Column, String, Integer

from entity.model.base.base import BaseModel
from utils.id_generate_utils import IdGeneratorUtils


class KnowledgeModel(BaseModel):
    __tablename__ = "ai_interview_knowledge"

    file_hash = Column(String)
    filename = Column(String)
    category = Column(String)
    original_filename = Column(String)
    file_size = Column(String)
    content_type = Column(String)
    oss_url = Column(String)
    vector_status = Column(Integer, default=0)
    vector_error = Column(String)
    chunk_count = Column(Integer)
    content = Column(String)

    def __init__(
             self,
             id: int = IdGeneratorUtils.get_next_id(),
             file_hash: str = None,
             filename: str = None,
             category: str = None,
             original_filename: str = None,
             file_size: str = None,
             content_type: str = None,
             oss_url: str = None,
             vector_status: int = 0,
             vector_error: str = None,
             chunk_count: int = None,
             content: str = None,
             create_time: datetime = datetime.datetime.now(),
             update_time: datetime = datetime.datetime.now(),
             data_version: int = 0
    ):
        super().__init__(id, create_time, update_time, data_version)
        self.file_hash = file_hash
        self.filename = filename
        self.category = category
        self.original_filename = original_filename
        self.file_size = file_size
        self.content_type = content_type
        self.oss_url = oss_url
        self.vector_status = vector_status
        self.vector_error = vector_error
        self.chunk_count = chunk_count
        self.content = content
