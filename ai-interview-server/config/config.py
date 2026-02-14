import os
from dotenv import load_dotenv

# 决定加载哪个环境 默认开发
env = os.getenv("ENV", "dev")
env_file = f"./env/.env.{env}"
dotenv_path = os.path.join(os.path.dirname(__file__), "..", env_file)
load_dotenv(dotenv_path)

# 获取redis配置
redis_host = os.getenv("REDIS_HOST", "localhost")
redis_port = int(os.getenv("REDIS_PORT", "6379"))
redis_password = os.getenv("REDIS_PASSWORD", None)
redis_db = int(os.getenv("REDIS_DB", "0"))
redis_max_connections = int(os.getenv("REDIS_MAX_CONNECTIONS", "100"))

# 获取mysql配置
mysql_host = os.getenv("MYSQL_HOST", "localhost")
mysql_port = int(os.getenv("MYSQL_PORT", "3306"))
mysql_user = os.getenv("MYSQL_USER", "root")
mysql_password = os.getenv("MYSQL_PASSWORD", "")
mysql_database = os.getenv("MYSQL_DATABASE", "")
mysql_charset = os.getenv("MYSQL_CHARSET", "utf8mb4")
mysql_min_cached = int(os.getenv("MYSQL_MIN_CACHED", "10"))
mysql_max_cached = int(os.getenv("MYSQL_MAX_CACHED", "20"))
mysql_max_shared = int(os.getenv("MYSQL_MAX_SHARED", "10"))
mysql_max_connections = int(os.getenv("MYSQL_MAX_CONNECTIONS", "20"))
mysql_creator = os.getenv("MYSQL_CREATOR", "pymysql")

# MILVUS_URL
milvus_url = os.getenv("MILVUS_URL", "http://localhost:19530")

# llm配置
llm_text_model_name = os.getenv("LLM_TEXT_MODEL_NAME", "text-embedding-v2")
llm_text_model_path = os.getenv("LLM_TEXT_BASE_URL", "https://dashscope.aliyuncs.com/compatible-mode/v1")
llm_text_api_key = os.getenv("LLM_TEXT_API_KEY", "xxxx")
llm_text_temperature = float(os.getenv("LLM_TEXT_TEMPERATURE", "0.7"))

llm_model_name = os.getenv("LLM_MODEL_NAME", "qwen-plus")
llm_base_url = os.getenv("LLM_BASE_URL", "https://dashscope.aliyuncs.com/compatible-mode/v1")
llm_api_key = os.getenv("LLM_API_KEY", "xxx")
llm_temperature = float(os.getenv("LLM_TEMPERATURE", "0.7"))
llm_streaming = bool(os.getenv("LLM_STREAMING", "True"))