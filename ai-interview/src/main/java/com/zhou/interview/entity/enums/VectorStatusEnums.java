package com.zhou.interview.entity.enums;

import lombok.Getter;

@Getter
public enum VectorStatusEnums {

    PENDING(0),     // 待处理
    PROCESSING(1),  // 处理中
    COMPLETED(2),   // 完成
    FAILED(-1) ;      // 失败

    private Integer code;
    VectorStatusEnums(Integer code) {
        this.code = code;
    }
}
