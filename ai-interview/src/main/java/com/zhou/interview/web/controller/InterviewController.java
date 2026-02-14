package com.zhou.interview.web.controller;

import com.zhou.interview.entity.dto.InterviewReportDto;
import com.zhou.interview.entity.request.CreateInterviewAppRequest;
import com.zhou.interview.entity.request.SubmitAnswerRequest;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.InterviewAppVo;
import com.zhou.interview.entity.vo.SubmitAnswerVo;
import com.zhou.interview.executor.cmd.InterviewCmd;
import com.zhou.interview.executor.query.InterviewAppQry;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/interview")
public class InterviewController {

    @Autowired
    private InterviewCmd interviewCmd;

    @Autowired
    private InterviewAppQry interviewAppQry;

    @PostMapping("/create")
    public Result<InterviewAppVo> createApp(@RequestBody @Valid CreateInterviewAppRequest req) {
        var app = interviewCmd.createApp(req.getResumeId(), req.getQuestionCount(), req.getForceCreate());
        return Result.success(app);
    }

    @GetMapping("/detail/{appResultId}")
    public Result<InterviewAppVo> getAppResultDetail(@PathVariable Long appResultId) {
        var app = interviewAppQry.queryAppDetail(appResultId);
        return Result.success(app);
    }

    @GetMapping("/question/{appResultId}")
    public Result<Map<String, Object>> getCurrentQuestion(@PathVariable Long appResultId) {
        var mapRes = interviewAppQry.getCurrentQuestion(appResultId);
        return Result.success(mapRes);
    }

    @PostMapping("/answer/{appResultId}")
    public Result<SubmitAnswerVo> submitAnswer(
            @PathVariable Long appResultId,
            @RequestBody SubmitAnswerRequest req
    ) {
        var resp = interviewCmd.submitAnswer(appResultId, req.getAnswer(), req.getQuestionIndex());
        return Result.success(resp);
    }

    @GetMapping("/report/{appResultId}")
    public Result<InterviewReportDto> getReport(@PathVariable Long appResultId) {
        var report = interviewAppQry.getReport(appResultId);
        return Result.success(report);
    }
}
