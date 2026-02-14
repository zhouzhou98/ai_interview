from pydantic import BaseModel


class GenerateQuestionRequest(BaseModel):
    resume_id: int
    question_count: int