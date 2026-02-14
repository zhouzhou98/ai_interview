package com.zhou.interview.utils;

import java.util.Random;

/**
 * @author :suyuzhou
 * @date :20250312
 * @description id生成器工具类
 */
public class IdGenerateUtils {

    /**
     * 获取雪花算法id生成器
     * @return SnowflakeUtils
     */
    public static SnowflakeUtils getSnowflakeUtils() {
        long min = 1L;
        long max = 31L;
        Random random = new Random();
        long random1 = min + (long) (random.nextDouble() * (max - min + 1));
        long random2 = min + (long) (random.nextDouble() * (max - min + 1));
        return new SnowflakeUtils(random1, random2);
    }
}
