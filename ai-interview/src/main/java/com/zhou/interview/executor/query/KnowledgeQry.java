package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.entity.vo.KnowledgeVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.manager.OssManager;
import com.zhou.interview.service.IKnowledgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class KnowledgeQry {

    @Autowired
    private IKnowledgeService knowledgeService;

    @Autowired
    private OssManager ossManager;

    public List<KnowledgeVo> list() {
        LambdaQueryWrapper<KnowledgeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(KnowledgeModel::getCreatedAt);
        return knowledgeService.list(queryWrapper).stream().map(it ->
                KnowledgeVo.builder()
                .id(it.getId())
                .fileHash(it.getFileHash())
                .filename(it.getFilename())
                .fileSize(it.getFileSize())
                .contentType(it.getContentType())
                .ossUrl(it.getOssUrl())
                .vectorStatus(it.getVectorStatus())
                .vectorError(it.getVectorError())
                .chunkCount(it.getChunkCount())
                .content(it.getContent())
                .createdAt(it.getCreatedAt())
                .updatedAt(it.getUpdatedAt())
                .build()
        ).toList();

    }

    public KnowledgeVo getDetail(Long id) {
        var model = knowledgeService.getById(id);
        if (model == null) {
            throw new BizException(ResultCodeEnums.KNOWLEDGE_NOT_EXIST);
        }
        return KnowledgeVo.builder()
                .id(model.getId())
                .fileHash(model.getFileHash())
                .filename(model.getFilename())
                .fileSize(model.getFileSize())
                .contentType(model.getContentType())
                .ossUrl(model.getOssUrl())
                .vectorStatus(model.getVectorStatus())
                .vectorError(model.getVectorError())
                .chunkCount(model.getChunkCount())
                .content(model.getContent())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }

    public List<String> getAllCategories() {
        return knowledgeService.list().stream().map(KnowledgeModel::getCategory).distinct().toList();
    }

    public ResponseEntity<byte[]> downloadKnowledge(Long id) {
        KnowledgeModel model = knowledgeService.getById(id);
        if (model == null) {
            throw new BizException(ResultCodeEnums.KNOWLEDGE_NOT_EXIST);
        }

        // oss 获取文件内容
        var objName = model.getOssUrl().replace("https://xinchat.oss-cn-guangzhou.aliyuncs.com/", "");
        byte[] bytes = ossManager.getFileContent(objName);

        String filename = model.getOriginalFilename();
        String encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + encodedFilename + "\"; filename*=UTF-8''" + encodedFilename)
                .header(HttpHeaders.CONTENT_TYPE,
                        model.getContentType() != null ? model.getContentType()
                                : MediaType.APPLICATION_OCTET_STREAM_VALUE)
                .body(bytes);
    }


    public Flux<ServerSentEvent<String>> queryKnowledgeStream(String question, List<Long> knowledgeIds) {


        var payload = Map.<String, Object>of(
                "knowledge_ids", knowledgeIds,
                "question", question
        );

        return knowledgeClient.post()
                .uri("/api/v1/knowledge/stream")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(payload)
                .retrieve()
                .onStatus(
                        status -> !status.is2xxSuccessful(),
                        response -> response.bodyToMono(String.class)
                                .defaultIfEmpty("unknown error")
                                .flatMap(errorMsg -> {
                                    log.error("knowledge stream 接口异常: {}", errorMsg);
                                    return Mono.error(new BizException(ResultCodeEnums.SYSTEM_EXECUTION_ERROR));
                                })
                )
                .bodyToFlux(new ParameterizedTypeReference<ServerSentEvent<String>>() {
                });
    }

    private final WebClient knowledgeClient = WebClient.builder()
            .baseUrl("http://localhost:8000")
            .build();
}
