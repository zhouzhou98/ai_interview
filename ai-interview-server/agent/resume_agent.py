import logging
from pathlib import Path
from typing import Optional

from langchain_classic.agents import AgentExecutor, create_tool_calling_agent
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder

from config.llm_config import get_question_llm

logger = logging.getLogger(__name__)

PROMPT_ROOT = Path(__file__).resolve().parent.parent / "prompt"
SYSTEM_PROMPT_PATH = PROMPT_ROOT / "resume-analysis-system.md"
USER_PROMPT_PATH = PROMPT_ROOT / "resume-analysis-user.md"

def get_sys_prompt() -> str:
    return _load_prompt(SYSTEM_PROMPT_PATH)

def get_user_prompt(resume_text: str) -> str:
    _USER_PROMPT_TEMPLATE = _load_prompt(USER_PROMPT_PATH)
    return _USER_PROMPT_TEMPLATE.replace("{resumeText}", resume_text)

def _load_prompt(path: Path) -> str:
    if not path.exists():
        raise FileNotFoundError(f"resume prompt not found: {path}")
    return path.read_text(encoding="utf-8").strip()


def create_resume_agent() -> AgentExecutor:
    _SYSTEM_PROMPT = get_sys_prompt()
    print("sys:" + _SYSTEM_PROMPT)
    llm = get_question_llm()
    prompt = ChatPromptTemplate.from_messages([
        ("system", _SYSTEM_PROMPT),
        ("human", "{input}"),
        MessagesPlaceholder(variable_name="agent_scratchpad")
    ], template_format="jinja2")
    agent = create_tool_calling_agent(llm, [], prompt)
    return AgentExecutor(
        agent=agent,
        tools=[],
        max_iterations=6,
        handle_parsing_errors=True,
        verbose=True,
    )