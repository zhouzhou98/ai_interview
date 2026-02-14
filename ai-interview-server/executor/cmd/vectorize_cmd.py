import logging

from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter

from config.config import milvus_url
from config.llm_config import get_text_embedding_llm
from config.milvus_config import get_milvus_client
from exception.exception import BizException
from mapper.knowledge_mapper import KnowledgeMapper
from pymilvus import Collection, CollectionSchema, DataType, FieldSchema, connections, utility
from utils.id_generate_utils import IdGeneratorUtils

logger = logging.getLogger(__name__)

class VectorizeCmd():
    def __init__(self):
        self._ensure_milvus_connection()
        self.milvus_client = get_milvus_client(self.milvus_collection_name())
        self.knowledge_mapper = KnowledgeMapper()
        self.embedding_model = get_text_embedding_llm()

    """
    知识库向量化
    """
    async def vectorize_knowledge(self, knowledge_id):
        knowledge = await self.knowledge_mapper.select_by_id(knowledge_id)
        if not knowledge:
            raise BizException(f"{knowledge_id} 知识库不存在")
        try:
            category = knowledge.category
            content = knowledge.content
            filename = knowledge.filename

            collection_name = self.milvus_collection_name()
            self._ensure_collection_exists(collection_name)
            collection = Collection(collection_name, using=self._milvus_alias)
            collection.delete(expr=f"knowledge_id == {knowledge_id}")

            # 将content进行拆分后，进行向量化
            documents = self._split_content(content, knowledge_id, category, filename)
            if not documents:
                return

            embeddings = self.embedding_model.embed_documents([doc.page_content for doc in documents])
            self._upsert_documents(collection_name, documents, embeddings)
            knowledge.vector_status = 2
            knowledge.chunk_count = len(documents)
            await self.knowledge_mapper.update(knowledge_id, 2, len(documents))
        except Exception as e:
            logger.error(f"向量化失败: {str(e)}", exc_info=True)
            # knowledge.vector_error = str(e)
            # knowledge.vector_status = -1
            # await self.knowledge_mapper.update(knowledge_id, -1, 0)
            raise e





    def milvus_collection_name(self) -> str:
        return "knowledge"

    def _ensure_milvus_connection(self):
        alias = "default"
        if not connections.has_connection(alias):
            connections.connect(alias=alias, uri=milvus_url)
        self._milvus_alias = alias

    def _ensure_collection_exists(self, collection_name: str):
        if utility.has_collection(collection_name, using=self._milvus_alias):
            return
        schema = CollectionSchema(
            fields=self._collection_fields(),
            description="knowledge content vectors",
        )
        collection = Collection(collection_name, schema, using=self._milvus_alias)
        index_params = {
            "index_type": "IVF_FLAT",
            "metric_type": "L2",
            "params": {"nlist": 128},
        }
        collection.create_index("vector", index_params)
        collection.load()

    def _collection_fields(self) -> list[FieldSchema]:
        return [
            FieldSchema(name="id", dtype=DataType.INT64, is_primary=True, auto_id=False),
            FieldSchema(name="knowledge_id", dtype=DataType.INT64),
            FieldSchema(name="content", dtype=DataType.VARCHAR, max_length=4096),
            FieldSchema(name="vector", dtype=DataType.FLOAT_VECTOR, dim=self._vector_dimension()),
            FieldSchema(name="category", dtype=DataType.VARCHAR, max_length=255),
            FieldSchema(name="filename", dtype=DataType.VARCHAR, max_length=255),
        ]

    def _vector_dimension(self) -> int:
        model = self.embedding_model
        dim = getattr(model, "embedding_dimension", None) or getattr(model, "vector_size", None)
        if not dim:
            dim = 1536
        return dim

    def _split_content(self, content: str, knowledge_id: int, category: str | None, filename: str | None) -> list[Document]:
        splitter = RecursiveCharacterTextSplitter(chunk_size=500, chunk_overlap=100)
        chunks = splitter.split_text(content or "")
        documents: list[Document] = []
        for chunk in chunks:
            documents.append(Document(
                page_content=chunk,
                metadata={
                    "knowledge_id": knowledge_id,
                    "category": category,
                    "filename": filename,
                }
            ))
        return documents

    def _upsert_documents(self, collection_name: str, documents: list[Document], embeddings: list[list[float]]):
        collection = Collection(collection_name, using=self._milvus_alias)
        ids = [IdGeneratorUtils.get_next_id() for _ in documents]
        contents = [doc.page_content for doc in documents]
        collection.insert([
            ids,
            [doc.metadata.get("knowledge_id") for doc in documents],
            contents,
            embeddings,
            [doc.metadata.get("category", "") for doc in documents],
            [doc.metadata.get("filename", "") for doc in documents],
        ])
        collection.flush()