package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.ResumeModel;
import com.zhou.interview.mapper.ResumeModelMapper;
import com.zhou.interview.service.IResumeService;
import org.springframework.stereotype.Service;

@Service
public class ResumeServiceImpl extends ServiceImpl<ResumeModelMapper, ResumeModel> implements IResumeService {
}
