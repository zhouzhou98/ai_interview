package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.entity.vo.ResumeDetailVo;
import com.zhou.interview.entity.vo.ResumeVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IResumeAnalyzeService;
import com.zhou.interview.service.IResumeService;
import com.zhou.interview.service.impl.PdfService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class ResumeQry {

    @Autowired
    private IResumeService resumeService;

    @Autowired
    private IResumeAnalyzeService resumeAnalyzeService;

    @Autowired
    private PdfService pdfService;

    public List<ResumeVo> list() {
        var threadLocalUserDto = threadLocal.get();
        var usrId = threadLocalUserDto.getUserId();
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ResumeModel::getUserId, usrId);
        return resumeService.list(queryWrapper).stream().map(
                it -> ResumeVo.builder()
                 .id(it.getId())
                  .fileHash(it.getFileHash())
                  .originalFileName(it.getOriginalFileName())
                  .fileSize(it.getFileSize())
                  .contentType(it.getContentType())
                  .ossUrl(it.getOssUrl())
                  .resumeText(it.getResumeText())
                  .createdAt(it.getCreatedAt())
                  .updatedAt(it.getUpdatedAt())
                        .build()
        ).toList();
    }

    public ResumeDetailVo getDetail(Long resumeId) {

        // 判断是否存在当前resume
        var threadLocalUserDto = threadLocal.get();
        var usrId = threadLocalUserDto.getUserId();
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ResumeModel::getId, resumeId)
                .eq(ResumeModel::getUserId, usrId);
        var resume = resumeService.getOne(queryWrapper);
        if (resume == null) {
            throw new BizException(ResultCodeEnums.RESUME_NOT_FOUND);
        }

        // 获取resume分析结果
        var resumeAnalyze = resumeAnalyzeService.getById(resumeId);

        if (resumeAnalyze == null) {
            throw new BizException(ResultCodeEnums.RESUME_ANALYZE_NOT_FOUND);
        }

        return ResumeDetailVo.builder()
                .resumeId(resumeId)
                .overallScore(resumeAnalyze.getOverallScore())
                .contentScore(resumeAnalyze.getContentScore())
                .structureScore(resumeAnalyze.getStructureScore())
                .skillMatchScore(resumeAnalyze.getSkillMatchScore())
                .expressionScore(resumeAnalyze.getExpressionScore())
                .projectScore(resumeAnalyze.getProjectScore())
                .summary(resumeAnalyze.getSummary())
                .strengths(resumeAnalyze.getStrengths())
                .suggetions(resumeAnalyze.getSuggetions())
                .createdAt(resume.getCreatedAt())
                .updatedAt(resume.getUpdatedAt())
                .build();
    }

    public ResponseEntity<byte[]> exportAnalysisPdf(Long resumeId) {
        // 判断是否存在当前resume
        var threadLocalUserDto = threadLocal.get();
        var usrId = threadLocalUserDto.getUserId();
        LambdaQueryWrapper<ResumeModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ResumeModel::getId, resumeId)
                .eq(ResumeModel::getUserId, usrId);
        var resume = resumeService.getOne(queryWrapper);
        if (resume == null) {
            throw new BizException(ResultCodeEnums.RESUME_NOT_FOUND);
        }

        // 获取resume分析结果
        var resumeAnalyze = resumeAnalyzeService.getById(resumeId);

        if (resumeAnalyze == null) {
            throw new BizException(ResultCodeEnums.RESUME_ANALYZE_NOT_FOUND);

        }
        try {
            byte[] bytes = pdfService.exportResumeAnalysis(resume, resumeAnalyze);
            String filename = "简历分析报告_" + resume.getOriginalFileName() ;
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + filename)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(bytes);
        } catch (Exception e) {
            log.error("导出PDF失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
}
