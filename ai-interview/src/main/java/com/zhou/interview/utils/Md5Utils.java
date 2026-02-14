package com.zhou.interview.utils;

import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

public class Md5Utils {

    private final static String SALT = "ai_zero_coder";

    /**
     * md5数据加密
     */
    public static String encryptPassword(String password) {
        return DigestUtils.md5DigestAsHex((password + SALT).getBytes(StandardCharsets.UTF_8));
    }
}
