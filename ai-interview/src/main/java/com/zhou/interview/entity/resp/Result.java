package com.zhou.interview.entity.resp;

import com.zhou.interview.entity.enums.IResultCode;
import com.zhou.interview.entity.enums.ResultCodeEnums;
import io.swagger.v3.oas.annotations.media.Schema;

import java.io.Serializable;

/**
 * @author :suyuzhou
 * @date :20250520
 * @description 统一结果返回
 */
@Schema(description = "统一结果返回")
public class Result<T> implements Serializable {
    @Schema(description = "响应状态码", example = "200")
    private int code;

    @Schema(description = "响应数据", example = "{}")
    private T data;

    @Schema(description = "响应信息", example = "成功")
    private String msg;

    private Result() {
    }

    private Result(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private Result(int code, String msg, T data) {
        this(code, msg);
        this.setData(data);
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        return newInstance(ResultCodeEnums.SUCCESS.getCode(), ResultCodeEnums.SUCCESS.getMsg(), data);
    }

    public static <T> Result<T> failed() {
        return newInstance(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getMsg(), null);
    }

    public static <T> Result<T> failed(String msg) {
        return newInstance(ResultCodeEnums.SYSTEM_EXECUTION_ERROR.getCode(), msg, null);
    }

    public static <T> Result<T> failed(IResultCode resultCode) {
        return result(resultCode.getCode(), resultCode.getMsg(), null);
    }

    public static <T> Result<T> judge(boolean status) {
        return status ? success() : failed();
    }

    public static <T> Result<T> failed(IResultCode resultCode, String msg) {
        return newInstance(resultCode.getCode(), msg, null);
    }

    private static <T> Result<T> result(Integer code, String msg, T data) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setData(data);
        result.setMsg(msg);
        return result;
    }

    public static <T> Result<T> failed(int resultCode, String msg) {
        return newInstance(resultCode, msg, null);
    }

    private static <T> Result<T> result(int resultCode, T data) {
        return newInstance(resultCode, "", data);
    }

    private static <T> Result<T> newInstance(int code, String msg, T data) {
        return new Result<T>(code, msg, data);
    }

    public static boolean isSuccess(Result<?> result) {
        return result != null && ResultCodeEnums.SUCCESS.getCode() == result.getCode();
    }
}
