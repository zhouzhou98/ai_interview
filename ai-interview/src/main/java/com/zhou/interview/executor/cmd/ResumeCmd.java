package com.zhou.interview.executor.cmd;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.enums.VectorStatusEnums;
import com.zhou.interview.entity.event.ResumeEvent;
import com.zhou.interview.entity.model.ResumeAnalyzeModel;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.executor.query.DocumentParseQry;
import com.zhou.interview.executor.query.FileQry;
import com.zhou.interview.service.IResumeAnalyzeService;
import com.zhou.interview.service.IResumeService;
import com.zhou.interview.service.impl.AnalyzeService;
import com.zhou.interview.utils.IdGenerateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.pulsar.core.PulsarTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.util.Optional;
import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class ResumeCmd {

    @Autowired
    private DocumentParseQry documentParseCmd;

    @Autowired
    private FileQry fileQry;

    @Autowired
    private IResumeService resumeService;

    @Autowired
    private IResumeAnalyzeService resumeAnalyzeService;

    @Autowired
    private PulsarTemplate<ResumeEvent> pulsarTemplate;

    @Autowired
    private AnalyzeService analyzeService;

    public Map<String, Object> upload(MultipartFile file) {
        var originalFilename = file.getOriginalFilename();
        log.info("收到简历上传请求: {}, 大小: {} bytes", originalFilename, file.getSize());

        var contentType = documentParseCmd.detectContentType(file);
        var fileBytes = fileQry.readFileBytes(file);;
        var fileHash = fileQry.calculateFileHash(fileBytes);
        var threadLocalUserDto = threadLocal.get();

        var duplicateResume = findDuplicateResume(threadLocalUserDto.getUserId(), fileHash);
        if (duplicateResume != null) {
            return buildDuplicateResponse(duplicateResume);
        }

        var resumeText = documentParseCmd.parseContent(fileBytes);
        var objectName = buildObjectName(originalFilename);
        var ossUrl = fileQry.uploadFileToOss(fileBytes, objectName);
        var id = IdGenerateUtils.getSnowflakeUtils().nextId();

        var resume = ResumeModel.builder()
                .fileSize(String.valueOf(file.getSize()))
                .fileHash(fileHash)
                .originalFileName(originalFilename)
                .contentType(contentType)
                .ossUrl(ossUrl)
                .resumeText(resumeText)
                .userId(threadLocalUserDto.getUserId())
                .analyzeStatus(VectorStatusEnums.PENDING.getCode())
                .build();
        resume.setId(id);
        resumeService.save(resume);

        publishResumeEvent(id);
        return buildPendingResponse(id, originalFilename, ossUrl);
    }

    private void publishResumeEvent(Long resumeId) {
        log.info("知识库开始向量化数据: {}", resumeId);

        var resumeEvent = ResumeEvent.builder()
                .resumeId(resumeId)
                .build();
        pulsarTemplate.sendAsync("resume-topic", resumeEvent).exceptionally(ex -> {
            log.error("向量化数据发送失败: {}, {}", resumeEvent, ex.getMessage());
            return null;
        });
    }

    private Map<String, Object> buildDuplicateResponse(ResumeModel resumeModel) {
        var storage = buildStorage(resumeModel.getOssUrl(), resumeModel.getId());
        return findResumeAnalysis(resumeModel.getId()).map(analysis -> Map.<String, Object>of(
                "analysis", analysis,
                "storage", storage,
                "duplicate", true
        )).orElseGet(() -> Map.of(
                "resume", Map.of(
                        "id", resumeModel.getId(),
                        "filename", resumeModel.getOriginalFileName(),
                        "analyzeStatus", resumeModel.getAnalyzeStatus() != null ? resumeModel.getAnalyzeStatus() : VectorStatusEnums.PENDING.getCode()
                ),
                "storage", storage,
                "duplicate", true
        ));
    }

    private Map<String, Object> buildPendingResponse(Long resumeId, String filename, String ossUrl) {
        return Map.of(
                "resume", Map.of(
                        "id", resumeId,
                        "filename", filename,
                        "analyzeStatus", VectorStatusEnums.PENDING.getCode()
                ),
                "storage", buildStorage(ossUrl, resumeId),
                "duplicate", false
        );
    }

    private Map<String, Object> buildStorage(String ossUrl, Long resumeId) {
        return Map.of(
                "ossUrl", ossUrl != null ? ossUrl : "",
                "resumeId", resumeId
        );
    }

    private Optional<ResumeAnalyzeModel> findResumeAnalysis(Long resumeId) {
        LambdaQueryWrapper<ResumeAnalyzeModel> qryWrapper = new LambdaQueryWrapper<>();
        qryWrapper.eq(ResumeAnalyzeModel::getResumeId, resumeId);
        return Optional.ofNullable(resumeAnalyzeService.getOne(qryWrapper));
    }

    private ResumeModel findDuplicateResume(Long userId, String fileHash) {
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ResumeModel::getUserId, userId)
                .eq(ResumeModel::getFileHash, fileHash);
        return resumeService.getOne(queryWrapper);
    }

    private String buildObjectName(String originalFilename) {
        return "resume/" + System.currentTimeMillis() + "-" + originalFilename;
    }

    public void delete(Long resumeId) {
        var threadLocalUserDto = threadLocal.get();
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ResumeModel::getId, resumeId)
                .eq(ResumeModel::getUserId, threadLocalUserDto.getUserId());
        resumeService.remove(queryWrapper);
    }

    public void reAnalyze(Long resumeId) {
        analyzeService.analyze(resumeId);
    }
}
