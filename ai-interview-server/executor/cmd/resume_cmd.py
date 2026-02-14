import json
import logging

from agent.resume_agent import create_resume_agent, get_user_prompt
from exception.exception import BizException
from mapper.resume_mapper import ResumeMapper

logger = logging.getLogger(__name__)

class ResumeCmd:
    def __init__(self):
        self.resume_mapper = ResumeMapper()
        self.agent = create_resume_agent()


    async def analyze_resume(self, resume_id: int):
        resume = await self.resume_mapper.select_by_id(resume_id)
        if not resume:
            raise BizException(f"{resume_id} 简历不存在", 601)
        resume_text = resume.resume_text

        if not resume_text:
            raise BizException("简历文本为空，无法调用审计模型", 602)
        user_prompt = get_user_prompt(resume_text)
        print(user_prompt)

        response = await self.agent.ainvoke({"input": user_prompt})

        if 'output' in response:
            output = response['output']
            logger.info(f"模型返回：{output}")

            if not output:
                await self.resume_mapper.update_analyze_status(resume.id, -1, "模型未返回任何内容")
                raise BizException("模型未返回任何内容")

            clean_output = output.strip()

            if "```json" in clean_output:
                clean_output = clean_output.replace("```json", "").replace("```", "")
            logger.info(f"模型返回结果：{clean_output}")
            try:
                analyze_result = json.loads(clean_output)
            except json.JSONDecodeError as err:
                await self.resume_mapper.update_analyze_status(resume.id, -1, "模型返回格式错误")
                raise BizException("模型返回格式异常") from err

            await self.resume_mapper.upsert_resume_analyze(resume.id, analyze_result)
            await self.resume_mapper.update_analyze_status(resume.id, 2, None)
            return clean_output  # 去除首尾空白字符
        else:
            await self.resume_mapper.update_analyze_status(resume.id, -1, "模型未返回任何内容")
            raise BizException("数据请求失败")



