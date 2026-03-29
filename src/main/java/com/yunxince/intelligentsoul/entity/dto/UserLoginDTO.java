package com.yunxince.intelligentsoul.entity.dto;

import lombok.Data;

/**
 * <p>
 * User对象
 * </p>
 *
 * @author tsq
 * @since 2025-01-04
 */
@Data
public class UserLoginDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 域信息
     */
    private String uid;

    /**
     * 服务器地址
     */
    private String url;


}