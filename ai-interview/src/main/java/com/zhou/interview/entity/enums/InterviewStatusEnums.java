package com.zhou.interview.entity.enums;

import lombok.Getter;

@Getter
public enum InterviewStatusEnums {
    CREATED(0),
    IN_PROGRESS(1),
    COMPLETED(2),
    EVALUATED(3)
    ;

    private Integer code;
    InterviewStatusEnums(Integer code) {
        this.code = code;
    }
}
