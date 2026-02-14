from langchain_community.vectorstores import Milvus

from config.config import milvus_url
from config.llm_config import get_text_embedding_llm


def get_milvus_client(collection_name: str):
    return Milvus(
        get_text_embedding_llm(),
        connection_args={"uri": milvus_url},
        collection_name=collection_name,
        text_field="content",
    )