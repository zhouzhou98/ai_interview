package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.KnowledgeModel;
import com.zhou.interview.mapper.KnowledgeModelMapper;
import com.zhou.interview.service.IKnowledgeService;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeServiceImpl extends ServiceImpl<KnowledgeModelMapper, KnowledgeModel> implements IKnowledgeService {
}
