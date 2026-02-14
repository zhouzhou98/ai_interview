package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.AppModel;
import com.zhou.interview.mapper.AppModelMapper;
import com.zhou.interview.service.IAppService;
import org.springframework.stereotype.Service;

@Service
public class AppServiceImpl extends ServiceImpl<AppModelMapper, AppModel> implements IAppService {
}
