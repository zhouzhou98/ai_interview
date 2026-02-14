package com.zhou.interview.entity.enums;


import java.io.Serializable;

/**
 * 返回结果枚举
 * @author suyuzhou
 * @date 20250717
 */
public enum ResultCodeEnums implements IResultCode, Serializable {
    SUCCESS(200, "一切ok"),
    SYSTEM_EXECUTION_ERROR(1024, "系统执行出错"),

    // 参数异常 400 ~ 401
    PARAM_ERROR(400, "用户请求参数错误"),
    RESOURCE_NOT_FOUND(401, "请求资源不存在"),
    PARAM_IS_NULL(402, "请求必填参数为空"),
    REQUEST_NULL(406, "请求返回参数为空"),

    // 600 - 700 用户异常
    USERNAME_REPEAT(601, "用户名重复"),
    TWO_PASSWORD_ERROR(602, "两次输入的密码不一致"),
    TOKEN_MISS_ERROR(603, "请求头缺少token"),
    TOKEN_PARAM_ERROR(604, "token解析异常"),
    USER_NOT_LOGIN(605, "用户没有登陆"),
    USER_OR_PAD_ERROR(606, "用户不存在或密码错误"),
    TOKEN_GEN_ERROR(607, "token生成失败"),
    CODE_GEN_TYPE_ERROR(608, "代码生成类型错误"),
    APP_NOT_EXIST(609, "应用不存在"),
    VECTOR_EXECUTION_ERROR(610, "向量化执行异常"),
    KNOWLEDGE_NOT_EXIST(611, "知识库数据不存在"),
    KNOWLEDGE_ILLEGAL(612, "知识库数据不合理"),
    RESUME_NOT_FOUND(701, "简历不存在"),
    RESUME_ANALYZE_NOT_FOUND(702, "简历结果分析不存在"),
    EXPORT_PDF_FAILED(703, "缺少对应的字体，请及时联系管理员"),
    QUESTION_INDEX_OUT_OF_BOUND(704, "无效的问题索引")
    ;


    private Integer code;

    private String msg;

    ResultCodeEnums(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }

    @Override
    public Integer getCode() {
        return code;
    }
}
