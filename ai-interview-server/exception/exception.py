import logging
from typing import Any

from fastapi import HTTPException, status
from fastapi.responses import JSONResponse
from fastapi.exceptions import RequestValidationError
from starlette.exceptions import HTTPException as StarletteHTTPException
from pydantic import ValidationError

from entity.resp.json_response import JsonData

logger = logging.getLogger(__name__)

"""
全局统一异常
"""
class BizException(Exception):
    """
    API异常类
    """
    def __init__(
            self,
            msg: str = "操作失败",
            code: int = 1024,
            data: Any = None
    ):
        self.code = code
        self.msg = msg
        self.data = data
        super().__init__(self.msg)

"""
全局统一异常处理器
"""
async def biz_exception_handler(request, exc: Exception) -> JSONResponse:
    """
    API异常处理
    """
    logger.error(f"请求异常: {str(exc)}", exc_info=True)
    # 参数校验类型异常捕获
    if isinstance(exc, (RequestValidationError, ValidationError)):

        # FastAPI校验错误结构
        if hasattr(exc, 'errors'):
            msg = "；".join([err['msg'] for err in exc.errors()])
        else:
            msg = str(exc)
        response = JsonData.error(msg=msg, code=400)
    elif isinstance(exc, BizException):
        response = JsonData.error(msg=exc.msg, code=exc.code)
    elif isinstance(exc, (HTTPException, StarletteHTTPException)):
        code = exc.status_code if hasattr(exc, 'status_code') else 1024
        msg = exc.detail if hasattr(exc, 'detail') else str(exc)
        if code == 404:
            msg = '资源不存在'
        response = JsonData.error(msg=msg, code=code)
    elif isinstance(exc, TypeError):
        response = JsonData.error(msg="类型错误", code=400)
    else:
        response = JsonData.error(msg=str(exc), code=1024)
    return JSONResponse(
        status_code=status.HTTP_200_OK,
        content=response.model_dump(),
    )
