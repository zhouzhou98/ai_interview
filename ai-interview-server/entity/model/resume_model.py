from sqlalchemy import Column, Integer, String

from entity.model.base.base import BaseModel


class ResumeModel(BaseModel):
    __tablename__ = "ai_interview_resume"

    user_id = Column(Integer)
    file_hash = Column(String)
    original_file_name = Column(String)
    file_size = Column(String)
    content_type = Column(String)
    oss_url = Column(String)
    resume_text = Column(String)
    analyze_status = Column(Integer, default=0)
    analyze_error_msg = Column(String)

    def __init__(self,
                 id,
                 user_id,
                 file_hash,
                 original_file_name,
                 file_size,
                 content_type,
                 oss_url,
                 resume_text,
                 analyze_status,
                 analyze_error_msg,
                 create_time,
                 update_time,
                 data_version
                 ):
        self.user_id = user_id
        self.file_hash = file_hash
        self.original_file_name = original_file_name
        self.file_size = file_size
        self.content_type = content_type
        self.oss_url = oss_url
        self.resume_text = resume_text
        self.analyze_status = analyze_status
        self.analyze_error_msg = analyze_error_msg
        super().__init__(id, create_time, update_time, data_version)