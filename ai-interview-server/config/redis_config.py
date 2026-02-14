import redis
from config.config import redis_host, redis_port, redis_db, redis_password, redis_max_connections

class RedisClient:
    _pool = None
    _instance = None

    @classmethod
    def get_pool(cls):
        if cls._pool is None:
            cls._pool = redis.ConnectionPool(
                host=redis_host,
                port=redis_port,
                password=redis_password,
                db=redis_db,
                max_connections=redis_max_connections,
                decode_responses=True
            )
        return cls._pool

    @classmethod
    def get_instance(cls):
        if cls._instance is None:
            cls._instance = redis.Redis(connection_pool=cls.get_pool())
        return cls._instance

class RedisRedLock:
    def __init__(self, client):
        self.client = client

    def acquire(self, name, expire=10, retry_times=3, retry_interval=0.2):
        import uuid
        import time
        lock_id = str(uuid.uuid4())
        for _ in range(retry_times):
            if self.client.set(name, lock_id, nx=True, ex=expire):
                return lock_id
            time.sleep(retry_interval)
        return None

    def release(self, name, lock_id):
        script = """
        if redis.call('get', KEYS[1]) == ARGV[1] then
            return redis.call('del', KEYS[1])
        else
            return 0
        end
        """
        return self.client.eval(script, 1, name, lock_id)


