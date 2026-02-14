from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker, declarative_base

# 优先从config.py加载配置
from config.config import (
    mysql_host, mysql_port, mysql_user, mysql_password,
    mysql_database, mysql_charset, mysql_max_connections
)

# 构造数据库URL
SQLALCHEMY_DATABASE_URL = (
    f"mysql+pymysql://{mysql_user}:{mysql_password}"
    f"@{mysql_host}:{mysql_port}/{mysql_database}"
    f"?charset={mysql_charset}"
)

# 创建 SQLAlchemy Engine，并配置连接池参数（如最大连接数）
engine = create_engine(
    SQLALCHEMY_DATABASE_URL,
    pool_size=mysql_max_connections,      # 最大连接数
    pool_pre_ping=True,                   # 防止数据库断开自动重连
    pool_recycle=3600                     # 定期回收连接（秒），可避免MySQL超时
)

def get_db():
    session_local = sessionmaker(autocommit=False, autoflush=False, bind=engine)
    return session_local()


# # 创建 Session 工厂
# SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

# 声明映射基类
Base = declarative_base()

from contextlib import contextmanager

@contextmanager
def session_scope():
    """数据库 session 上下文管理器，用完自动关闭"""
    session = get_db()
    try:
        yield session
    except Exception:
        session.rollback()
        raise
    finally:
        session.close()
