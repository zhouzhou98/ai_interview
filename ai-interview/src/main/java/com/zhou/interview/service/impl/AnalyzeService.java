package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.service.IResumeService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AnalyzeService {

    @Autowired
    private IResumeService resumeService;

    public void analyze(Long resumeId) {
        log.info("开始异步分析resume：{}", resumeId);

        // 更新状态为处理中
        UpdateWrapper<ResumeModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(ResumeModel::getId, resumeId)
                .set(ResumeModel::getAnalyzeStatus, VectorStatusEnums.PROCESSING.getCode());
        resumeService.update(updateWrapper);

        // 发送分析请求
        var analyzeUrl = "http://127.0.0.1:8000/api/v1/resume/analyze?resume_id=" + resumeId;
        var client = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.MINUTES)
                .readTimeout(5, TimeUnit.MINUTES)
                .writeTimeout(5, TimeUnit.MINUTES)
                .callTimeout(5, TimeUnit.MINUTES)
                .build();
        var body = RequestBody.create("", MediaType.parse("application/json"));
        var request = new Request.Builder()
                .url(analyzeUrl)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try (Response response = client.newCall(request).execute()) {
                var responseBody = response.body() != null ? response.body().string() : "";
                log.info("分析请求响应: attempt={}, status={}, body={}", attempt, response.code(), responseBody);
                boolean analyzeSuccess = response.isSuccessful() && isAnalyzeSuccess(responseBody);
                if (analyzeSuccess) {
                    return;
                }
                log.error("分析接口返回异常, resumeId={}，response={}", resumeId, responseBody);
                if (attempt == maxAttempts) {
                    markAnalyzeFailed(resumeId, "分析接口返回状态：" + response.code());
                } else {
                    log.info("分析请求失败，准备重试下一次");
                }
            } catch (Exception e) {
                log.error("发送分析请求失败", e);
                if (attempt == maxAttempts) {
                    markAnalyzeFailed(resumeId, e.getMessage());
                } else {
                    log.info("分析请求异常，准备重试下一次");
                }
            }
        }
    }

    private void markAnalyzeFailed(Long resumeId, String errorMsg) {
        UpdateWrapper<ResumeModel> updateWrapper = new UpdateWrapper<>();
        updateWrapper.lambda()
                .eq(ResumeModel::getId, resumeId)
                .set(ResumeModel::getAnalyzeStatus, VectorStatusEnums.FAILED.getCode())
                .set(ResumeModel::getAnalyzeErrorMsg, errorMsg);
        resumeService.update(updateWrapper);
    }

    private boolean isAnalyzeSuccess(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return false;
        }
        try {
            var result = OBJECT_MAPPER.readValue(responseBody, Result.class);
            return Result.isSuccess(result);
        } catch (Exception e) {
            log.warn("解析分析响应失败: {}", responseBody, e);
            return false;
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}
