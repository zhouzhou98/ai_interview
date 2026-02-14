import os

from langchain_community.embeddings import DashScopeEmbeddings
from langchain_openai import ChatOpenAI

from config.config import llm_model_name, llm_base_url, llm_api_key, llm_temperature, llm_streaming, \
    llm_text_model_name, llm_text_api_key


def get_question_llm():
    return ChatOpenAI(
        model=llm_model_name,
        api_key=llm_api_key,
        base_url=llm_base_url,
        temperature=llm_temperature,
        streaming=llm_streaming,
    )

def get_text_embedding_llm():
    return DashScopeEmbeddings(
        model=llm_text_model_name,
        dashscope_api_key=llm_text_api_key,
        max_retries=3,
    )