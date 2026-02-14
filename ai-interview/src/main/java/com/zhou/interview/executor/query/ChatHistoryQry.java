package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.dto.ThreadLocalUserDto;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.entity.model.ChatHistoryModel;
import com.zhou.interview.entity.vo.ChatHistoryVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IAppService;
import com.zhou.interview.service.IChatHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.zhou.interview.interceptor.LoginInterceptor.threadLocal;

@Slf4j
@Component
public class ChatHistoryQry {

    @Autowired
    private IChatHistoryService chatHistoryService;

    @Autowired
    private IAppService appService;

    public List<ChatHistoryVo> list(Long appId) {
        var threadLocalUserDto = threadLocal.get();
        var usrId = threadLocalUserDto.getUserId();

        LambdaQueryWrapper<AppModel> qryWrapper = new LambdaQueryWrapper<>();
        qryWrapper
                .eq(AppModel::getId, appId)
                .eq(AppModel::getUserId, usrId);
        var app = appService.getOne(qryWrapper);
        if (app == null) {
            throw new BizException(ResultCodeEnums.APP_NOT_EXIST);
        }

        LambdaQueryWrapper<ChatHistoryModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(ChatHistoryModel::getAppId, appId)
                .orderByDesc(ChatHistoryModel::getCreatedAt)
        ;
        return chatHistoryService.list(queryWrapper).stream()
                .map(it -> {
                    var vo = new ChatHistoryVo();
                    vo.setId(it.getId());
                    vo.setContent(it.getContent());
                    vo.setChatType(it.getChatType());
                    vo.setIsCompleted(it.getIsCompleted());
                    vo.setCreatedAt(it.getCreatedAt());
                    return vo;
                })
                .toList();
    }
}
