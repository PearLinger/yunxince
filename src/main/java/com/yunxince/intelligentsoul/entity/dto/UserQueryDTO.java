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
public class UserQueryDTO {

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
     * 备注
     */
    private String note;

    /**
     * 电话
     */
    private String phone;


    private String uid;

    private String salt;
}