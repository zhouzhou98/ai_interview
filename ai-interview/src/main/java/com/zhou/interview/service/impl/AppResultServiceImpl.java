package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.AppResultModel;
import com.zhou.interview.mapper.AppResultModelMapper;
import com.zhou.interview.service.IAppResultService;
import org.springframework.stereotype.Service;

@Service
public class AppResultServiceImpl extends ServiceImpl<AppResultModelMapper, AppResultModel> implements IAppResultService {
}
