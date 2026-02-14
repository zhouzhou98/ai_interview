from pydantic import BaseModel


class SendMsgRequest(BaseModel):
    user_id: int
    question: str
    app_id: int
    knowledge_ids: list[int]