import time
import random

"""
雪花算法
"""


def wait_for_next_millis(last_timestamp):
    timestamp = int(time.time() * 1000)
    while timestamp <= last_timestamp:
        timestamp = int(time.time() * 1000)
    return timestamp

class SnowFlake:
    def __init__(self, worker_id, data_center_id):
        ### 机器标识ID
        self.worker_id = worker_id
        ### 数据中心ID
        self.data_center_id = data_center_id
        ### 计数序列号
        self.sequence = 0
        ### 时间戳
        self.last_timestamp = -1

    def next_id(self):
        timestamp = int(time.time() * 1000)
        if timestamp < self.last_timestamp:
            raise Exception("Clock moved backwards. Refusing to generate id for %d milliseconds" % abs(
                timestamp - self.last_timestamp))
        if timestamp == self.last_timestamp:
            self.sequence = (self.sequence + 1) & 4095
            if self.sequence == 0:
                timestamp = wait_for_next_millis(self.last_timestamp)
        else:
            self.sequence = 0
        self.last_timestamp = timestamp
        return ((timestamp - 1288834974657) << 22) | (self.data_center_id << 17) | (
                    self.worker_id << 12) | self.sequence


class IdGeneratorUtils:
    _worker_id = random.randint(1, 31)  # 启动时随机生成一次，之后固定
    _data_center_id = random.randint(1, 31)
    _snowflake = SnowFlake(_worker_id, _data_center_id)

    @staticmethod
    def get_next_id():
        return IdGeneratorUtils._snowflake.next_id()

if __name__ == '__main__':
    id_list = []
    for i in range(10000000):
        next_id = IdGeneratorUtils.get_next_id()
        # print(next_id)
        id_list.append(next_id)

    print(len(set(id_list)))
