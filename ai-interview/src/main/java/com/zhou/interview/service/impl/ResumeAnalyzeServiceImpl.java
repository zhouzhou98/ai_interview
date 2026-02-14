package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.ResumeAnalyzeModel;
import com.zhou.interview.mapper.ResumeAnalyzeModelMapper;
import com.zhou.interview.service.IResumeAnalyzeService;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalyzeServiceImpl extends ServiceImpl<ResumeAnalyzeModelMapper, ResumeAnalyzeModel> implements IResumeAnalyzeService {
}
