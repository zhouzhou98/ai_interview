package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.constants.AiInterviewConstants;
import com.zhou.interview.entity.dto.CategoryScoreDto;
import com.zhou.interview.entity.dto.InterviewReportDto;
import com.zhou.interview.entity.dto.QuestionEvaluationDto;
import com.zhou.interview.entity.enums.InterviewStatusEnums;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.AppAnswerModel;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.entity.model.AppResultModel;
import com.zhou.interview.entity.dto.ReferenceAnswerDto;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.entity.vo.InterviewAppVo;
import com.zhou.interview.entity.vo.InterviewQuestionVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IAppAnswerService;
import com.zhou.interview.service.IAppResultService;
import com.zhou.interview.service.IAppService;
import com.zhou.interview.service.IResumeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.*;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class InterviewAppQry {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IAppResultService appResultService;

    @Autowired
    private IAppService appService;

    @Autowired
    private IResumeService resumeService;

    @Autowired
    private IAppAnswerService appAnswerService;

    private static final List<Integer> UNFINISHED_STATUSES = Arrays.asList(
            InterviewStatusEnums.CREATED.getCode(),
            InterviewStatusEnums.IN_PROGRESS.getCode()
    );

    public Optional<AppResultModel> queryUnfinished(Long resumeId) {
        var key = String.format(AiInterviewConstants.RESUME_APP_KEY_PREFIX, resumeId);
        try {
            var cachedId = Optional.ofNullable(redisTemplate.opsForValue().get(key))
                    .map(Object::toString)
                    .orElse(null);
            if (cachedId != null) {
                var cachedResult = findUnfinishedResume(resumeId, cachedId);
                if (cachedResult.isPresent()) {
                    return cachedResult;
                }
                redisTemplate.delete(key);
            }
            return findUnfinishedResume(resumeId, null);
        } catch (Exception e) {
            log.error("查询面试结果失败", e);
            return Optional.empty();
        }
    }

    private Optional<AppResultModel> findUnfinishedResume(Long resumeId, String appResultId) {
        LambdaQueryWrapper<AppResultModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppResultModel::getResumeId, resumeId)
                .in(AppResultModel::getStatus, UNFINISHED_STATUSES);
        if (appResultId != null) {
            queryWrapper.eq(AppResultModel::getId, appResultId);
        }
        return Optional.ofNullable(appResultService.getOne(queryWrapper));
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

    /**
     * 获取模拟interview详情
     */
    public InterviewAppVo queryAppDetail(Long appResultId) {
        LambdaQueryWrapper<AppResultModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(AppResultModel::getId, appResultId);
        var dbAppResult = appResultService.getOne(queryWrapper);
        var appId = dbAppResult.getAppId();
        var resumeId = dbAppResult.getResumeId();
        LambdaQueryWrapper<AppModel> qryWrapper = new LambdaQueryWrapper<>();
        qryWrapper.eq(AppModel::getId, appId)
                .eq(AppModel::getUserId, threadLocal.get().getUserId())
        ;

        LambdaQueryWrapper<ResumeModel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResumeModel::getId, resumeId);
        var dbResume = resumeService.getOne(wrapper);
        var dbApp = appService.getBaseMapper().selectOne(qryWrapper);
        if (dbApp == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }
        var interviewQuestionVos = parseQuestions(dbAppResult.getQuestion());
        return InterviewAppVo.builder()
                .id(dbApp.getId())
                .resumeId(resumeId)
                .appId(appId)
                .resumeText(dbResume.getResumeText())
                .totalQuestion(dbAppResult.getTotalQuestion())
                .currentQuestionIndex(dbAppResult.getCurrentQuestionIdx())
                .status(dbAppResult.getStatus())
                .questions(interviewQuestionVos)
                .build();
    }

    public Map<String, Object> getCurrentQuestion(Long appResultId) {
        var interviewAppVo = queryAppDetail(appResultId);

        if (interviewAppVo.getCurrentQuestionIndex() >= interviewAppVo.getQuestions().size()) {
            return Map.of(
                    "completed", true,
                    "message", "所有问题已回答完毕"
            );
        }

        if (Objects.equals(interviewAppVo.getStatus(), InterviewStatusEnums.CREATED.getCode())) {
            UpdateWrapper<AppResultModel> updateWrapper = new UpdateWrapper<>();
            updateWrapper
                    .lambda()
                    .set(AppResultModel::getStatus, InterviewStatusEnums.IN_PROGRESS.getCode())
                    .eq(AppResultModel::getId, appResultId);
            appResultService.update(updateWrapper);
        }
        return Map.of(
                "completed", false,
                "questionIndex", interviewAppVo.getCurrentQuestionIndex(),
                "question", interviewAppVo.getQuestions().get(interviewAppVo.getCurrentQuestionIndex()).getQuestion()
        );
    }

    public InterviewReportDto getReport(Long appResultId) {
        var appResult = appResultService.getById(appResultId);

        LambdaQueryWrapper<AppAnswerModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(AppAnswerModel::getAppResultId, appResultId)
                .orderByAsc(AppAnswerModel::getQuestionIdx)
        ;
        var questionDetails = appAnswerService.list(queryWrapper).stream().map(
                it -> QuestionEvaluationDto.builder()
                        .questionIndex(it.getQuestionIdx())
                        .question(it.getQuestion())
                        .category(it.getCategory())
                        .userAnswer(it.getAnswer())
                        .score(it.getScore())
                        .feedback(it.getFeedback())
                        .build()
        ).toList();

        return InterviewReportDto.builder()
                .appResultId(appResultId)
                .totalQuestion(appResult.getTotalQuestion())
                .overallScore(appResult.getOverallScore())
                .categoryScore(parseCategoryScores(appResult.getCategroyScore()))
                .questionDetail(questionDetails)
                .overallFeedback(appResult.getOverallFeedback())
                .strength(parseStringList(appResult.getStrength()))
                .improvement(parseStringList(appResult.getImprovement()))
                .referenceAnswer(parseReferenceAnswers(appResult.getReferenceAnswer()))
                .build();
    }

    private List<CategoryScoreDto> parseCategoryScores(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<CategoryScoreDto>>() {
            });
        } catch (Exception e) {
            log.warn("解析 categoryScore 失败，返回空列表", e);
            return List.of();
        }
    }

    private List<String> parseStringList(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        var trimmed = raw.trim();
        if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
            try {
                return OBJECT_MAPPER.readValue(trimmed, new TypeReference<List<String>>() {
                });
            } catch (Exception e) {
                log.warn("解析字符串列表失败，尝试按分隔符拆分", e);
            }
        }
        return Arrays.stream(trimmed.split("[,;\\r?\\n]+"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private List<ReferenceAnswerDto> parseReferenceAnswers(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        try {
            return OBJECT_MAPPER.readValue(raw, new TypeReference<List<ReferenceAnswerDto>>() {
            });
        } catch (Exception e) {
            log.warn("解析 referenceAnswer 失败，返回空列表", e);
            return List.of();
        }
    }
}
