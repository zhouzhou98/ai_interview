import datetime

from sqlalchemy import Column, DateTime, Integer, BigInteger, String, JSON
from sqlalchemy.ext.declarative import declarative_base

from config.mysql_config import Base
from utils.id_generate_utils import IdGeneratorUtils



"""
基础实体类
"""
class BaseEntityModel(Base):
    __abstract__ = True  # 不会生成表，只做继承用

    created_at = Column(DateTime, default=datetime.datetime.now)
    updated_at = Column(DateTime, default=datetime.datetime.now, onupdate=datetime.datetime.now)
    data_version = Column(Integer, default=0)

    def __init__(self,
                 create_time: datetime = datetime.datetime.now(),
                 update_time: datetime = datetime.datetime.now(),
                 data_version: int = 0
    ):
        self.updated_at = update_time
        self.data_version = data_version
        self.created_at = create_time

"""
基础模型类
"""
class BaseModel(BaseEntityModel):

    __abstract__ = True  # 继续抽象基类

    id = Column(BigInteger, primary_key=True)

    def __init__(self, id: int = IdGeneratorUtils.get_next_id(), create_time: datetime = datetime.datetime.now(), update_time: datetime = datetime.datetime.now(), data_version: int = 0):
        self.id = id
        super().__init__(create_time, update_time, data_version)





