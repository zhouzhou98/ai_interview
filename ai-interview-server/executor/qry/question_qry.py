import json
import logging

from agent.interview_agent import create_interview_agent, get_user_prompt
from entity.dto.question import QuestionDistributionDto
from exception.exception import BizException
from mapper.resume_mapper import ResumeMapper
from tools.chat_tools import get_chat_tools

logger = logging.getLogger(__name__)

class QuestionQry:
    def __init__(self):
        self.resume_mapper = ResumeMapper()
        self.agent = create_interview_agent([])

        self.PROJECT_RATIO = 0.20  # 20% 项目经历
        self.MYSQL_RATIO = 0.20  # 20% MySQL
        self.REDIS_RATIO = 0.20  # 20% Redis
        self.JAVA_BASIC_RATIO = 0.10  # 10% Java基础
        self.JAVA_COLLECTION_RATIO = 0.10  # 10% 集合
        self.JAVA_CONCURRENT_RATIO = 0.10  # 10% 并发
        self.SPRING_RATIO = 0.10

    def calculate_distribution(self, question_count: int) -> QuestionDistributionDto:
        project = max(1, round(question_count * self.PROJECT_RATIO))
        mysql = max(1, round(question_count * self.MYSQL_RATIO))
        redis = max(1, round(question_count * self.REDIS_RATIO))
        java_basic = max(1, round(question_count * self.JAVA_BASIC_RATIO))
        java_collection = round(question_count * self.JAVA_COLLECTION_RATIO)
        java_concurrent = round(question_count * self.JAVA_CONCURRENT_RATIO)
        spring = question_count - project - mysql - redis - java_basic - java_collection - java_concurrent
        spring = max(0, spring)
        return QuestionDistributionDto(
            project=project,
            mysql=mysql,
            redis=redis,
            java_basic=java_basic,
            java_collection=java_collection,
            java_concurrent=java_concurrent,
            spring=spring,
        )

    async def generate_question(self, resume_id: int, question_count: int):
        # 获取简历数据
        resume = await self.resume_mapper.select_by_id(resume_id)

        # 获取interview内容
        resume_text = resume.resume_text

        # 获取问题分布
        question_distribution_dto = self.calculate_distribution(question_count)

        # 获取用户提示词
        user_prompt = get_user_prompt(resume_text, question_count, question_distribution_dto)
        print("user_prompt:", user_prompt)
        response = await self.agent.ainvoke({"input": user_prompt})

        if 'output' in response:
            output = response['output']
            logger.info(f"模型返回：{output}")
            if not output:
                raise BizException("模型未返回任何内容")
            return json.loads(output.replace("```json", '').replace("```", ''))['questions']  # 去除首尾空白字符
        else:
            raise BizException("数据请求失败")


