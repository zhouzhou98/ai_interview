package com.zhou.interview.web.controller;

import com.zhou.interview.entity.request.CreateAppRequest;
import com.zhou.interview.entity.request.RagSendMessageRequest;
import com.zhou.interview.entity.request.UpdateAppRequest;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.AppVo;
import com.zhou.interview.executor.cmd.RagChatCmd;
import com.zhou.interview.executor.query.RagChatQry;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ragChat")
public class RagChatController {

    @Autowired
    private RagChatCmd ragChatCmd;

    @Autowired
    private RagChatQry ragChatQry;

    @PostMapping("/create")
    public Result<AppVo> createApp(@Valid @RequestBody CreateAppRequest req) {
        return Result.success(ragChatCmd.createApp(req.getKnowledgeIds(), req.getTitle()));
    }

    @GetMapping("/queryList")
    public Result<List<AppVo>> queryList() {
        var list = ragChatQry.queryList();
        return Result.success(list);
    }

    @PostMapping("/update/title")
    public Result<String> updateTitle(@Valid @RequestBody UpdateAppRequest req) {
        ragChatCmd.updateTitle(req.getAppId(), req.getTitle());
        return Result.success();
    }

    @PostMapping(value = "/message/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<String>> sendMessageStream(@Valid @RequestBody RagSendMessageRequest req) {
        return ragChatQry.sendMessageStream(req.getAppId(), req.getQuestion());
    }
}
