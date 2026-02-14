import json
import logging
from pathlib import Path
from typing import Optional, Dict

from agent.rag_chat_agent import create_rag_chat_agent, _load_prompt
from config.llm_config import get_question_llm
from config.redis_config import RedisClient
from tools.chat_tools import get_chat_tools

logger = logging.getLogger(__name__)

PROMPT_ROOT = Path(__file__).resolve().parent.parent.parent / "prompt"
OLD_SUMMARY_PROMPT_PATH = PROMPT_ROOT / "old-summary.md"
NEW_SUMMARY_PROMPT_PATH = PROMPT_ROOT / "new-summary.md"

class SummaryCmd:
    def __init__(self):
        self.llm = get_question_llm()
        self.redis_client = RedisClient.get_instance()

    def _get_chat_key(self, user_id: int, app_id: int) -> str:
        return f"chat_history:{app_id}:{user_id}"

    def _get_summary_key(self, user_id: int, app_id: int) -> str:
        return f"chat_summary:{app_id}:{user_id}"

    """
    获取聊天记录信息
    """
    async def get_chat_history(self, user_id: int, app_id: int) -> list[Dict]:
        key = self._get_chat_key(user_id, app_id)
        value = self.redis_client.get(key)
        if value:
            return json.loads(value)
        return []

    """
    获取聊天汇总
    """
    async def get_rag_chat_summary(self, user_id: int, app_id: int) -> Optional[str]:
        # 获取聊天记录
        messages = await self.get_chat_history(user_id, app_id)
        if not messages:
            return ""

        old_summary_prompt = _load_prompt(OLD_SUMMARY_PROMPT_PATH).replace("{message}", json.dumps(messages, ensure_ascii=False, indent=2))
        print("old_summary_prompt:", old_summary_prompt)
        response = await self.llm.ainvoke(old_summary_prompt)
        new_summary = response.content

        summary_key = self._get_summary_key(user_id, app_id)
        old_summary = self.redis_client.get(summary_key)

        if old_summary:
            new_summary_prompt = _load_prompt(NEW_SUMMARY_PROMPT_PATH).replace("{old_message}", old_summary).replace("{new_message}", "")
            merge_response = await self.llm.ainvoke(new_summary_prompt)
            final_summary = merge_response.content
        else:
            final_summary = new_summary

        self.redis_client.set(summary_key, final_summary)
        print("final_summary:", final_summary)
        return final_summary