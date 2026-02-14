import asyncio
import logging

from agent.rag_chat_agent import create_rag_chat_agent, get_user_prompt
from config.llm_config import get_text_embedding_llm
from config.milvus_config import get_milvus_client
from tools.chat_tools import get_chat_tools

logger = logging.getLogger(__name__)

class KnowledgeCmd:
    def milvus_collection_name(self) -> str:
        return "knowledge"

    def __init__(self):
        self.milvus_client = get_milvus_client(self.milvus_collection_name())
        self.agent = create_rag_chat_agent(get_chat_tools())
        self.embedding_model = get_text_embedding_llm()

    def _search_similar_documents(self, embedding: list[float], knowledge_ids: list[int]):
        expr = self._build_knowledge_expr(knowledge_ids)
        results = self.milvus_client.similarity_search_by_vector(
            embedding,
            k=10,
            expr=expr,
        )
        contexts: list[dict] = []
        for doc in results:
            context = {
                "content": doc.page_content,
                "knowledge_id": doc.metadata.get("knowledge_id"),
            }
            contexts.append(context)
        return contexts

    def _build_tool_prompt(self, question: str) -> str:
        prompt = (
            "当前知识库未返回相关内容，请使用可用的工具（如 web_search）搜索相关信息，"
            f"然后结合查到的结果回答用户问题：{question}"
        )
        return prompt

    def _build_knowledge_expr(self, knowledge_ids: list[int]) -> str | None:
        if not knowledge_ids:
            return None
        ids = ", ".join(str(knowledge_id) for knowledge_id in knowledge_ids)
        if len(knowledge_ids) == 1:
            return f"knowledge_id == {ids}"
        return f"knowledge_id in [{ids}]"

    async def chat_stream(self, knowledge_ids: list[int], question: str):
        # 获取知识库上下文
        logger.info(f"向量相似度搜索: knowledge_ids={knowledge_ids}, question={question}")

        question_vector = self.embedding_model.embed_query(question)
        contexts = self._search_similar_documents(question_vector, knowledge_ids)

        if not contexts:
            fallback_prompt = self._build_tool_prompt(question)
            try:
                result = await self.agent.ainvoke({"input": fallback_prompt})
            except Exception as exc:
                logger.error("调用 agent 获取补充信息失败", exc_info=True)
                yield f"系统异常：{exc}"
                return
            yield result
            return

        selected_contexts = contexts[:5]
        joined_contexts = []
        for doc in selected_contexts:
            content = doc["content"].strip()
            if not content:
                continue
            joined_contexts.append(f"【知识库 {doc['knowledge_id']}】{content}")
        context_text = "\n\n".join(joined_contexts)
        logger.debug("使用知识库上下文：%s", context_text)
        print("content:", context_text)

        user_prompt = get_user_prompt(context_text, question)
        print("user_prompt:", user_prompt)
        try:
            current_chunk = ""
            async for chunk in self.agent.astream({"input": user_prompt, "summary": ''}):
                logger.info(f"chunk结果: {chunk}")
                if 'output' in chunk:
                    response = chunk['output']

                    for token in response:
                        current_chunk += token
                        if token in ["。", "？", "！", "；", "，"] or len(current_chunk) >= 10:
                            yield f"data:{current_chunk}"
                            current_chunk = ""
                            await asyncio.sleep(0.01)
            if current_chunk:
                yield f"data:{current_chunk}\n\n"
            yield "data:[DONE]\n\n"
        except Exception as exc:
            logger.error("拉取知识库内容后调用 agent 失败", exc_info=True)
            yield f"系统异常：{exc}"
            raise exc
