import logging
import os
import sys

import uvicorn
from fastapi import FastAPI
from fastapi.exceptions import RequestValidationError, HTTPException

from exception.exception import biz_exception_handler
from router import knowledge, resume, rag_chat, evaluate

app = FastAPI()


# 设置环境变量确保UTF-8编码
os.environ['PYTHONIOENCODING'] = 'utf-8'

# 设置控制台输出编码
if hasattr(sys.stdout, 'reconfigure'):
    sys.stdout.reconfigure(encoding='utf-8')
if hasattr(sys.stderr, 'reconfigure'):
    sys.stderr.reconfigure(encoding='utf-8')

app = FastAPI(
    title= "ai interview系统",
    description= "ai interview系统",
    version= "1.0.0"
)

# 日志配置
logging.basicConfig(
    handlers=[
        logging.FileHandler("./app.log", encoding='utf-8'),
        logging.StreamHandler(sys.stdout)
    ],
    level= logging.INFO,
    format="%(asctime)s | %(levelname)s | %(filename)s:%(lineno)d | %(funcName)s | %(process)d | %(threadName)s | %(name)s | %(message)s",
    datefmt= "%Y-%m-%d %H:%M:%S"
)
logging.info("ai interview服务启动")

# 全局异常处理
app.add_exception_handler(RequestValidationError, biz_exception_handler)
app.add_exception_handler(HTTPException, biz_exception_handler)
app.add_exception_handler(Exception, biz_exception_handler)

# 添加路由
app.include_router(knowledge.router)
app.include_router(resume.router)
app.include_router(rag_chat.router)
app.include_router(evaluate.router)

@app.get("/health")
async def health():
    return "ok"

"""
启动时切换环境只需这样
ENV=dev  python app/main.py        # 用.env.dev  
ENV=prod python app/main.py        # 用.env.prod
"""
if __name__ == "__main__":
    uvicorn.run(app, host="127.0.0.1", port=8000, log_config=None)
