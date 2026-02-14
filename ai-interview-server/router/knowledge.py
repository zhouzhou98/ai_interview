import asyncio
import logging

from fastapi import APIRouter, Depends
from starlette.responses import StreamingResponse

from entity.request.knowledge import KnowledgeRequest, KnowledgeSendMsgRequest
from entity.resp.json_response import JsonData
from executor.cmd.knowledge_cmd import KnowledgeCmd
from executor.cmd.vectorize_cmd import VectorizeCmd

router = APIRouter(
    prefix="/api/v1/knowledge",
    tags=["knowledge文件数据采集"]
)
logger = logging.getLogger(__name__)

"""
向量化
"""
@router.post("/vectorize", response_model=JsonData)
async def vectorize(
        req: KnowledgeRequest,
        vectorize_cmd: VectorizeCmd = Depends(VectorizeCmd),
):
    await vectorize_cmd.vectorize_knowledge(req.knowledge_id)
    return JsonData.success()


async def generate_stream_response(knowledge_cmd: KnowledgeCmd, req: KnowledgeSendMsgRequest):
    async for chunk in knowledge_cmd.chat_stream( req.knowledge_ids, req.question):
        yield f"data:{chunk}\n\n"
        await asyncio.sleep(0.01)
    yield "data:[Done]\n\n"

@router.post("/stream", response_model=JsonData)
async def message_chat(
        req: KnowledgeSendMsgRequest,
        knowledge_cmd: KnowledgeCmd = Depends(KnowledgeCmd),
):
    return StreamingResponse(generate_stream_response(knowledge_cmd, req), media_type="text/event-stream")
