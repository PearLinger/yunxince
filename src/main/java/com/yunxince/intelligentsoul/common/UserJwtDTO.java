package com.yunxince.intelligentsoul.common;


import lombok.Data;

@Data
public class UserJwtDTO {

    /**
     * 用户id
     */
    private Long id;
    /**
     * 昵称
     */
    private String nickname;
    /**
     * 电话
     */
    private String phone;

    private String token;

    private String username;
}
