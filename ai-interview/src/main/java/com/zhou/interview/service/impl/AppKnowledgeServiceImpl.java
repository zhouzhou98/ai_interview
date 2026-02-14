package com.zhou.interview.service.impl;

import com.github.jeffreyning.mybatisplus.service.MppServiceImpl;
import com.zhou.interview.entity.model.AppKnowledgeModel;
import com.zhou.interview.mapper.AppKnowledgeModelMapper;
import com.zhou.interview.service.IAppKnowledgeService;
import org.springframework.stereotype.Service;

@Service
public class AppKnowledgeServiceImpl extends MppServiceImpl<AppKnowledgeModelMapper, AppKnowledgeModel> implements IAppKnowledgeService {
}
