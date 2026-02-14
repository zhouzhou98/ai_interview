package com.zhou.interview.executor.cmd;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.event.KnowledgeEvent;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.executor.query.DocumentParseQry;
import com.zhou.interview.executor.query.FileQry;
import com.zhou.interview.manager.OssManager;
import com.zhou.interview.service.IKnowledgeService;
import com.zhou.interview.service.impl.VectorizeService;
import com.zhou.interview.utils.IdGenerateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;


@Slf4j
@Component
public class KnowledgeCmd {

    @Autowired
    private DocumentParseQry documentParseCmd;

    @Autowired
    private IKnowledgeService knowledgeService;



    @Autowired
    private PulsarTemplate<KnowledgeEvent> pulsarTemplate;

    @Autowired
    private VectorizeService vectorizeService;

    @Autowired
    private FileQry fileQry;

    public Map<String, Object> upload(MultipartFile file, String category) {
        var originalFilename = file.getOriginalFilename();
        log.info("收到知识库上传请求: {}, 大小: {} bytes, category: {}", originalFilename, file.getSize(), category);

        var contentType = documentParseCmd.detectContentType(file);
        var fileBytes = fileQry.readFileBytes(file);
        var fileHash = fileQry.calculateFileHash(fileBytes);
        var dbKnowledge = queryByFileHash(fileHash);

        if (dbKnowledge != null) {
            log.info("文件已存在, fileHash: {}", fileHash);
            var objectName = buildObjectName(originalFilename);
            fileQry.uploadFileToOss(fileBytes, objectName);
            publishVectorEvent(dbKnowledge.getId());
            return buildResponse(dbKnowledge, true, 0);
        }

        log.info("开始解析文件（从字节数组）: {}", originalFilename);
        var content = fileQry.parseContent(fileBytes);
        var objectName = buildObjectName(originalFilename);
        var ossUrl = fileQry.uploadFileToOss(fileBytes, objectName);

        var id = IdGenerateUtils.getSnowflakeUtils().nextId();
        var knowledge = KnowledgeModel.builder()
                .content(content)
                .fileHash(fileHash)
                .filename(originalFilename)
                .vectorStatus(VectorStatusEnums.PROCESSING.getCode())
                .category(category)
                .originalFilename(originalFilename)
                .fileSize(file.getSize() + "")
                .contentType(contentType)
                .ossUrl(ossUrl)
                .build();
        knowledge.setId(id);
        knowledgeService.save(knowledge);

        publishVectorEvent(id);
        return buildResponse(knowledge, false, content.length());
    }

    private KnowledgeModel queryByFileHash(String fileHash) {
        var queryWrapper = new LambdaQueryWrapper<KnowledgeModel>();
        queryWrapper.eq(KnowledgeModel::getFileHash, fileHash);
        return knowledgeService.getOne(queryWrapper);
    }

    private String buildObjectName(String originalFilename) {
        return "knowledge/" + System.currentTimeMillis() + "-" + originalFilename;
    }

    private void publishVectorEvent(Long knowledgeId) {
        log.info("知识库开始向量化数据: {}", knowledgeId);
        var knowledgeEvent = KnowledgeEvent.builder()
                .knowledgeId(knowledgeId)
                .build();
        pulsarTemplate.sendAsync("knowledge-topic", knowledgeEvent).exceptionally(ex -> {
            log.error("向量化数据发送失败: {}, {}", knowledgeId, ex.getMessage());
            return null;
        });
    }

    private Map<String, Object> buildResponse(KnowledgeModel knowledge, boolean duplicate, int contentLength) {
        return Map.of(
                "knowledgeBase", Map.of(
                        "id", knowledge.getId(),
                        "filename", knowledge.getFilename(),
                        "fileSize", knowledge.getFileSize(),
                        "contentLength", contentLength
                ),
                "storage", Map.of(
                        "ossUrl", knowledge.getOssUrl() != null ? knowledge.getOssUrl() : ""
                ),
                "duplicate", duplicate
        );
    }

    public void delete(Long id) {
        knowledgeService.removeById(id);
    }

    public void revectorize(Long id) {
        var model = knowledgeService.getById(id);
        if (model == null) {
            throw new BizException(ResultCodeEnums.KNOWLEDGE_NOT_EXIST);
        }
        vectorizeService.vectorize(id);
    }
}
