package com.zhou.interview.entity.enums;

public enum QuestionTypeEnums {
    PROJECT(0),
    JAVA_BASIC(1),
    JAVA_COLLECTION(2),
    JAVA_CONCURRENT(3),
    MYSQL(4),
    REDIS(5),
    SPRING(6),
    SPRING_BOOT(7)
    ;

    private Integer code;
    QuestionTypeEnums(Integer code) {
        this.code = code;
    }
}
