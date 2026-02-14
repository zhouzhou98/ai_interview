from pydantic import BaseModel
from typing import Optional, Any, Literal

"""
json数据返回类
"""
class JsonData(BaseModel):
    code: int=200
    data: Optional[Any]=None
    msg: Optional[str]=None

    """
    请求成功方法
    """
    @classmethod
    def success(cls, data: Any = None) -> "JsonData":
        return cls(code=200, data=data, msg="success")

    """
    请求失败方法
    """
    @classmethod
    def error(cls, msg:str="error", code: int = 1024) -> "JsonData":
        return cls(code=code, msg=msg)


