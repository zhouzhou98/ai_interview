package com.zhou.interview.executor.cmd;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.constants.AiInterviewConstants;
import com.zhou.interview.entity.enums.InterviewStatusEnums;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.event.AppResultEvent;
import com.zhou.interview.entity.event.ResumeEvent;
import com.zhou.interview.entity.model.AppAnswerModel;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.entity.model.AppResultModel;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.entity.vo.InterviewAppVo;
import com.zhou.interview.entity.vo.InterviewQuestionVo;
import com.zhou.interview.entity.vo.SubmitAnswerVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.executor.query.InterviewAppQry;
import com.zhou.interview.service.IAppAnswerService;
import com.zhou.interview.service.IAppResultService;
import com.zhou.interview.service.IAppService;
import com.zhou.interview.service.IResumeService;
import com.zhou.interview.service.impl.QuestionService;
import com.zhou.interview.utils.IdGenerateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class InterviewCmd {

    @Autowired
    private IResumeService resumeService;

    @Autowired
    private InterviewAppQry interviewAppQry;

    @Autowired
    private QuestionService questionService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IAppService appService;

    @Autowired
    private IAppResultService appResultService;

    @Autowired
    private IAppAnswerService appAnswerService;

    @Autowired
    private PulsarTemplate<AppResultEvent> pulsarTemplate;

    @Transactional
    public InterviewAppVo createApp(Long resumeId, Integer questionCount, Boolean forceCreate) {
        // 获取简历数据
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        var threadLocalUserDto = threadLocal.get();
        queryWrapper.eq(ResumeModel::getId, resumeId)
                .eq(ResumeModel::getUserId, threadLocalUserDto.getUserId());
        var dbResume = resumeService.getOne(queryWrapper);
        if (dbResume == null) {
            throw new BizException(ResultCodeEnums.RESUME_NOT_FOUND);
        }

        if (!Boolean.TRUE.equals(forceCreate)) {
            var unfinishedOpt = interviewAppQry.queryUnfinished(resumeId);
            if (unfinishedOpt.isPresent()) {
                log.info("检测到未完成的面试会话，返回现有会话: resumeId={}, appId={}",
                        resumeId, unfinishedOpt.get().getAppId());
                var interviewRes = unfinishedOpt.get();
                var questions = parseQuestions(interviewRes.getQuestion());

                var interviewResVo = InterviewAppVo.builder()
                        .appId(interviewRes.getAppId())
                        .resumeText(dbResume.getResumeText())
                        .totalQuestion(interviewRes.getTotalQuestion())
                        .currentQuestionIndex(interviewRes.getCurrentQuestionIdx())
                        .status(interviewRes.getStatus())
                        .questions(questions)
                        .build();
                interviewResVo.setId(interviewRes.getId());
                return interviewResVo;
            }
        }
        var appResId = IdGenerateUtils.getSnowflakeUtils().nextId();
        log.info("创建面试会话: resumeId={}, appResId={},题目数量：{}", resumeId, appResId, questionCount);

        var interviewQuestionVos = questionService.generateQuestions(resumeId, questionCount);
        log.info("成功生成 {} 个面试问题", interviewQuestionVos.size());

        // 构建app
        var appId = IdGenerateUtils.getSnowflakeUtils().nextId();
        var appModel = AppModel.builder()
                .title("模拟interview")
                .userId(threadLocalUserDto.getUserId())
                .status(InterviewStatusEnums.CREATED.getCode())
                .build();
        appModel.setId(appId);

        // 构建app result
        var appResultId = IdGenerateUtils.getSnowflakeUtils().nextId();
        var appResultModel = AppResultModel
                .builder()
                .appId(appId)
                .resumeId(resumeId)
                .currentQuestionIdx(0)
                .status(InterviewStatusEnums.CREATED.getCode())
                .totalQuestion(interviewQuestionVos.size())
                .question(JSONObject.toJSONString(interviewQuestionVos))
                .build();
        appResultModel.setId(appResultId);

        // 构建key存储
        var key = String.format(AiInterviewConstants.RESUME_APP_KEY_PREFIX, resumeId);
        redisTemplate.opsForValue().set(key, appResultId);

        appService.save(appModel);
        appResultService.save(appResultModel);

        return InterviewAppVo.builder()
                .id(appResultId)
                .appId(appId)
                .resumeText(dbResume.getResumeText())
                .totalQuestion(interviewQuestionVos.size())
                .currentQuestionIndex(0)
                .status(InterviewStatusEnums.CREATED.getCode())
                .questions(interviewQuestionVos)
                .build();
    }

    private List<InterviewQuestionVo> parseQuestions(String questionJson) {
        if (questionJson == null || questionJson.isBlank()) {
            return List.of();
        }
        try {
            return OBJECT_MAPPER.readValue(questionJson, new TypeReference<List<InterviewQuestionVo>>() {
            });
        } catch (Exception e) {
            log.warn("解析面试问题失败，返回空列表", e);
            return List.of();
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public SubmitAnswerVo submitAnswer(Long appResultId, String answer, Integer questionIndex) {
        var interviewAppVo = interviewAppQry.queryAppDetail(appResultId);
        var questions = interviewAppVo.getQuestions();
        if (questionIndex >= questions.size() || questionIndex < 0) {
            throw new BizException(ResultCodeEnums.QUESTION_INDEX_OUT_OF_BOUND);
        }

        var question = questions.get(questionIndex);
        question.setAnswer(answer);

        // 移动到下一题
        int newIndex = questionIndex + 1;

        // 检查是否全部完成
        boolean hasNextQuestion = newIndex < questions.size();
        var nextQuestion = hasNextQuestion ? questions.get(newIndex) : null;

        var newStatus = hasNextQuestion ? InterviewStatusEnums.IN_PROGRESS.getCode() : InterviewStatusEnums.COMPLETED.getCode();

        // 删除缓存数据
        if (Objects.equals(newStatus, InterviewStatusEnums.COMPLETED.getCode())) {
            var key = String.format(AiInterviewConstants.RESUME_APP_KEY_PREFIX, interviewAppVo.getResumeId());
            redisTemplate.delete(key);
        }

        // 保存答案
        var appAnswer = AppAnswerModel
                .builder()
                .appResultId(appResultId)
                .answer(answer)
                .questionIdx(questionIndex)
                .question(question.getQuestion())
                .category(question.getCategory())
                .build();
        var id = IdGenerateUtils.getSnowflakeUtils().nextId();
        appAnswer.setId(id);
        appAnswerService.save(appAnswer);

        // 更新会话数据
        UpdateWrapper<AppResultModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(AppResultModel::getId, appResultId)
                .set(AppResultModel::getCurrentQuestionIdx, newIndex)
                .set(AppResultModel::getStatus, newStatus);
        if (!hasNextQuestion) {
            updateWrapper
                    .lambda()
                    .set(AppResultModel::getStatus, InterviewStatusEnums.COMPLETED.getCode())
                    .set(AppResultModel::getEvaluateStatus, VectorStatusEnums.PENDING.getCode())
                    .set(AppResultModel::getCompletedAt, LocalDateTime.now());

            // 发送异步任务请求评估
            var event = AppResultEvent
                    .builder()
                    .appResultId(appResultId)
                    .build();
            pulsarTemplate.sendAsync("interview-topic", event).exceptionally(ex -> {
                log.error("发送异步任务请求评估失败", ex);
                return null;
            });
        }
        appResultService.update(updateWrapper);

        log.info("会话 {} 提交答案: 问题{}, 剩余{}题",
                appResultId, questionIndex, questions.size() - newIndex);

        return new SubmitAnswerVo(
                hasNextQuestion,
                nextQuestion,
                newIndex,
                questions.size()
        );

    }
}
