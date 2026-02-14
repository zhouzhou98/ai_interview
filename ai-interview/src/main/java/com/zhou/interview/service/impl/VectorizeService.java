package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IKnowledgeService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class VectorizeService {

    @Autowired
    private IKnowledgeService knowledgeService;


    public void vectorize(Long knowledgeId) {
        var vectorUrl = "http://127.0.0.1:8000/api/v1/knowledge/vectorize";
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .callTimeout(300, java.util.concurrent.TimeUnit.SECONDS)
                .build();
        String json = "{\"knowledge_id\": " + knowledgeId + "}";
        RequestBody body = RequestBody.create(json, MediaType.parse("application/json"));
        Request req = new Request.Builder()
                .url(vectorUrl)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();
        try (Response response = client.newCall(req).execute()) {
            var bodyText = response.body() != null ? response.body().string() : "";
            log.info("向量化请求成功, 响应: {}", bodyText);
            if (!response.isSuccessful() || !isVectorizeSuccess(bodyText)) {
                log.error("向量化接口返回异常，response: {}, body: {}", response.code(), bodyText);
                throw new BizException(ResultCodeEnums.VECTOR_EXECUTION_ERROR);
            }
        } catch (Exception e) {
            log.error("向量化异常", e);
            UpdateWrapper<KnowledgeModel> updateWrapper = new UpdateWrapper<>();
            updateWrapper.lambda()
                    .eq(KnowledgeModel::getId, knowledgeId)
                    .set(KnowledgeModel::getVectorStatus, VectorStatusEnums.FAILED.getCode())
                    .set(KnowledgeModel::getVectorError, e.getMessage())
            ;
            knowledgeService.update(updateWrapper);

            throw new BizException(ResultCodeEnums.VECTOR_EXECUTION_ERROR);

        }
    }

    private boolean isVectorizeSuccess(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return false;
        }
        try {
            var result = OBJECT_MAPPER.readValue(responseBody, Result.class);
            return Result.isSuccess(result);
        } catch (Exception e) {
            log.warn("解析向量化响应失败: {}", responseBody, e);
            return false;
        }
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
}
