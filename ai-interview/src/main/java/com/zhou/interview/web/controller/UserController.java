package com.zhou.interview.web.controller;

import com.zhou.interview.entity.request.UserLoginRequest;
import com.zhou.interview.entity.request.UserRegisterRequest;
import com.zhou.interview.entity.resp.Result;
import com.zhou.interview.entity.vo.UserLoginVo;
import com.zhou.interview.executor.cmd.UserCmd;
import com.zhou.interview.executor.query.UserQry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {
    @Autowired
    private UserQry userQry;

    @Autowired
    private UserCmd userCmd;

    @PostMapping("/register")
    public Result<String> register(@RequestBody @Validated UserRegisterRequest req) {
        userCmd.register(req.getUsername(), req.getPassword(), req.getCheckPassword());
        return Result.success();
    }

    @PostMapping("/login")
    public Result<UserLoginVo> login(@RequestBody @Validated UserLoginRequest req) {
        var userLoginVo = userQry.login(req.getUsername(), req.getPassword());
        return Result.success(userLoginVo);
    }

    @PostMapping("/logout")
    public Result<String> logout() {
        userCmd.logout();
        return Result.success();
    }
}
