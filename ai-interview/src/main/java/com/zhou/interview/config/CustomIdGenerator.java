package com.zhou.interview.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import com.zhou.interview.utils.IdGenerateUtils;
import org.springframework.stereotype.Component;

@Component
public class CustomIdGenerator implements IdentifierGenerator {

    @Override
    public Long nextId(Object entity) {
        return IdGenerateUtils.getSnowflakeUtils().nextId();
    }
}
