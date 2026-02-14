package com.zhou.interview.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhou.interview.entity.model.UserModel;
import com.zhou.interview.mapper.UserModelMapper;
import com.zhou.interview.service.IUserService;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserModelMapper, UserModel> implements IUserService {
}
