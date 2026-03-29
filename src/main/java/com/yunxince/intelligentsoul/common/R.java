package com.yunxince.intelligentsoul.common;

import lombok.Data;

@Data
public class R<T> {

    /**
     * 错误码 httpStatus = 200且code = 200 为正常返回
     * httpStatus =  200 且 code ！= 200 业务异常
     * httpStatus != 200 code一定不是200
     */
    private Integer code;

    /**
     * 错误信息
     */
    private String msg;

    /**
     * 数据
     */
    private T data;

    /**
     * 成功时调用, 没有data内容
     *
     * @return
     */
    public static <String> R<String> success() {
        return R.build(ResultCode.OK.getCode(), ResultCode.OK.getMsg(), null);
    }

    /**
     * 成功时候的调用
     *
     * @param <T> 返回实体的类型
     * @return R
     */
    public static <T> R<T> success(T data) {
        return new R<>(data);
    }

    /**
     * 根据返回的状态枚举, 构建返回结果
     *
     * @param ResultCode {@link ResultCode} 返回状态枚举
     * @return R
     */
    public static <Object> R<Object> build(ResultCode ResultCode) {
        return new R<>(ResultCode);
    }

    /**
     * 根据自定义状态码{@code code}和自定义提示信息{@code msg}构建返回结果
     *
     * @param code 自定义状态码
     * @param msg  自定义提示信息
     * @return R
     */
    public static <Object> R<Object> build(Integer code, String msg) {
        return new R<>(code, msg);
    }

    /**
     * 根据自定义状态码{@code code}, 自定义提示信息{@code msg}以及返回实体{@code T}构建返回结果
     *
     * @param code 自定义状态码
     * @param msg  自定义提示信息
     * @param <T>  返回实体的类型
     * @return R
     */
    public static <T> R<T> build(Integer code, String msg, T data) {
        return new R<>(code, msg, data);
    }

    /**
     * 出错时调用, 自定义提示信息{@code msg}
     *
     * @param msg 自定义提示信息
     * @param <T> 返回实体的类型
     * @return R
     */
    public static <T> R<T> error(String msg) {
        return new R<>(msg);
    }

    /**
     * 默认错误
     *
     * @return {@link R}<{@link T}>
     */
    public static <T> R<T> error() {
        return new R<>(ResultCode.ERROR);
    }


    /**
     * 出错时调用, 根据返回实体{@code T}构建返回结果
     *
     * @param data 返回实体
     * @param <T>  返回实体的类型
     * @return R
     */
    public static <T> R<T> error(T data) {
        return new R<>(ResultCode.ERROR.getCode(), ResultCode.ERROR.getMsg(), data);
    }

    private R(T data) {
        this.code = ResultCode.OK.getCode();
        this.msg = ResultCode.OK.getMsg();
        this.data = data;
    }

    private R(String msg) {
        this.code = ResultCode.ERROR.getCode();
        this.data = null;
        this.msg = msg;
    }

    private R(ResultCode ResultCode) {
        this.code = ResultCode.getCode();
        this.msg = ResultCode.getMsg();
    }

    private R(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private R(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
}
