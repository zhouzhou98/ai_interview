package com.zhou.interview.web.controller;

import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.ChatHistoryVo;
import com.zhou.interview.executor.query.ChatHistoryQry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chatHistory")
public class ChatHistoryController {

    @Autowired
    private ChatHistoryQry chatHistoryQry;

    @GetMapping("/list/{appId}")
    public Result<List<ChatHistoryVo>> list(@PathVariable Long appId) {
        return Result.success(chatHistoryQry.list(appId));
    }
}
