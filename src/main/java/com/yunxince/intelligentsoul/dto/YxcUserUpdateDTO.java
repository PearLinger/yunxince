package com.yunxince.intelligentsoul.dto;

import lombok.Data;

/**
 * <p>
 * 
 * </p>
 *
 * @author yangyi
 * @since 2025-01-21
 */
@Data
public class YxcUserUpdateDTO {

    private static final long serialVersionUID = 1L;
    /**
     * 主键id
     */
    private Long id;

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



    /**
     * 昵称
     */
    private String nickName;

    /**
     * 用户状态(1启用,0停用)
     */
    private Integer state;


    /**
     * 头像地址
     */
    private String avatar;




}
