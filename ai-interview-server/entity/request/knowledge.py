from pydantic import BaseModel


class KnowledgeRequest(BaseModel):
    knowledge_id: int

class KnowledgeSendMsgRequest(BaseModel):
    question: str
    knowledge_ids: list[int]