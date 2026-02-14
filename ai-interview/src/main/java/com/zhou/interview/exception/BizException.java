package com.zhou.interview.exception;
import com.zhou.interview.entity.enums.IResultCode;
import lombok.Data;

/**
 * @author :suyuzhou
 * @date :20250717
 * @description 业务异常
 */
@Data
public class BizException extends RuntimeException {

    private IResultCode resultCode;
    private Integer code;

    public BizException(IResultCode errorCode) {
        super(errorCode.getMsg());
        this.resultCode = errorCode;
    }

    public BizException(int code, String msg) {
        super(msg);
        this.code = code;
    }
}
