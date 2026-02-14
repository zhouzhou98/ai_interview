package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.AppAnswerModel;
import com.zhou.interview.mapper.AppAnswerModelMapper;
import com.zhou.interview.service.IAppAnswerService;
import org.springframework.stereotype.Service;

@Service
public class AppAnswerServiceImpl extends ServiceImpl<AppAnswerModelMapper, AppAnswerModel> implements IAppAnswerService {
}
