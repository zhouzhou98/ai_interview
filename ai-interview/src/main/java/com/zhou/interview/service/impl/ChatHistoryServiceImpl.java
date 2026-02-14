package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.ChatHistoryModel;
import com.zhou.interview.mapper.ChatHistoryModelMapper;
import com.zhou.interview.service.IChatHistoryService;
import org.springframework.stereotype.Service;

@Service
public class ChatHistoryServiceImpl extends ServiceImpl<ChatHistoryModelMapper, ChatHistoryModel> implements IChatHistoryService {
}
