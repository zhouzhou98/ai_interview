import os

from langchain_community.utilities import SearchApiAPIWrapper
from langchain_core.tools import tool


os.environ["SEARCHAPI_API_KEY"] = "qQBHMQo4Rk8SihmpJjCs7fML"

@tool("web_search", return_direct=True)
def web_search(query: str) -> str:
    """
    Useful for when you need to answer questions about current events. You should ask targeted questions.
    """
    try:
        search = SearchApiAPIWrapper()
        results = search.results(query)
        return "\n\n".join([
            f"来源：{res["title"]}\n内容：{res["snippet"]}" for res in results['organic_results']
        ])
    except Exception as e:
        return f"Error: {e}"
"""
获取聊天tools
"""
def get_chat_tools():
    return [web_search]