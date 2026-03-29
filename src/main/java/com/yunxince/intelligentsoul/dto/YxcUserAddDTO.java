package com.yunxince.intelligentsoul.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-21
 */
@Data
public class YxcUserAddDTO {

    private static final long serialVersionUID = 1L;


    /**
     * 用户名
     */
    @NotBlank
    private String username;

    /**
     * 密码
     */
    @NotBlank
    private String password;

    /**
     * 备注
     */
    private String note;

    /**
     * 电话
     */
    private String phone;

    /**
     * 后端赋值前端不用传递
     */
    private String uid;


    /**
     * 昵称
     */
    private String nickName;


    /**
     * 头像地址
     */
    private String avatar;



}
