package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.AppKnowledgeModel;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.entity.vo.AppVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IAppKnowledgeService;
import com.zhou.interview.service.IAppService;
import com.zhou.interview.service.IKnowledgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class RagChatQry {

    @Autowired
    private IAppService appService;

    @Autowired
    private IAppKnowledgeService appKnowledgeService;

    @Autowired
    private IKnowledgeService knowledgeService;

    public List<AppVo> queryList() {
        var threadLocalUserDto = threadLocal.get();
        var userId = threadLocalUserDto.getUserId();
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(AppModel::getUserId, userId)
                .orderByDesc(AppModel::getCreatedAt)
        ;
        return appService.list(queryWrapper).stream()
                .map(it -> {
                    LambdaQueryWrapper<AppKnowledgeModel> qryWrapper = new LambdaQueryWrapper<>();
                    qryWrapper.eq(AppKnowledgeModel::getAppId, it.getId());
                    var knowledgeMap = appKnowledgeService.list(qryWrapper).stream()
                            .map(AppKnowledgeModel::getKnowledgeId)
                            .map(knowledgeService::getById)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toMap(KnowledgeModel::getId, KnowledgeModel::getFilename));
                    return AppVo.builder()
                            .id(it.getId())
                            .title(it.getTitle())
                            .knowledges(knowledgeMap)
                            .userId(userId)
                            .build();
                })
                .toList();
    }

    public Flux<ServerSentEvent<String>> sendMessageStream(Long appId, String question) {
        // 获取app
        var threadLocalUserDto = threadLocal.get();
        var userId = threadLocalUserDto.getUserId();
        LambdaQueryWrapper<AppModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(AppModel::getId, appId)
                .eq(AppModel::getUserId, userId)
        ;
        var app = appService.getOne(queryWrapper);
        if (app == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }

        // 获取知识库id
        LambdaQueryWrapper<AppKnowledgeModel> qryWrapper = new LambdaQueryWrapper<>();
        qryWrapper.eq(AppKnowledgeModel::getAppId, appId);
        var knowledgeIds = appKnowledgeService.list(qryWrapper).stream()
                .map(AppKnowledgeModel::getKnowledgeId)
                .toList();

        var payload = Map.<String, Object>of(
                "user_id", userId,
                "app_id", appId,
                "knowledge_ids", knowledgeIds,
                "question", question
        );

        return ragChatClient.post()
                .uri("/api/v1/rag_chat/stream")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .onStatus(
                        status -> !status.is2xxSuccessful(),
                        response -> response.bodyToMono(String.class)
                                .defaultIfEmpty("empty response")
                                .flatMap(errorMsg -> {
                                    log.error("RAG chat 接口异常: {}", errorMsg);
                                    return Mono.error(new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR));
                                })
                )
                .bodyToFlux(new org.springframework.core.ParameterizedTypeReference<ServerSentEvent<String>>() {
                });
    }

    private final WebClient ragChatClient = WebClient.builder()
            .baseUrl("http://localhost:8000")
            .build();
}
