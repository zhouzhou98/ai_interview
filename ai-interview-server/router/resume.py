import logging

from fastapi import APIRouter, Depends

from entity.request.resume import GenerateQuestionRequest
from entity.resp.json_response import JsonData
from executor.cmd.resume_cmd import ResumeCmd
from executor.qry.question_qry import QuestionQry

router = APIRouter(
    prefix="/api/v1/resume",
    tags=["resume文件数据采集"]
)
logger = logging.getLogger(__name__)

@router.post("/analyze", response_model=JsonData)
async def analyze_resume(
        resume_id: int,
        resume_cmd: ResumeCmd = Depends(ResumeCmd),
):
    await resume_cmd.analyze_resume(resume_id)
    return JsonData.success()

@router.post("/generate_question", response_model=JsonData)
async def generate_question(
    req: GenerateQuestionRequest,
    question_qry: QuestionQry = Depends(QuestionQry),
):
    questions = await question_qry.generate_question(req.resume_id, req.question_count)
    return JsonData.success(data=questions)