import asyncio
import logging

from fastapi import APIRouter, Depends
from starlette.responses import StreamingResponse

from entity.request.send_msg import SendMsgRequest
from entity.resp.json_response import JsonData
from executor.cmd.rag_chat_cmd import RagChatCmd

router = APIRouter(
    prefix="/api/v1/rag_chat",
    tags=["ragchat数据采集"]
)
logger = logging.getLogger(__name__)

async def generate_stream_response(rag_chat_cmd: RagChatCmd, req: SendMsgRequest):
    async for chunk in rag_chat_cmd.rag_chat_stream(req.user_id, req.app_id, req.knowledge_ids, req.question):
        yield f"data:{chunk}\n\n"
        await asyncio.sleep(0.01)
    yield "data:[Done]\n\n"


@router.post("/stream")
async def rag_chat(
        req: SendMsgRequest,
        rag_chat_cmd: RagChatCmd = Depends(RagChatCmd)
):
    return StreamingResponse(generate_stream_response(rag_chat_cmd,  req), media_type="text/event-stream")