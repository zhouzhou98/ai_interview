package com.zhou.interview.executor.query;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhou.interview.entity.constants.AiInterviewConstants;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import com.zhou.interview.entity.model.UserModel;
import com.zhou.interview.entity.vo.UserLoginVo;
import com.zhou.interview.exception.BizException;
import com.zhou.interview.service.IUserService;
import com.zhou.interview.utils.JwtUtils;
import com.zhou.interview.utils.Md5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class UserQry {
    @Autowired
    private IUserService userService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public UserLoginVo login(String username, String password) {
        String md5Pad = Md5Utils.encryptPassword(password);

        // 获取用户
        LambdaQueryWrapper<UserModel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper
                .eq(UserModel::getUsername, username)
                .eq(UserModel::getPassword, md5Pad);
        UserModel userModel = userService.getOne(queryWrapper);
        if (userModel == null) {
            throw new BizException(ResultCodeEnums.USER_OR_PAD_ERROR);
        }

        String token = JwtUtils.generateToken(userModel.getId(), userModel.getPassword());
        if (token == null) {
            throw new BizException(ResultCodeEnums.TOKEN_GEN_ERROR);
        }
        redisTemplate.opsForValue().set(String.format(AiInterviewConstants.USER_LOGIN_KEY, userModel.getId()), token, 30, TimeUnit.DAYS);
        return UserLoginVo.builder()
                .userId(userModel.getId().toString())
                .username(username)
                .token(token)
                .build()
                ;
    }
}
