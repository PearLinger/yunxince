package com.yunxince.intelligentsoul.common;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 自定义API异常
 *
 * @author tangsq
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class BizException extends RuntimeException {

    private Integer httpStatus;

    private Integer code;

    private String status;

    private String message;


    public BizException(IErrorCode errorCode) {
        super(errorCode.getMsg());
        this.httpStatus = ResultCode.BAD_REQUEST.getCode();
        this.code = errorCode.getCode();
        this.status = errorCode.toString();
        this.message = errorCode.getMsg();
    }

    public BizException(Integer httpStatus, Integer code, String status, String message) {
        this.httpStatus = httpStatus;
        this.code = code;
        this.status = status;
        this.message = message;
    }

    /**
     * todo
     * <p>
     * 默认使用httpStatus = 500以及code = 500
     *
     * @param status
     * @param message
     */
    public BizException(String status, String message) {
        this.httpStatus = ResultCode.BAD_REQUEST.getCode();
        this.code = ResultCode.BAD_REQUEST.getCode();
        this.status = status;
        this.message = message;
    }


}
