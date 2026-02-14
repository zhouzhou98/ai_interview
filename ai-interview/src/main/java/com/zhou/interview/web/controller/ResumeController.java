package com.zhou.interview.web.controller;

import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.ResumeDetailVo;
import com.zhou.interview.entity.vo.ResumeVo;
import com.zhou.interview.executor.cmd.ResumeCmd;
import com.zhou.interview.executor.query.ResumeQry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/resume")
public class ResumeController {

    @Autowired
    private ResumeCmd resumeCmd;

    @Autowired
    private ResumeQry resumeQry;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        var result = resumeCmd.upload(file);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<ResumeVo>> list() {
        var list = resumeQry.list();
        return Result.success(list);
    }

    @GetMapping("/getDetail/{resumeId}")
    public Result<ResumeDetailVo> getDetail(@PathVariable Long resumeId) {
        var detail = resumeQry.getDetail(resumeId);
        return Result.success(detail);
    }

    @GetMapping("/export/{resumeId}")
    public ResponseEntity<byte[]> exportAnalysisPdf(@PathVariable Long resumeId) {
        return resumeQry.exportAnalysisPdf(resumeId);
    }

    @GetMapping("/delete/{resumeId}")
    public Result<String> delete(@PathVariable Long resumeId) {
        resumeCmd.delete(resumeId);
        return Result.success("删除成功");
    }

    @PostMapping(value = "/reAnalyze/{resumeId}")
    public Result<String> reAnalyze(@PathVariable Long resumeId) {
        resumeCmd.reAnalyze(resumeId);
        return Result.success("重新分析成功");
    }
}
