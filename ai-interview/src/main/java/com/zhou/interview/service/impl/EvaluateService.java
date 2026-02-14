package com.zhou.interview.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.dto.InterviewReportDto;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.exception.BizException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class EvaluateService {

    public InterviewReportDto commitEvaluate(Long appResultId) {
        log.info("提交评估: {}", appResultId);
        var request = new Request.Builder()
                .url("http://localhost:8000/api/v1/evaluate/interview?app_result_id=" + appResultId)
                .post(RequestBody.create("", MediaType.parse("application/json")))
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            var body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful() || body.isBlank()) {
                log.error("评估接口失败, status={}, body={}", response.code(), body);
                throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR);
            }
            return OBJECT_MAPPER.readValue(body, InterviewReportDto.class);
        } catch (Exception e) {
            log.error("调用评估接口失败", e);
            throw new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR);
        }
    }

    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.MINUTES)
            .readTimeout(5, TimeUnit.MINUTES)
            .writeTimeout(5, TimeUnit.MINUTES)
            .callTimeout(5, TimeUnit.MINUTES)
            .build();

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}
