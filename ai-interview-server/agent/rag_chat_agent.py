import logging
from pathlib import Path
from typing import List

from langchain_classic.agents import AgentExecutor, create_tool_calling_agent
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.tools import Tool

from config.llm_config import get_question_llm

logger = logging.getLogger(__name__)

PROMPT_ROOT = Path(__file__).resolve().parent.parent / "prompt"
SYSTEM_PROMPT_PATH = PROMPT_ROOT / "knowledge-query-system.md"
USER_PROMPT_PATH = PROMPT_ROOT / "knowledge-query-user.md"

def _load_prompt(path: Path) -> str:
    if not path.exists():
        raise FileNotFoundError(f"prompt not found: {path}")
    return path.read_text(encoding="utf-8").strip()

def get_sys_prompt() -> str:
    return _load_prompt(SYSTEM_PROMPT_PATH)

def get_user_prompt(content: str, question: str) -> str:
    _USER_PROMPT_TEMPLATE = _load_prompt(USER_PROMPT_PATH)
    return _USER_PROMPT_TEMPLATE.replace("{context}", content).replace("{question}", question)


def create_rag_chat_agent(tools:List[Tool]) -> AgentExecutor:
    _SYSTEM_PROMPT = get_sys_prompt()
    print("sys:" + _SYSTEM_PROMPT)
    llm = get_question_llm()
    prompt = ChatPromptTemplate.from_messages([
        ("system", _SYSTEM_PROMPT),
        ("system", "以下是之前的对话摘要：{{ summary }}"),
        ("human", "{{ input }}"),
        MessagesPlaceholder(variable_name="agent_scratchpad")
    ], template_format="jinja2")
    agent = create_tool_calling_agent(llm, tools, prompt)
    return AgentExecutor(
        agent=agent,
        tools=tools,
        max_iterations=6,
        handle_parsing_errors=True,
        verbose=True,
    )