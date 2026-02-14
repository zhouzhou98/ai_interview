import json
import logging

from agent.evaluate_agent import create_evaluate_agent, get_user_prompt
from config.mysql_config import session_scope
from entity.model.app_result_model import AppResultModel
from exception.exception import BizException
from mapper.app_answer_mapper import AppAnswerMapper
from mapper.app_result_mapper import AppResultMapper
from mapper.resume_mapper import ResumeMapper
from tools.chat_tools import get_chat_tools

logger = logging.getLogger(__name__)

class EvaluateCmd:

    def __init__(self):
        self.resume_mapper = ResumeMapper()
        self.app_answer_mapper = AppAnswerMapper()
        self.app_result_mapper = AppResultMapper()
        self.agent = create_evaluate_agent(get_chat_tools())

    def build_qa_records(self, questions: list[dict]) -> str:
        sb = []
        for q in questions:
            print('q', q)
            sb.append(
                f"问题{q['questionIndex']} [{q['category']}]: {q['question']}\n"
            )
            sb.append(
                f"回答: {q['user_answer'] if q['user_answer'] is not None else '(未回答)'}\n\n"
            )
        return "".join(sb)

    async def evaluate(self, app_result_id: int):
        app_result = await self.app_result_mapper.select_by_id(app_result_id)


        if not app_result:
            raise BizException("会话数据不存在")

        # 获取问题列表
        questions = json.loads(app_result.question)

        # 获取用户的回答
        answers = await self.app_answer_mapper.select_by_app_result_id(app_result_id)

        # 获取简历
        resume_id = app_result.resume_id
        resume = await self.resume_mapper.select_by_id(resume_id)
        resume_text = resume.resume_text

        try:
            answer_map = {answer.question_idx: answer.answer for answer in answers}
            for question in questions:
                question_idx = question["questionIndex"] - 1
                question['user_answer'] = answer_map.get(question_idx)

            resume_summary = resume_text[:500] + "..." if len(resume_text) > 500 else resume_text
            qa_questions = self.build_qa_records(questions)

            user_prompt = get_user_prompt(resume_summary, qa_questions)

            async for chunk in self.agent.astream({"input": user_prompt}):
                logger.info(f"chunk结果: {chunk}")
                if 'output' not in chunk:
                    raise BizException("无效的输出")

                content = chunk['output'].replace("```json", "").replace("```", "")
                json_content = json.loads(content)

                strength = json_content.get("strength") or []
                suggestions = json_content.get("improvement") or []
                reference_answer = json_content.get("referenceAnswer") or []
                overall_score = json_content.get("overallScore")
                overall_feedback = json_content.get("overallFeedback")
                category_score = json_content.get("categoryScore")
                question_details = json_content.get("questionDetail") or []
                improvement = json_content.get("improvement")

                app_result.status = 3
                app_result.overall_score = overall_score
                app_result.overall_feedback = overall_feedback
                app_result.strength = json.dumps(strength, ensure_ascii=False)
                app_result.suggestion = json.dumps(suggestions, ensure_ascii=False)
                app_result.reference_answer = json.dumps(reference_answer, ensure_ascii=False)
                app_result.evaluate_status = 1
                app_result.categroy_score = json.dumps(category_score, ensure_ascii=False)
                app_result.improvement = json.dumps(improvement, ensure_ascii=False)

                print("更新数据：app_result", app_result)
                await self.app_result_mapper.update_data(app_result)

                for question_detail in question_details:
                    question_idx = question_detail["questionIndex"] - 1
                    question_ctx = question_detail["question"]
                    score = question_detail["score"]
                    feedback = question_detail["feedback"]
                    reference = reference_answer[question_idx]['referenceAnswer']
                    key_point = json.dumps(reference_answer[question_idx]["keyPoint"], ensure_ascii=False)

                    await self.app_answer_mapper.update_data(
                        question_idx,
                        app_result_id,
                        question_ctx,
                        key_point,
                        score,
                        feedback,
                        reference,
                    )
        except Exception as err:
            error_msg = str(err)
            app_result.evaluate_error = error_msg
            app_result.evaluate_status = -1
            await self.app_result_mapper.update_data_status(app_result.id, app_result.evaluate_status, error_msg)
            raise err




