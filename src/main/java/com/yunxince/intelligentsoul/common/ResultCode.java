package com.yunxince.intelligentsoul.common;

/**
 * 常用API返回对象,目前code和httpstatus绑定不能随意添加
 *
 * @author tangsq
 */
public enum ResultCode implements IErrorCode {
    /**
     * 200
     */
    OK(200, "ok"),
    /**
     * 500
     */
    ERROR(500, "system error"),
    /**
     * 400
     */
    BAD_REQUEST(400, "bad request"),
    /**
     * 401
     */
    UNAUTHORIZED(401, "unauthorized"),
    /**
     * 403
     */
    FORBIDDEN(403, "forbidden"),
    /**
     * 404
     */
    NOT_FOUND(404, "not found"),

    /**
     * method not allow
     */
    METHOD_NOT_ALLOW(405, "method not allow"),


    /**
     * token为空
     */
    TOKEN_NULL(1000, "token为空"),

    /**
     * 重新登录
     */
    RE_LOGIN(1001, "重新登陆"),

    TOKEN_EXPIRED(1002, "token过期，请重新登陆"),


    USER_DISABLE(1003, "用户已禁用"),

    TOKEN_NOT_EXIST(1004,"token在服务器不存在,请重新获取token"),

    TOKEN_IS_NULL(1005,"token为空"),
    USER_IS_NULL(1006,"用户为空"),

    TOKEN_ERROR(1007,"token异常"),

    TOKEN_PARSE_ERROR(1008,"token解析失败"),

    USER_LOGIN_ERROR(1009, "用户名token失效,重新登陆"),

    USERNAME_NULL(2003, "用户名不允许为空"),

    UID_NULL(2004, "uid为空"),

    USER_NOT_EXIST(2005, "用户不存在"),

    PASSWORD_NULL(2006, "密码为空"),

    PASSWORD_ERROR(2007, "密码不正确"),

    USER_DISABLED(2008, "用户已禁用"),

    USER_ALREADY_EXIST(2009, "用户已存在"),

    USER_NAME_ALREADY_EXIST(2009, "用户名已存在,请重新编辑"),

    ROLE_EXIST(3001, "角色名称已存在,请重新编辑"),
    ;
    /**
     * 错误吗
     */
    private final Integer code;
    /**
     * 错误信息
     */
    private final String msg;


    ResultCode(Integer code, String message) {
        this.code = code;
        this.msg = message;
    }

    @Override
    public Integer getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
