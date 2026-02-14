package com.zhou.interview.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.vo.InterviewQuestionVo;
import com.zhou.interview.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class QuestionService {

    public List<InterviewQuestionVo> generateQuestions(Long resumeId, Integer questionCount) {
        var payload = Map.<String, Object>of(
                "resume_id", resumeId,
                "question_count", questionCount
        );
        try {
            var json = OBJECT_MAPPER.writeValueAsString(payload);
            var body = RequestBody.create(json, MediaType.parse("application/json"));
            var request = new Request.Builder()
                    .url("http://localhost:8000/api/v1/resume/generate_question")
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try (Response response = OKHTTP_CLIENT.newCall(request).execute()) {
                var responseBody = response.body() != null ? response.body().string() : "";
                if (!response.isSuccessful()) {
                    log.error("生成面试题失败，status={}, body={}", response.code(), responseBody);
                    throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR);
                }
                if (responseBody.isBlank()) {
                    return List.of();
                }
                var rootNode = OBJECT_MAPPER.readTree(responseBody);
                int code = rootNode.path("code").asInt(-1);
                if (code != 200) {
                    var msg = rootNode.path("msg").asText("");
                    log.error("生成面试题接口返回非 200 结果: code={}, msg={}", code, msg);
                    throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR);
                }
                var dataNode = rootNode.path("data");
                if (dataNode.isMissingNode() || !dataNode.isArray()) {
                    return List.of();
                }
                List<InterviewQuestionVo> questions = new ArrayList<>();
                int index = 1;
                for (JsonNode item : dataNode) {
                    var question = item.path("question").asText("");
                    var typeCode = item.path("type").asText("");
                    var category = item.path("category").asText("");
                    questions.add(InterviewQuestionVo.builder()
                            .questionIndex(index++)
                            .question(question)
                            .questionType(typeCode)
                            .category(category)
                            .build());
                }
                return questions;
            }
        } catch (Exception e) {
            log.error("调用题目生成接口失败", e);
            return generateDefaultQuestions(questionCount);
        }
    }

    private List<InterviewQuestionVo> generateDefaultQuestions(int count) {
        List<InterviewQuestionVo> questions = new ArrayList<>();

        String[][] defaultQuestions = {
                {"请介绍一下你在简历中提到的最重要的项目，你在其中承担了什么角色？", "PROJECT", "项目经历"},
                {"MySQL的索引有哪些类型？B+树索引的原理是什么？", "MYSQL", "MySQL"},
                {"Redis支持哪些数据结构？各自的使用场景是什么？", "REDIS", "Redis"},
                {"Java中HashMap的底层实现原理是什么？JDK8做了哪些优化？", "JAVA_COLLECTION", "Java集合"},
                {"synchronized和ReentrantLock有什么区别？", "JAVA_CONCURRENT", "Java并发"},
                {"Spring的IoC和AOP原理是什么？", "SPRING", "Spring"},
                {"MySQL事务的ACID特性是什么？隔离级别有哪些？", "MYSQL", "MySQL"},
                {"Redis的持久化机制有哪些？RDB和AOF的区别？", "REDIS", "Redis"},
                {"Java的垃圾回收机制是怎样的？常见的GC算法有哪些？", "JAVA_BASIC", "Java基础"},
                {"线程池的核心参数有哪些？如何合理配置？", "JAVA_CONCURRENT", "Java并发"},
        };

        for (int i = 0; i < Math.min(count, defaultQuestions.length); i++) {
            questions.add(
                    InterviewQuestionVo
                            .builder()
                            .questionIndex(i)
                            .question(defaultQuestions[i][0])
                            .questionType(defaultQuestions[i][1])
                            .category(defaultQuestions[i][2])
                            .build());
        }

        return questions;
    }

    private static final OkHttpClient OKHTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .writeTimeout(5, TimeUnit.MINUTES)
            .callTimeout(5, TimeUnit.MINUTES)
            .build();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private static final Map<String, Integer> QUESTION_TYPE_MAP = Map.ofEntries(
            Map.entry("PROJECT", 1),
            Map.entry("MYSQL", 2),
            Map.entry("REDIS", 3),
            Map.entry("JAVA_BASIC", 4),
            Map.entry("JAVA_COLLECTION", 5),
            Map.entry("JAVA_CONCURRENT", 6),
            Map.entry("SPRING_BOOT", 7)
    );
}
