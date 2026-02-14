import logging

from fastapi import APIRouter, Depends

from entity.resp.json_response import JsonData
from executor.cmd.evaluate_cmd import EvaluateCmd

router = APIRouter(
    prefix="/api/v1/evaluate",
    tags=["knowledge文件数据采集"]
)
logger = logging.getLogger(__name__)

@router.post("/interview", response_model=JsonData)
async def interview(
        app_result_id: int,
        evaluate_cmd: EvaluateCmd = Depends(EvaluateCmd),
):
    return JsonData.success(await evaluate_cmd.evaluate(app_result_id))